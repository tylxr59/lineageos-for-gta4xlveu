// On-device smoke probes for tools/device-smoke. Runs through app_process as the
// ADB shell user; it installs no APK and changes no settings. Each subcommand
// prints one JSON object on its last line.
import android.content.AttributionSource;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.ImageFormat;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.Image;
import android.media.ImageReader;
import android.media.MediaCodec;
import android.media.MediaCodecInfo.CodecProfileLevel;
import android.media.MediaCodecList;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.view.Surface;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class Smoke {
    static final int RATE = 48000;

    public static void main(String[] args) throws Exception {
        String cmd = args.length > 0 ? args[0] : "";
        String result;
        try {
            switch (cmd) {
                case "loopback": result = loopback(Integer.parseInt(arg(args, 1, "1")), Double.parseDouble(arg(args, 2, "0.25")), Integer.parseInt(arg(args, 3, "1"))); break;
                case "camera": result = camera(); break;
                case "decode": result = decode(arg(args, 1, "/data/local/tmp/smoke.mp4"), false); break;
                case "decode-audio": result = decode(args[1], true); break;
                case "hd-discovery": result = hdDiscovery(); break;
                case "hold": result = hold(Integer.parseInt(arg(args, 1, "6")), Integer.parseInt(arg(args, 2, "8"))); break;
                case "sensors": result = sensors(); break;
                default: result = "{\"error\":\"usage: loopback [source] [amplitude] [channels] | hold [source] [seconds] | camera | decode file | decode-audio file | hd-discovery | sensors\"}";
            }
        } catch (Throwable t) {
            result = "{\"error\":" + q(t.toString()) + "}";
        }
        System.out.println(result);
        System.exit(0);
    }

    static String arg(String[] a, int i, String d) { return a.length > i ? a[i] : d; }

    static String q(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ") + "\"";
    }

    // Goertzel estimate of the peak amplitude (full scale = 1) of one frequency.
    static double toneAmplitude(short[] x, int off, int n, double freq) {
        double w = 2 * Math.PI * freq / RATE, c = 2 * Math.cos(w), s0, s1 = 0, s2 = 0;
        for (int i = 0; i < n; i++) { s0 = x[off + i] / 32768.0 + c * s1 - s2; s2 = s1; s1 = s0; }
        return 2 * Math.sqrt(Math.max(0, s1 * s1 + s2 * s2 - c * s1 * s2)) / n;
    }

    static double median(List<Double> v) {
        List<Double> s = new ArrayList<>(v); Collections.sort(s);
        return s.isEmpty() ? 0 : s.get(s.size() / 2);
    }

    // Record from `source` while the speaker plays a 1 kHz tone between 1.0 s and
    // 2.5 s. Reports 1 kHz power during the tone relative to the quiet lead-in.
    static String loopback(int source, double amplitude, int channels) throws Exception {
        final double freq = 1000;
        int mask = channels == 2 ? AudioFormat.CHANNEL_IN_STEREO : AudioFormat.CHANNEL_IN_MONO;
        int min = AudioRecord.getMinBufferSize(RATE, mask, AudioFormat.ENCODING_PCM_16BIT);
        AudioRecord rec = new AudioRecord(source, RATE, mask,
                AudioFormat.ENCODING_PCM_16BIT, Math.max(min * 4, RATE * channels));
        if (rec.getState() != AudioRecord.STATE_INITIALIZED) return "{\"error\":\"AudioRecord init failed\"}";
        int toneSamples = (int) (RATE * 1.5);
        short[] tone = new short[toneSamples];
        for (int i = 0; i < toneSamples; i++) {
            double ramp = Math.min(1.0, Math.min(i, toneSamples - i) / 2400.0);
            tone[i] = (short) (amplitude * ramp * 32767 * Math.sin(2 * Math.PI * freq * i / RATE));
        }
        AudioTrack track = new AudioTrack.Builder()
                .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(toneSamples * 2).build();
        track.write(tone, 0, toneSamples);
        short[] raw = new short[RATE * 3 * channels];
        rec.startRecording();
        int got = 0; boolean started = false;
        while (got < raw.length) {
            int n = rec.read(raw, got, Math.min(4800 * channels, raw.length - got));
            if (n <= 0) { rec.stop(); rec.release(); track.release(); return "{\"error\":\"read returned " + n + " after " + got + " samples\"}"; }
            got += n;
            if (!started && got >= RATE * channels) { track.play(); started = true; }
        }
        got /= channels;
        rec.stop();
        String routed = rec.getRoutedDevice() == null ? "none" : String.valueOf(rec.getRoutedDevice().getType());
        String out = track.getRoutedDevice() == null ? "none" : String.valueOf(track.getRoutedDevice().getType());
        rec.release(); track.release();
        long nonzero = 0; int peak = 0;
        for (short v : raw) { if (v != 0) nonzero++; peak = Math.max(peak, Math.abs(v)); }
        // Report the weaker channel, so a silent channel in a stereo capture is visible.
        double snr = Double.MAX_VALUE, level = 0; StringBuilder per = new StringBuilder();
        for (int ch = 0; ch < channels; ch++) {
            short[] all = new short[got];
            for (int i = 0; i < got; i++) all[i] = raw[i * channels + ch];
            int win = 2400; List<Double> quiet = new ArrayList<>(), loud = new ArrayList<>();
            for (int o = RATE / 4; o + win <= (int) (RATE * 0.9); o += win) quiet.add(toneAmplitude(all, o, win, freq));
            for (int o = (int) (RATE * 1.4); o + win <= (int) (RATE * 2.3); o += win) loud.add(toneAmplitude(all, o, win, freq));
            double q = Math.max(median(quiet), 1e-9), l = Math.max(median(loud), 1e-9);
            double chSnr = 20 * Math.log10(l / q), chLevel = 20 * Math.log10(l);
            per.append(ch > 0 ? "," : "").append(String.format(Locale.ROOT, "%.1f", chLevel));
            if (chSnr < snr) { snr = chSnr; level = chLevel; }
        }
        return String.format(Locale.ROOT,
                "{\"source\":%d,\"channels\":%d,\"samples\":%d,\"nonzero\":%d,\"peak\":%d,\"input_device\":%s,\"output_device\":%s,"
                        + "\"tone_db_over_quiet\":%.1f,\"tone_level_dbfs\":%.1f,\"channel_levels_dbfs\":[%s]}",
                source, channels, got, nonzero, peak, routed, out, snr, level, per);
    }

    // Opens (but never starts) an AudioRecord and keeps it for `secs`, like an
    // assistant or keyboard holding the microphone in the background.
    static String hold(int source, int secs) throws Exception {
        int min = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        AudioRecord rec = new AudioRecord(source, RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min * 4, RATE));
        int state = rec.getState();
        System.out.println("holding");
        Thread.sleep(secs * 1000L);
        rec.release();
        return "{\"source\":" + source + ",\"initialized\":" + (state == AudioRecord.STATE_INITIALIZED) + "}";
    }

    // Collects ~1.5 s of events from the accelerometer, gyroscope and light sensor.
    static String sensors() throws Exception {
        Context ctx = new ShellContext(systemContext());
        android.hardware.SensorManager sm = (android.hardware.SensorManager) ctx.getSystemService(Context.SENSOR_SERVICE);
        if (sm == null) return "{\"error\":\"no SensorManager\"}";
        HandlerThread ht = new HandlerThread("smoke-sensors"); ht.start();
        Handler h = new Handler(ht.getLooper());
        int[] types = {android.hardware.Sensor.TYPE_ACCELEROMETER, android.hardware.Sensor.TYPE_GYROSCOPE, android.hardware.Sensor.TYPE_LIGHT};
        String[] names = {"accelerometer", "gyroscope", "light"};
        StringBuilder sb = new StringBuilder("{");
        for (int k = 0; k < types.length; k++) {
            android.hardware.Sensor sensor = sm.getDefaultSensor(types[k]);
            if (k > 0) sb.append(',');
            sb.append(q(names[k])).append(':');
            if (sensor == null) { sb.append("{\"present\":false}"); continue; }
            final int[] count = {0}; final float[] last = new float[3];
            android.hardware.SensorEventListener l = new android.hardware.SensorEventListener() {
                public void onSensorChanged(android.hardware.SensorEvent e) { count[0]++; for (int i = 0; i < Math.min(3, e.values.length); i++) last[i] = e.values[i]; }
                public void onAccuracyChanged(android.hardware.Sensor s, int a) {}
            };
            sm.registerListener(l, sensor, android.hardware.SensorManager.SENSOR_DELAY_GAME, h);
            Thread.sleep(1500);
            sm.unregisterListener(l);
            double mag = Math.sqrt(last[0] * last[0] + last[1] * last[1] + last[2] * last[2]);
            sb.append(String.format(Locale.ROOT, "{\"present\":true,\"events\":%d,\"x\":%.2f,\"y\":%.2f,\"z\":%.2f,\"magnitude\":%.2f}",
                    count[0], last[0], last[1], last[2], mag));
        }
        ht.quitSafely();
        return sb.append('}').toString();
    }

    // Minimal system context for framework managers, as used by other shell tools.
    static Context systemContext() throws Exception {
        if (Looper.getMainLooper() == null) Looper.prepareMainLooper();
        Class<?> at = Class.forName("android.app.ActivityThread");
        Constructor<?> c = at.getDeclaredConstructor(); c.setAccessible(true);
        Object thread = c.newInstance();
        Field cur = at.getDeclaredField("sCurrentActivityThread"); cur.setAccessible(true); cur.set(null, thread);
        Field sys = at.getDeclaredField("mSystemThread"); sys.setAccessible(true); sys.setBoolean(thread, true);
        Method gsc = at.getDeclaredMethod("getSystemContext");
        return (Context) gsc.invoke(thread);
    }

    static class ShellContext extends ContextWrapper {
        ShellContext(Context base) { super(base); }
        @Override public String getPackageName() { return "com.android.shell"; }
        @Override public String getOpPackageName() { return "com.android.shell"; }
        @Override public AttributionSource getAttributionSource() {
            return new AttributionSource.Builder(2000).setPackageName("com.android.shell").build();
        }
        @Override public Context getApplicationContext() { return this; }
    }

    // Opens every camera, streams 640x480 YUV for ~1.5 s, and reports luma
    // statistics of the last frame (a covered or dead sensor gives near-zero spread).
    static String camera() throws Exception {
        Context ctx = new ShellContext(systemContext());
        Constructor<CameraManager> cc = CameraManager.class.getDeclaredConstructor(Context.class);
        cc.setAccessible(true);
        CameraManager cm = cc.newInstance(ctx);
        HandlerThread ht = new HandlerThread("smoke-camera"); ht.start();
        Handler h = new Handler(ht.getLooper());
        StringBuilder sb = new StringBuilder("{\"cameras\":[");
        String[] ids = cm.getCameraIdList();
        for (int k = 0; k < ids.length; k++) {
            String id = ids[k];
            Integer facing = cm.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING);
            String r;
            try { r = captureOne(cm, id, h); } catch (Throwable t) { r = "\"error\":" + q(t.toString()); }
            if (k > 0) sb.append(',');
            sb.append("{\"id\":").append(q(id)).append(",\"facing\":").append(facing).append(',').append(r).append('}');
        }
        ht.quitSafely();
        return sb.append("]}").toString();
    }

    static String captureOne(CameraManager cm, String id, Handler h) throws Exception {
        final ImageReader reader = ImageReader.newInstance(640, 480, ImageFormat.YUV_420_888, 3);
        final AtomicReference<CameraDevice> dev = new AtomicReference<>();
        final AtomicReference<String> err = new AtomicReference<>();
        final CountDownLatch opened = new CountDownLatch(1);
        cm.openCamera(id, new CameraDevice.StateCallback() {
            public void onOpened(CameraDevice d) { dev.set(d); opened.countDown(); }
            public void onDisconnected(CameraDevice d) { err.set("disconnected"); d.close(); opened.countDown(); }
            public void onError(CameraDevice d, int e) { err.set("open error " + e); d.close(); opened.countDown(); }
        }, h);
        if (!opened.await(10, TimeUnit.SECONDS)) return "\"error\":\"open timeout\"";
        if (dev.get() == null) return "\"error\":" + q(String.valueOf(err.get()));
        final int[] frames = {0};
        reader.setOnImageAvailableListener(rd -> { Image im = rd.acquireLatestImage(); if (im != null) { frames[0]++; im.close(); } }, h);
        final CountDownLatch configured = new CountDownLatch(1);
        final AtomicReference<CameraCaptureSession> ses = new AtomicReference<>();
        List<Surface> outs = new ArrayList<>(); outs.add(reader.getSurface());
        dev.get().createCaptureSession(outs, new CameraCaptureSession.StateCallback() {
            public void onConfigured(CameraCaptureSession s) { ses.set(s); configured.countDown(); }
            public void onConfigureFailed(CameraCaptureSession s) { configured.countDown(); }
        }, h);
        if (!configured.await(10, TimeUnit.SECONDS) || ses.get() == null) { dev.get().close(); return "\"error\":\"session configure failed\""; }
        CaptureRequest.Builder b = dev.get().createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
        b.addTarget(reader.getSurface());
        ses.get().setRepeatingRequest(b.build(), null, h);
        Thread.sleep(1500);
        ses.get().stopRepeating();
        final CountDownLatch last = new CountDownLatch(1);
        final double[] stats = new double[2];
        reader.setOnImageAvailableListener(rd -> {
            Image im = rd.acquireLatestImage(); if (im == null) return;
            Image.Plane y = im.getPlanes()[0]; ByteBuffer buf = y.getBuffer();
            int rs = y.getRowStride(), w = im.getWidth(), hh = im.getHeight(); double sum = 0, sq = 0; int n = 0;
            for (int row = 0; row < hh; row += 4) for (int col = 0; col < w; col += 4) {
                int v = buf.get(row * rs + col) & 0xff; sum += v; sq += (double) v * v; n++; }
            stats[0] = sum / n; stats[1] = Math.sqrt(Math.max(0, sq / n - stats[0] * stats[0]));
            im.close(); last.countDown();
        }, h);
        ses.get().capture(b.build(), null, h);
        boolean ok = last.await(5, TimeUnit.SECONDS);
        ses.get().close(); dev.get().close(); reader.close();
        if (!ok) return "\"error\":\"no frame after capture\",\"frames\":" + frames[0];
        return String.format(Locale.ROOT, "\"frames\":%d,\"luma_mean\":%.1f,\"luma_stddev\":%.1f", frames[0], stats[0], stats[1]);
    }

    // Check format-based selection separately from extraction and playback.
    static String hdDiscovery() throws org.json.JSONException {
        MediaCodecList codecs = new MediaCodecList(MediaCodecList.REGULAR_CODECS);
        MediaFormat dts = MediaFormat.createAudioFormat("audio/vnd.dts.hd", RATE, 8);
        org.json.JSONObject result = new org.json.JSONObject();
        result.put("truehd", codecs.findDecoderForFormat(
                MediaFormat.createAudioFormat("audio/vnd.dolby.mlp", RATE, 8)));
        result.put("truehd.media3", codecs.findDecoderForFormat(
                MediaFormat.createAudioFormat("audio/true-hd", RATE, 8)));
        result.put("dts.hd", codecs.findDecoderForFormat(dts));
        dts.setInteger(MediaFormat.KEY_PROFILE, CodecProfileLevel.DTS_HDProfileHRA);
        result.put("hra", codecs.findDecoderForFormat(dts));
        dts.setInteger(MediaFormat.KEY_PROFILE, CodecProfileLevel.DTS_HDProfileMA);
        result.put("ma", codecs.findDecoderForFormat(dts));
        return result.toString();
    }

    // Use the platform-selected decoder so an unexpected fallback is visible.
    static String decode(String path, boolean audio) throws Exception {
        MediaExtractor ex = new MediaExtractor(); ex.setDataSource(path);
        String prefix = audio ? "audio/" : "video/";
        int track = -1; MediaFormat fmt = null;
        for (int i = 0; i < ex.getTrackCount(); i++) {
            MediaFormat f = ex.getTrackFormat(i);
            if (f.getString(MediaFormat.KEY_MIME).startsWith(prefix)) { track = i; fmt = f; break; }
        }
        if (track < 0) return "{\"error\":\"no matching track\"}";
        ex.selectTrack(track);
        String mime = fmt.getString(MediaFormat.KEY_MIME);
        MediaCodec codec = MediaCodec.createDecoderByType(mime);
        String name = codec.getName();
        codec.configure(fmt, null, null, 0); codec.start();
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        long pcmBytes = 0;
        int peak = 0;
        int in = 0, out = 0; boolean inEos = false, outEos = false; long deadline = System.currentTimeMillis() + 20000;
        while (!outEos && System.currentTimeMillis() < deadline) {
            if (!inEos) {
                int ib = codec.dequeueInputBuffer(10000);
                if (ib >= 0) {
                    int n = ex.readSampleData(codec.getInputBuffer(ib), 0);
                    if (n < 0) { codec.queueInputBuffer(ib, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM); inEos = true; }
                    else { codec.queueInputBuffer(ib, 0, n, ex.getSampleTime(), 0); ex.advance(); in++; }
                }
            }
            int ob = codec.dequeueOutputBuffer(info, 10000);
            if (ob >= 0) {
                if (info.size > 0) out++;
                if (audio && info.size > 0) {
                    MediaFormat output = codec.getOutputFormat(ob);
                    if (output.getInteger(MediaFormat.KEY_CHANNEL_COUNT) != 2 ||
                            output.getInteger(MediaFormat.KEY_SAMPLE_RATE) != RATE ||
                            output.getInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
                                    != AudioFormat.ENCODING_PCM_16BIT || info.size % 4 != 0) {
                        throw new IllegalStateException("expected 48 kHz stereo PCM16");
                    }
                    ByteBuffer pcm = codec.getOutputBuffer(ob).order(java.nio.ByteOrder.LITTLE_ENDIAN);
                    pcmBytes += info.size;
                    while (pcm.remaining() >= 2) peak = Math.max(peak, Math.abs((int) pcm.getShort()));
                }
                if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outEos = true;
                codec.releaseOutputBuffer(ob, false);
            }
        }
        codec.stop(); codec.release(); ex.release();
        if (audio) {
            return String.format(Locale.ROOT, "{\"mime\":%s,\"decoder\":%s,\"input_samples\":%d,\"pcm_frames\":%d,\"peak\":%d,\"eos\":%b}",
                    q(mime), q(name), in, pcmBytes / 4, peak, outEos);
        }
        return String.format(Locale.ROOT, "{\"mime\":%s,\"decoder\":%s,\"input_samples\":%d,\"decoded_frames\":%d,\"eos\":%b}",
                q(mime), q(name), in, out, outEos);
    }
}
