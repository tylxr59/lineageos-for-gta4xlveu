# Test status

## January RC 1798555740, 2026-12-29

This local SM-P613 test build combines the [Codec2 HD integration](#codec2-hd-integration)
with the December 29 LineageOS 24.0 updates. It uses Android 17 API 37.0
and the 2026-12-01 platform patch. The stable feed still serves 1796845291.
The [source manifest](../manifests/candidates/rc-20261229.xml) and
[fork pins](../manifests/candidates/rc-20261229-forks.xml) include kernel
`0353a75bf`, frameworks/av `e871b4e7`, CAF display `4402abf` and Codec2
`429aa0f`. The full OTA SHA-256 is
`5990aae1efd10e270b1cbdc159cf1b1ae05e2fd38807bd45d8b36e01b421f8e8`.

All 1,247 revisions matched a fresh public manifest initialization and
the clean build checkout. The NDK ownership, surround and Matroska sanitizer
tests passed. All four DTS-HD vectors matched the pinned FFmpeg 9.0.2
reference exactly. The Android build passed strict VINTF. The kernel
configuration matched 1796851512 byte for byte. BTF validation found
171,872 types and matching iterator and helper IDs. The compiled kernel
retained 672 calls to `fortify_panic`.

An earlier signed build that day, 1798551444, had the same sources except
Codec2 `5ba70aa`. On it `DtsHdDiscovery.DISABLED_FfmpegInterface` failed:
configuring an unsupported DTS-HD profile returned `C2_OK` with a field failure
([finding](port-findings.md#codec2-hd-integration)). Codec2 `429aa0f` fixes
the status. The only vendor files that differ between the two signed builds
are the FFmpeg service, `recovery.img` and `install-recovery.sh`. The kernel
is identical.

Signed target-files, strict VINTF, BTF, component and whole-file signatures,
AVB, recovery trust and OTA partition writes passed for 1798555740.

**SM-P613.** Recovery from 1798551444 installed the full update without
wiping and reported status 0. Android booted and unlocked with the data
marker, setup, encryption and SELinux enforcing intact. Live boot, DTBO and
recovery hashes matched the signed images. The original vbmeta remained
installed. The 1798555740 recovery itself has yet to boot.

- Both native profile tests passed, including the one that failed earlier.
  `HdDiscovery --strict` reported no mismatches.
- 20 alternating `MatroskaCheck` decodes of the generic and lossless labels
  produced identical PCM. Both track orders selected the HD decoder for the
  coreless track. A generic core-backed 7.1 track still used the DTS core
  decoder. With the `A_DTS/LOSSLESS` label it used the HD decoder.
- All 24 direct TrueHD and DTS-HD cases passed before and after restarting
  the FFmpeg service. AC-3, E-AC-3 and DTS core passed seek, grouped input
  and one-minute decoding.
- MA 7.1 decoded at 3.3 to 4.0 times real time with single packets and 16 to
  18 times with groups of 16. Build 1798031387 measured 16 to 19 times for
  groups. The 32 and 43 times seen on 1798551444 did not repeat.
- The kernel exposed eight schedtune groups. WebView was 159.0.8154.80 and
  time zone data was 2026f.

`tools/device-smoke --codec2-ac3 --codec2-dts --codec2-hd-discovery --root
--sleep-wake` recorded 37 passes, two warnings, one failure and five manual
checks. All three camera streams passed. The failure was the sleep check. The
log shows a power-button wake 2.5 seconds after sleep, then the lock screen
dismissed and an app opened, which points to someone using the tablet. With
the tablet left alone, four 8-second trials and the unmodified check passed.
The warnings covered the known SELinux denial categories and the same three
kernel warning sites. The crash buffer was empty, and the codec domain had
no denials. Probes and the marker were removed.

On the maintainer's tablet, Bluetooth audio, listening quality, sustained movie
A/V sync, Plex decoder selection, resolution changes and battery impact remain
untested on this build.

**Second SM-P613, 2026-12-31.** ctackes built the same RC manifest and
[reported](https://github.com/tylxr59/lineageos-for-gta4xlveu/issues/11#issuecomment-8256218555)
no regressions or crashes. The maintainer did not repeat these Plex runs.

- With Plex's Next Player enabled, streamed DTS-HD MA 7.1 and DTS:X 7.1 and
  downloaded DTS-HD MA 5.1 used `c2.ffmpeg.dts.hd.decoder`. TrueHD 7.1 with
  Atmos used `c2.ffmpeg.truehd.media3.decoder`. All output stereo PCM.
  This resolves the earlier uncertainty about streamed DTS-HD in Plex.
- Dialogue, seeking and A/V sync passed, including five minutes of DTS-HD MA 7.1.
- A coreless DTS-HD MA 5.1 clip played with Next Player enabled, streamed and
  downloaded. No Android DTS decoder was observed. With Next Player disabled,
  streaming transcoded to AAC and downloaded playback did not start. The
  tester's earlier build behaved the same way.
- The 32-bit and 64-bit profile tests, the `429aa0f` error status, strict
  discovery, both Matroska track orders, the 32/33-entry boundary and all 20
  label comparisons passed.
- One sideload failed the package signature check with ADB 34.0.5. The same ZIP
  passed with ADB 37. The cause is unconfirmed. See the
  [install steps](installing.md#signature-errors-while-sideloading).

## Codec2 HD integration

The [December 26 integration manifest](../manifests/candidates/codec2-hd.xml) pins
[frameworks/av 9156123e](https://github.com/tylxr59/android_frameworks_av/commit/9156123e14c2bbff753327bccf90985366b63d66),
[Codec2 5ba70aa](https://github.com/tylxr59/android_external_ffmpeg_codec2/commit/5ba70aa53a1b2a82d992c5da63f95a60ebc15b0b)
and [device 0ec24eb](https://github.com/tylxr59/android_device_samsung_gta4xlveu/commit/0ec24eb6ec8353d576f10a4c962bf4a0f7499ab2).
The [build instructions](building.md#codec2-development) cover both switch settings.

### Profile and Matroska follow-up, 2026-12-26

All 1,246 revisions from a fresh public manifest initialization matched
the build checkout. A targeted sync fetched the three pinned forks.
The default system and vendor images built successfully and passed strict
VINTF. The system image contained the rebuilt 32-bit and 64-bit mapper
libraries and the updated Matroska extractor in the media APEX. The vendor
image contained the rebuilt FFmpeg service and all six registrations.
The Qualcomm codec service matched the December 22 integration image
byte for byte. Both ARM and ARM64 `ccodec_unit_test` binaries compiled.

The surround sanitizer suite passed with pinned FFmpeg 9.0.2 and host
FFmpeg 9.1. All four DTS-HD vectors matched reference stereo PCM16 exactly.
TrueHD at 48, 96 and 192 kHz, AC-3, E-AC-3 and DTS core also passed.

The Matroska sanitizer suite passed 22 single-track files, the original
two track orders and four generated cases. Both orders detected the
coreless track at entry 19. The probe accepted entry 32 and stopped before
33. The runner now counts preceding core packets because FFmpeg 9.1
placed the timestamp-based fixtures one entry late.

To reproduce the four generated cases from the Android source root, set
`samples` to the directory with the two [FATE clips](https://fate-suite.ffmpeg.org/dts/dcadec-suite/).

```sh
fixtures=$(mktemp -d)
for name in core_51_24_48_768_0 xll_51_24_48_none; do
    ffmpeg -v error -i "$samples/$name.dtshd" -c:a copy -f dts "$fixtures/$name.dts"
    ffmpeg -v error -f dts -i "$fixtures/$name.dts" -c:a copy "$fixtures/$name.mkv"
done
CXX="$PWD/prebuilts/clang/host/linux-x86/clang-r596125/bin/clang++" \
DTS_CORE="$fixtures/core_51_24_48_768_0.mkv" \
DTS_XLL="$fixtures/xll_51_24_48_none.mkv" \
    frameworks/av/media/module/extractors/mkv/tests/run-coreless-dts "$fixtures"/*.mkv
```

**SM-P613.** These checks passed on [January RC 1798555740](#january-rc-1798555740-2026-12-29).
Run `tools/device-smoke --codec2-ac3 --codec2-dts --codec2-hd-discovery`,
`HdDiscovery --strict`, `MatroskaCheck` with matched generic and lossless
controls, and the native profile interface test on later candidates.

### Earlier HD build 1798031387

The [December 23 pins](https://github.com/tylxr59/lineageos-for-gta4xlveu/blob/e057472d00d870fd3103e67c6507fe64c21ee9bc/manifests/candidates/codec2-hd.xml)
used Codec2 `f95c8d4` and frameworks/av `e0ccec6`. The following tablet
results predate the profile and extractor changes.

**Host checks, 2026-12-22.** The combined wrapper passed ASan and UBSan
tests with the pinned FFmpeg 9.0.2 libraries and host FFmpeg 9.1. From the
Android source root, run `external/ffmpeg_codec2/tests/run-surround-host`.
Set `FFMPEG_PREFIX` to a host installation with AC-3, E-AC-3, DCA and TrueHD
decoding. The CLI on PATH needs the corresponding encoders. Set
`DTS_HD_SAMPLES` to a directory containing the four `.dtshd` files named in
the script from the [FFmpeg FATE suite](https://fate-suite.ffmpeg.org/dts/dcadec-suite/)
to include the DTS-HD reference checks.

- Generated TrueHD at 48, 96 and 192 kHz passed individual and grouped input,
  flush, malformed input and post-seek timestamp checks including negative preroll.
  AC-3, E-AC-3 and DTS core regressions passed.
- An additional host comparison covered 19 DTS vectors up to 192 kHz. All
  matched stereo PCM16 using the same default downmix matrix. FFmpeg 9.1
  can apply embedded mix coefficients, so the reference command clears frame
  side data before mixing. The decoder's mixing policy is unchanged.
- The [TrueHD 7.1 sample](https://fate-suite.ffmpeg.org/truehd/atmos.thd)
  and [DTS-HD MA 7.1 sample](https://fate-suite.ffmpeg.org/dts/master_audio_7.1_24bit.dts)
  matched the stereo reference individually and in groups of 16, producing
  5,120 and 600,064 stereo frames respectively. At 104 packet boundaries in
  the MA sample, the first 32 packets after a flush matched FFmpeg started
  at the same boundary. Continuous decoding can differ during preroll.

**Android build and image checks.** A fresh public manifest initialization
and targeted sync fetched both pinned forks. All 1,246 revisions matched
both incremental `vendorimage check-vintf-all` builds. Strict VINTF passed
with the store disabled and enabled. The disabled vendor image omitted
the service, policy, libraries and declarations. The default image contained
the HIDL 1.2 service and all six registrations, including both TrueHD names.
The Qualcomm service matched the signed prerelease byte for byte in both
images. The enabled image also retained the prerelease FFmpeg libraries,
init file, VINTF fragment and seccomp policy.

**Signed test build 1798031387, 2026-12-23.** Local artifacts are under
`artifacts/codec2-hd/test-20261223/`. The full OTA SHA-256 is
`59034a12de5032a98ee034b2ae47d6f51ced3444e1718a6875587f1f0eab7705`.
All 1,246 source revisions matched. Signed target-files, strict VINTF, BTF,
component and whole-file signatures, AVB, recovery trust and OTA partition
writes passed. The kernel, kernel configuration and DTBO matched RC 1796851512.

**SM-P613.** Recovery installed the full update over 1797868368 with status 0.
Android booted and unlocked with the data marker, setup, encryption and SELinux
enforcing intact. Live boot, DTBO and recovery hashes matched the signed build.
The original vbmeta remained installed. The new recovery itself has yet to boot.

- Direct MediaCodec tests passed 24 cases before and after restarting the
  FFmpeg service. The Qualcomm service and mediaserver kept their PIDs.
  Individual and grouped input produced stereo PCM16 within one sample value
  of the host reference at 48, 96 and 192 kHz. Both TrueHD names passed
  seek tests including negative preroll. DTS-HD covered HRA, MA, coreless MA
  and a 7.1 MA clip with 1,172 packets and 600,064 stereo frames.
- AC-3, E-AC-3 and DTS core passed grouped input, seek, flush and one-minute
  decoding. DTS stereo routing and 150 frames of Qualcomm AVC decoding
  passed on a shared Matroska file.
- For both MA clips, Android selected the HD decoder with `A_DTS/LOSSLESS`
  and decoded 3,072 stereo frames each. With identical audio under `A_DTS`,
  the coreless clip failed and the core-backed clip played only its core.
  Explicit DTS-HD HRA and MA profile lookups found no decoder, while the
  same 48 kHz eight-channel format without a profile selected DTS-HD.

The hardware run used `tools/device-smoke --codec2-ac3 --codec2-dts
--codec2-hd-discovery --root --sleep-wake` with build and marker checks.
It recorded 34 passes, five warnings, one failure, no skips and five manual
checks. The initial sleep check missed a power-button wake just before
sampling. The system log confirmed sleep and wake, and the repeat passed.
Warnings covered both DTS-HD profiles, the same SELinux denial categories
and three kernel warning sites as the prerelease, and black rear camera
frames. The rear stream stayed black on two retries. After the owner cleared
the lens, the rear camera passed with 21 frames and a final frame luma
standard deviation of 50.2, up from 0.0. Both front streams also passed.
There were no crash entries or denials from the codec domain. Temporary
probes and the marker were removed.
USB, ADB privilege and stay-awake settings returned to their initial states.

Plex audio decisions, listening quality and sustained movie A/V sync remain untested.

## Codec2 build switch

On 2026-12-22 the [development manifest](../manifests/candidates/codec2-dev.xml)
resolved to 1,246 project revisions matching both builds. Only the device
project changed from the prerelease, to
[7ab77d5](https://github.com/tylxr59/android_device_samsung_gta4xlveu/commit/7ab77d546d4e3f997f0a48cf1de5ca2448983160).
The [build instructions](building.md#codec2-development) cover both modes.
Both incremental `vendorimage check-vintf-all` builds passed strict VINTF.

- With `GTA4XLVE_FFMPEG_AUDIO=false`, the vendor image contained an empty
  audio include. Its codec list matched the pre-Codec2 device tree. The
  FFmpeg executable, init file, VINTF fragment, service-specific seccomp
  policy and three FFmpeg libraries were absent.
- Restoring the default in the same output directory restored all three
  decoder declarations and their original limits. The service, init file,
  VINTF fragment, service policy and libraries matched the signed prerelease
  byte for byte. Qualcomm's service matched in both images.

The host sanitizer tests passed for all three decoders with FFmpeg 9.0.2.
These were build and image checks only. The tablet results below apply to
the earlier signed prerelease.

## Codec2 audio prerelease

Build `1797868368` (2026-12-21) adds DTS core to the earlier AC-3/E-AC-3 build.
[Source revisions and limits](port-findings.md#codec2-audio-prerelease) ·
[Resolved manifest](../manifests/candidates/codec2-dts.xml).
All 1,246 project revisions matched the prebuild checkout. Only the device
and two FFmpeg projects differ from the January kernel candidate.

- `external/ffmpeg_codec2/tests/run-surround-host` passed under ASan and UBSan
  with pinned FFmpeg 9.0.2 and host FFmpeg 9.1. Grouping four 48 kHz 5.1 cores
  produced the same 2,048 stereo samples per channel as separate packets.
  Tests also cover 44.1 kHz stereo, 14-bit and 16-bit packing in both byte
  orders, extension lengths, truncated frames, flush and AC-3/E-AC-3 regressions.
- To repeat the on-device codec checks on an authorized SM-P613, use
  `tools/device-smoke --codec2-ac3 --codec2-dts --expect-timestamp 1797868368`.
  They require Android's default MediaCodec selection by MIME type, 48 kHz
  stereo PCM16, non-silent output, exactly 49,152 PCM frames per clip and
  end of stream. DTS uses a 1,509 kb/s 5.1 Matroska track with 96 cores.
  AC-3 and E-AC-3 use MP4 with 32 syncframes each.

The full OTA SHA-256 is
`84a08f5e7b26941f7f32bc546f95b438b7e4704b62dcc85c272c6c0b5058449b`.
Signed target-files validation, strict VINTF, kernel BTF, AVB, component and
whole-file signatures, recovery trust and the OTA's partition writes passed.
The signed vendor image adds 29 files and changes 5 relative to the RC.
Qualcomm's service, both kernels, kernel configuration and DTBO match RC
1796851512 byte for byte. The attached FFmpeg source archive is identical to
`git archive` of `4528a5d`.

**SM-P613 hardware verification, 2026-12-21.** A signed no-wipe sideload over
AC-3 build 1797866698 finished with recovery status 0. Live boot, DTBO and
recovery hashes matched the signed images, and the original vbmeta was kept.
Android, the new recovery and Android again all reported build 1797868368 and
enforcing SELinux. The data marker survived. The crash buffer was empty. The
marker and probes were removed afterwards.

- `tools/device-smoke --codec2-ac3 --codec2-dts --root --sleep-wake` recorded
  33 passes, 2 warnings, 0 failures, 0 skips and 5 manual checks. The
  warnings were the known SELinux denials (none from `mediacodec`) and the
  same three kernel warning sites as the RC. Both cameras passed.
- The FFmpeg store registered as HIDL 1.0–1.2 `default1` beside Qualcomm's
  `default` and Android's `software`. The service ran as `mediacodec` with
  `NoNewPrivs=1` and `Seccomp=2`, mapping only `libavcodec` and `libswresample`
  from FFmpeg.
- Android listed exactly `c2.ffmpeg.{ac3,eac3,dts}.decoder` and selected them
  for `audio/ac3`, `audio/eac3` and `audio/vnd.dts`. Separate inputs, grouped
  inputs of four frames and a seek to 320 ms decoded the expected sample counts
  to end of stream. DTS passed at 48 kHz 5.1 and 44.1 kHz stereo.
- A DTS 5.1 + AVC Matroska file decoded all 469 cores (240,128 stereo frames),
  with `c2.qti.avc.decoder` handling video. Distinct tones showed L, C and SL
  in the left output and R, C and SR in the right. There was no measurable
  crosstalk between left and right.
- One-minute Matroska clips decoded fully. AC-3 and E-AC-3 ran at about 10×
  real time (1,876 frames each). DTS ran at 3.5× (all 5,626 cores, 2,880,512
  stereo frames). Every codec costs about 3 ms per buffer, and a DTS core holds
  only 512 samples. The fixed 20 s deadline in `Smoke.java` is too short for
  the one-minute DTS clip, so a separate probe measured it without a limit.
- `ctl.restart` of the FFmpeg service changed its PID while mediaserver and
  the Qualcomm service kept theirs. Decoder results after the restart and
  after the recovery round trip matched the first run byte for byte.

Not verified: Plex or other third-party player behaviour, sustained A/V sync
over a full film, listening quality, DTS-HD tracks that expose only the core,
and the clean-install path with this recovery.

## Earlier AC-3 and E-AC-3 prototype

Signed SM-P613 test build `1797866698` (2026-12-21), local branch only.
[Source revisions and limits](port-findings.md#codec2-audio-prerelease).
Device `6e23c9d` and ffmpeg_codec2 `2482e78` were used for this earlier build.
The resolved checkout differs from RC 1796851512 by the device project and
two added FFmpeg projects. The workspace has `artifacts/codec2-ac3/resolved.xml`
and incremental Git bundles for the two local branches. Their parents are
device `7a781a4` and ffmpeg_codec2 `00f6f65`.

- Android build through the Ubuntu wrapper with `breakfast gta4xlveu userdebug`
  and `m -j8 android.hardware.media.c2@1.2-service-ffmpeg selinux_policy check-vintf-all vendorimage`.
  Strict VINTF read the new fragment and reported `COMPATIBLE` with the RC
  kernel. SELinux checks passed. A read-only image inspection verified the
  service label `mediacodec_exec`, both HIDL stores, the init file, both seccomp
  policies, the linked FFmpeg libraries and exactly two FFmpeg decoder entries.
- `external/ffmpeg_codec2/tests/run-ac3-host` passed with the decoder wrapper
  under ASan/UBSan, using a host build of pinned FFmpeg 9.0.2 and host FFmpeg
  9.1. Four grouped 48 kHz 5.1 frames matched separate inputs byte for byte
  (6,144 stereo PCM frames) for AC-3 at 640 kb/s and E-AC-3 at 768 kb/s.
  The test also covers a layout change, flush, malformed and oversized inputs.
- The Android probe compiled to DEX. On an authorized test build, add
  `--codec2-ac3` to `tools/device-smoke` to require both platform-selected FFmpeg
  decoders, 49,152 stereo PCM frames per clip, an audible signal level and end of stream.
  This flag stays off on ordinary builds.

The full non-A/B OTA and matching recovery are in the ignored workspace
directory `artifacts/codec2-ac3/test-20261221/release/`. The package SHA-256 is
`2bad36227b1f3f8d662854f1ccfda1cf8c2a5a3304f188580f51ced2f0feb87a`.
All 1,246 revisions matched the prototype. Signed target-files validation,
strict VINTF, kernel BTF, AVB signatures, component and whole-file signatures,
recovery trust and ZIP checks passed. The OTA's partition writes matched the
signed images. The signed vendor image contains both HIDL stores and the
matching recovery payload. Qualcomm's service, the boot and recovery kernels,
kernel configuration and DTBO matched RC 1796851512 byte for byte.

**SM-P613 hardware verification, 2026-12-21.** A signed no-wipe sideload over
RC 1796851512 completed with recovery status 0. Live boot, DTBO and recovery
hashes matched the signed images. The original vbmeta was unchanged. The tablet
booted Android, then the new recovery and Android again. Both environments
reported build 1797866698 and enforcing SELinux. Android setup and the test
marker survived both transitions. After unlock the crash buffer was empty.
Temporary probes and the marker were removed and ADB returned to shell UID 2000.

- `tools/device-smoke --codec2-ac3 --root --sleep-wake` recorded 31 passes,
  3 warnings, 0 failures, 0 skips and 5 manual checks. The initially dark rear
  camera passed on retest. The other warnings were SELinux denials (including
  shell access to `binderfs_logs` during inspection, none from `mediacodec`)
  and the same three kernel warning sites as the RC. Video encode and AVC,
  HEVC, VP9 and AV1 decode passed.
- The FFmpeg store registered alongside the Qualcomm and Android software
  stores. The FFmpeg service ran in the `mediacodec` domain with
  `NoNewPrivs=1` and `Seccomp=2`.
  MediaCodec selected both FFmpeg decoders by MIME type. Each 48 kHz 5.1 MP4
  clip produced 49,152 stereo PCM frames. Each one-minute Matroska audio clip
  produced 2,881,536 PCM frames from 1,876 inputs and reached end of stream.
- A separate probe checked flush, seek to 320 ms and back, groups of four
  syncframes, timestamps, sample counts and end of stream on the last input.
  Its results matched before and after an init restart of the FFmpeg service
  and again after the recovery round trip. The restart preserved the
  `mediaserver` process. Local evidence is in
  `artifacts/codec2-ac3/test-20261221/device/`.

Still unverified are sustained A/V sync, 7.1 and JOC fallback, and whether
Plex reports Direct Play without audio transcoding. The five hands-on checks
cover listening quality, Bluetooth headset routing, physical rotation, S Pen
interaction and powered-off charging.

## Initial January release candidate 1796851512 — 2026-12-09 (not published)

Exact sources: [rc-202601.xml](../manifests/candidates/rc-202601.xml). Same as
1796845291 except kernel `dde8ec3` (LineageOS `lineage-20` through `61ab82ce4`:
Kconfig macro/kbuild backport, stack zero-init cleanups, MSM DP DSC fixes).

- Host: `m kernelconfig` output compared with the 1796845291 `.config`: no
  symbol changed value; 101 invisible `is not set` lines are no longer written and
  `CLANG_VERSION`/`AS_VERSION`/`GCC_VERSION`/`CC_HAS_AUTO_VAR_INIT_*` are new
  informational entries. `CC_IS_CLANG`, `AS_IS_LLVM`, `LD_IS_LLD`,
  `CC_HAS_CLANG_FORTIFY`, FORTIFY, enforcing CFI, LTO, SCS, stack zeroing, BTF,
  REFCOUNT_FULL and module signing unchanged. Full build with strict VINTF passed.
  BTF verifier pass (171,872 types; `seq_file` 215; iterator/helper IDs match).
  672 `bl fortify_panic` sites in vmlinux, equal to the hardening baseline.
  Component and whole-OTA signatures on the existing 47-key identity; DTBO
  unchanged.
- Device: signed no-wipe sideload over 1796845291; marker and setup persisted
  through the install and a recovery round trip; live boot/DTBO/recovery match the
  RC images; original vbmeta unchanged. `device-smoke --root --sleep-wake`: 29 pass,
  3 warn, 0 fail. Warnings and denial types identical to 1796845291; BPF pins,
  DMA-BUF iterator accounting and cgroup v2 freezer pass on the new kernel.
- Not done: hand checks, endurance. Recovery transitions need the owner at the
  tablet. Marker removed; stay-awake off; UID 2000; Rooted debugging still enabled.

## December security update1796845291 — 2026-12-09

Exact sources: [release-20261209.xml](../manifests/candidates/release-20261209.xml)
(1,244 projects; 86 differ from 1795884558). frameworks/av `e0ccec6` (December
fixes merged over `f9b4995`); device, kernel, vendor, Pixel HAL, system/bpf and
display unchanged. LineageOS manifest `a2588e7`, vendor/lineage `a0465dc`
(patch level 2026-12-01). Six AOSP projects became LineageOS forks this month
(Media, CrashRecovery, CellBroadcastService, system/apex, ImsStack, system/zygote);
their clean checkouts needed `repo sync --force-sync` once.

- Host: build with strict VINTF (`check-vintf-all`), BTF verifier pass (171,874
  types, identical metrics), frameworks/av ASan/UBSan codec-ownership regression,
  121 APKs/37 APEX/26 nested APK signatures and whole-OTA signature on the
  existing 47-key identity (certificate `4d4cac9b…`, AVB key unchanged). Kernel
  and signed DTBO are byte-identical to 1795884558; vendor VINTF manifest unchanged.
- Device: signed no-wipe sideload over 1795884558 (Android boot ~52 s). Owned
  data marker checksum and setup flags persisted through the install and a
  recovery round trip; FBE unlocked, enforcing SELinux, empty crash buffer.
  Recovery reported build 1796845291; live boot, DTBO and recovery partitions
  match the release images; original vbmeta unchanged.
- [`tools/device-smoke`](../tools/device-smoke) `--root --sleep-wake`: 29 pass,
  3 warn, 0 fail, 5 manual. Warnings match 1795884558: rear camera face-down,
  inherited denials and the same three kernel WARNING sites. The only new
  product denial is `hal_health_default → vendor_soc_name_prop` from Qualcomm
  healthd-ext's new SoC-name read; the denied read returns empty and atoll takes
  the previous path (battery/charging check passes). Other new entries are shell
  inspection by the test session.
- Owner: after the recovery round trip, reported the requested hands-on checks
  (S Pen, rotation, speaker audio by ear, AirPods if at hand) all good.
  Powered-off charging was not checked.
- Cleanup: marker removed; stay-awake restored to off; normal UID 2000. Rooted
  debugging was found enabled before testing; only the Settings toggle can turn
  it off. October audio-investigation XMLs in `/data/local/tmp` predate this session.
- Published as [release 1796845291](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261209-gta4xlveu-1796845291).
  All 12 asset sizes and GitHub SHA256 digests, a fresh ROM download and
  checksums, and the canonical 14-entry HTTPS feed on the host and tablet match.
  No older-to-newer public Updater install is claimed; the tablet already ran this build.

## Late-November maintenance1795884558 — 2026-11-28

Exact sources: [release-20261128.xml](../manifests/candidates/release-20261128.xml)
(1,243 projects; 80 differ from 1793916221). Device `7a781a4`, kernel `259f885f2`
(Lineage base through `6513d2ab8`), frameworks/av `f9b4995`; vendor, Pixel HAL,
system/bpf and display unchanged.

- Host: incremental build, strict VINTF COMPATIBLE against
  `4.14.357-openela-perf-g259f885f2138`, kernel config identical to
  1793916221, BTF verifier pass (171,874 types), 121 APKs/37 APEX/26 nested
  APK signatures and whole-OTA signature on the existing 47-key identity. DTBO
  is byte-identical to 1793916221; the kernel is new bytes (freezer fix and a
  fresh module-signing key).
- Device: signed no-wipe sideload over 1793916221, then the corrected candidate
  over the first one (1795881174, which lacked the camcorder/unprocessed fix).
  Owned data marker checksum, setup flag, FBE unlock, enforcing SELinux and
  empty crash buffer persisted through both installs and a recovery round trip
  (owner saw recovery build 20261128 and returned to Android). Live boot, DTBO
  and recovery partitions match the release images; original vbmeta unchanged.
- [`tools/device-smoke`](../tools/device-smoke) run: 29 pass, 0 fail. That
  covers the issue 8 held-recorder case, speaker→MIC/CAMCORDER(stereo)/
  VOICE_RECOGNITION loopback levels within 4–6 dB of each other, every camera
  streaming, the hardware AVC encoder plus AVC/HEVC/VP9/AV1 decode, sensors,
  touchscreen and S Pen devices, Wi-Fi, MTP enumeration, USB charging,
  sleep/wake, BPF pins, DMA-BUF iterator accounting and a cgroup v2
  freeze/signal/thaw/kill test. Warnings: rear camera face-down (uniform frame),
  inherited denials, and kernel WARNING sites `wakeup_source_add`,
  `gpio_to_desc` and `mem_cgroup_update_lru_size`. The memcg WARN_ONCE fires on
  each boot from ART's madvise path. mm code is unchanged from 1793916221, but
  no earlier release was checked for it.
- Owner: S Pen and rotation pass. **Not hand-checked for this build:** listening
  to camera-video/Recorder audio, AirPods, powered-off charging.
- Cleanup: marker and probe files removed; USB mode restored; normal UID 2000.
  Rooted debugging was enabled by the owner for this session.
- Published as [release 1795884558](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261128-gta4xlveu-1795884558).
  All 12 asset sizes and GitHub SHA256 digests, a fresh ROM download and
  checksums, and the canonical 13-entry HTTPS feed on the host and tablet match.
  No older-to-newer public Updater install is claimed; the tablet already ran this build.

## November5 source follow-up1793916221 — released and verified

[Source review and exact candidate hash](november5-kernel-review.md). Full build,
strict VINTF, BTF/OOM/hardening, unchanged policy/proprietary libraries and
existing-key component/OTA signatures pass. Signed no-wipe installation retained
original encrypted data and setup. Owner hardware checks pass, including
AirPods/speaker routing, cameras, video, S Pen, rotation, sleep/wake, USB and charging.
Bounded loopback TCP/sendfile/UDP, epoll close, CPU timer and isolated-address
SCO socket lifecycle tests pass. Both ABI wakelock suites pass6/skip2 expected
each; DMA1024/churn/200 early-close checks release owned buffers. Production
accounting,14 network hooks and actual OOM ABI/AMS attachment pass. No deliberate
OOM, SCO connection-confirmation race, exploit or memory-pressure test claimed.

Actual recovery kernel/config/fullboot-DTBO-recovery hashes and live policy match;
original vbmeta remains unchanged. QTI recovery health and live display
reservation0x9c000000/23MiB pass. Owner powered-off charging and final Android
return pass. Final marker checksum/setup/assistance flags match baseline; owned
marker and helpers removed. Final UID2000/rootOFF/unlockedFBE/enforcing/crash0,
screenawake0. The exact signed [release1793916221](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261105-gta4xlveu-1793916221) is published. All12 asset sizes/
GitHub SHA256 digests, downloaded checksums/fresh ROM hash and canonical12-entry
HTTPS feed on host/tablet match. No additional older-to-newer public Updater
installation is claimed; the tablet already ran this timestamp. Eight closed firmware coverage
entries remain unverified; this does not establish a fullNovember5 patch level.


## November release1793911332 — validation complete

[Candidate status](november-2026-candidate.md): full build, strict VINTF,
DTBO/BTF/OOM/hardening and existing-key component/whole-OTA signature checks pass.
Signed no-wipe installation, Android unlock, exact live kernel/config, encrypted
data, marker checksum, setup and saved assistance flags, enforcing SELinux,
normal ADB, Rooted debugging off and empty crash buffer pass.

The preceding1793891339 candidate passed owner Wi-Fi/video, both cameras,
speakers/AirPods routing, S Pen, rotation, sleep/wake, USB file transfer and usual
setup checks. Live OOM attachment/ABI,14 network hooks, both ABI wakelock suites
(6pass/2expected skips each), production accounting and bounded DMA-BUF tests
(1024buffers/churn/200early closes/no owned leak) passed without deliberate OOM.
Live display reservation is0x9c000000/23MiB. The follow-up changes only the
battery-read policy rule; boot/DTBO hashes and kernel/config are identical.

Original offline charging failed with alternating charging/question-mark images.
Device fixdd2a0d3 adds charger-domain battery-file read access. Owner confirmed
normal powered-off charging on corrected1793911332. Its actual recovery kernel/
config/full boot-DTBO-recovery hashes and live policy match the signed package;
original vbmeta unchanged. QTI recovery health, healthy/full battery and live
display range pass. Final Android return, marker checksum, setup/assistance flags and cleanup pass.
Owned marker/helpers removed; screen-awake0, UID2000, Rooted debugging off,
unlocked FBE, enforcing SELinux and empty crash buffer.
The exact signed bundle is [published](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261105-gta4xlveu-1793911332). All12 asset sizes/GitHub hashes,
downloaded checksums, fresh public ROM SHA256 and canonical11-entry HTTPS feed
on host/tablet match. No additional public older-to-newer Updater installation
is claimed because the tablet already ran this tested build.


Previous fully tested public release:
[1793279242](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261029-gta4xlveu-1793279242), device `1099a44`, kernel `f0f9fc679`, vendor `ec725c3`,
Pixel `d4f83b6`, frameworks/av `b911f1a` and loader `c2621ec`. All 1,242 projects
match the released source pins. Only device and vendor change from1793039898.
Signed no-wipe installation, original pattern/data/setup, owner available hardware,
actual matching recovery, live XTRA toggles, saved boot states, a 12-minute
zero-query off capture and real GPS fixes with assistance off passed. All 12
public assets, fresh ROM/checksum download and host/tablet HTTPS feed matched.

See [Assisted GPS evidence](assisted-gps.md) and the
[exact tested snapshot](../manifests/candidates/assisted-gps-20261029.xml).
The earlier OOM/BPF/accounting and hardening fixes are retained with the same
kernel and native binaries. Older sections preserve their prior validation;
no new stress, performance or CTS/VTS certification is claimed here.

## Automated device smoke checks

`tools/device-smoke` runs the repeatable part of the hardware matrix over ADB
with the tablet connected by USB and unlocked. It builds a small probe dex from
`tools/device-probes/Smoke.java` using the Android checkout's prebuilt JDK, r8
and SDK. The probe runs through `app_process` as the shell user, so no APK is
installed. ffmpeg on the host generates the decode clips.

```sh
tools/device-smoke --expect-timestamp TIMESTAMP \
  --marker /sdcard/Download/MARKER=SHA256 --root --sleep-wake \
  --output artifacts/RELEASE/device/smoke.json
```

| Area | Automated check |
| --- | --- |
| System | Build identity, release-keys, FBE unlocked, enforcing, setup flag, crash buffer, data marker |
| Network | Wi-Fi connected/validated and ping; Bluetooth adapter on |
| Audio | Speaker-to-mic 1 kHz loopback for MIC, stereo CAMCORDER and VOICE_RECOGNITION, with level relative to MIC; recording while another process holds an idle recorder (issue 8) |
| Camera | Every Camera2 id opens and streams YUV; image spread flags a covered/dark lens |
| Video | Hardware encode via screenrecord; AVC, HEVC, VP9 and AV1 clip decode (60/60 frames) |
| Sensors/input | Accelerometer gravity, gyroscope and light events; touchscreen and S Pen input devices present |
| Power | USB charging state; optional screen off/on (`--sleep-wake` locks the tablet) |
| USB | Switch to File Transfer, check MTP enumerates on this host, restore the previous mode |
| Kernel (`--root`) | Denial and WARNING summaries, no BUG/Oops, BPF pins, DMA-BUF iterator accounting, cgroup v2 freeze/signal/thaw/kill |

The speaker plays two short tones; media volume 0 skips the loopback. A rear
camera lying face-down reports a uniform image (WARN). This device already logs
inherited kernel WARNINGs (for example `wakeup_source_add` at boot), so WARNING
sites are reported, not failed; BUG/Oops fails. Still manual: S Pen drawing,
physical rotation, listening to audio quality, headset/AirPods unless
connected, and powered-off charging. The tool restores USB mode and the adb root
state and removes its files.

## Community reports

Reports from other users, not repeated by the maintainer:

| Report | Firmware / setup | Result |
| --- | --- | --- |
| [#2](https://github.com/tylxr59/lineageos-for-gta4xlveu/issues/2) by [Nokuty](https://github.com/Nokuty) | Build 2026-10-29 (1793279242), clean install from stock `P613XXS8CYE1` (binary 8, CSC PHE), recovery via Odin 3.14.1, MindTheGapps 17.0.0 ARM64 | Boot/setup, Google sign-in/Play Store, Wi-Fi, Bluetooth, touch, S Pen, cameras, audio, rotation, USB debugging/charging passed basic checks; SELinux enforcing. Play Store "not certified"; Play Integrity, banking, Widevine/HD streaming, GApps OTA and endurance untested. |
| [#2, UMA-111](https://github.com/tylxr59/lineageos-for-gta4xlveu/issues/2#issuecomment-8100522482) | December 9 build `1796845291`, clean install from stock `P613XXS8CYE1` (binary 8, CSC DBT), Heimdall `8378ba4` on Linux and MindTheGapps 17 ARM64 | Android booted with encrypted data and SELinux enforcing. Play Store, Wi-Fi, USB transfers and cameras worked. OTA with GApps remains untested. |

## OOM event reporting release 1793039898 — 2026-10-26

Kernel `f0f9fc67947a37d2e530367c227d228ec5d966d2` changes only the OOM
tracepoint and its call site. The other 1,241 project revisions and the actual
kernel config are identical to released 1793018822. The signed candidate is now
installed, locally validated and published as the exact tested bundle.

| Check | Result |
| --- | --- |
| Installation/data | Signed no-wipe sideload and Android boot; owner readiness after usual pattern/setup/hardware prompt. Saved marker checksum and setup flags survived installation and recovery round trip. |
| Live OOM compatibility | Actual fields match reader offsets/sizes. AMS program using the OOM ring buffer is now attached to `mark_victim` in system_server; it was absent in the baseline snapshot. Four LMKD listeners remain attached. |
| Network backports | Read-only queries confirm one program at each of 14 selected root-cgroup hooks. No production attachment was modified by the query. |
| Accounting/DMA-BUF | Both ABI wakelock suites: 6 pass / 2 expected skips each. Production accounting initialized with numeric duration. DMA-BUF: 1,024 buffers, concurrent allocation/free, 200 early closes and no retained owned buffers. |
| Retained protections/logs | Expected filesystem/JIT/userfaultfd settings, JIT blinding2 and no generated JIT symbols. No captured kernel failure patterns/BPF load errors; empty crash buffer. |
| Recovery | Actual matching kernel/config and full boot/DTBO/recovery hashes passed. Original vbmeta unchanged. Owner recovery-menu return and unlocked Android passed. |
| Cleanup | Final UID2000, Rooted debugging off, encrypted/unlocked data, enforcing SELinux; exact owned marker and temporary helpers removed. |
| Limits | No deliberate OOM/pressure test, end-to-end OOM record-content test, new public HTTPS OTA installation or fresh vbmeta-pair flash. Existing vendor/AVB/version-override and endurance limits remain. |

Full target-files/recovery/check-vintf-all build passed in 5m54s. Strict target
VINTF, compiled BTF boundaries/iterator types, CFI/KPTI/FORTIFY/refcount/JIT and
filesystem defaults, existing-key component signatures and whole-file OTA
signature pass. The actual compiled raw OOM tracepoint is 72 bytes with all
Android reader fields at expected offsets. BOOT/recovery packaged kernels match
the compiled kernel; extracted embedded config/release match target metadata.
OTA boot/DTBO and vendor recovery payload/updater hashes match signed images.
Policy/audio/USB/thermal/DTBO and the legacy native library bytes are unchanged.

Source manifests: [resolved candidate](../manifests/candidates/oom-tracepoint-20261026.xml),
[fork pins](../manifests/candidates/oom-tracepoint-forks-20261026.xml).
ROM SHA256: `50a3cb9756c3e9e956dfdc6d0821b8a2c8da05f03574ecd7f019f35beeda32bb`.
The preceding live audit found the old AMS OOM program loaded but not attached;
the repaired record layout now allows an actual AMS attachment. No deliberate OOM
or memory-pressure test was run. Read [the compatibility audit](bpf-vendor-compatibility.md)
before changing version selection or legacy library identities.

## Security/compatibility release 1793018822 — 2026-10-26

| Check | Result |
| --- | --- |
| Source/build | Only kernel differs from validated 1793017415; six maintained forks in full 1,242-project manifest. Full ROM/recovery/strict VINTF/policy/BTF/signing checks pass. |
| Codec and loader | Normal-UID lookup and 48-entry catalog cleanup exits 0. Earlier 1792969106 passed 8 loader tests in each ABI and removed the unsupported-FUSE load error while preserving fallback storage. |
| Actual protections | Full refcounts and Clang FORTIFY enabled; 672 emitted FORTIFY call sites. Live hardlink/symlink protection=1, FIFO/regular protection=2 and JIT blinding=2. No generated JIT symbol exports. |
| Behavioral tests | Cross-owner FS protection tests with child CapEff=0; 43 atomic cases; 1,024 unique concurrent fetch results; AOSP wakelock 6 pass / 2 expected skips per ABI; DMA-BUF 1,024 buffers / concurrent allocation / 200 early closes / 0 retained. |
| Accounting/logs | Initialized production map and numeric aggregate duration, no BPFloader errors or captured refcount/FORTIFY/CFI failure patterns; empty crash buffer. |
| Owner smoke | Original pattern/setup, video, Wi-Fi, cameras, speakers/AirPods, S Pen, rotate and File Transfer passed. |
| Update/data/recovery | Signed no-wipe update, FBE/data-marker/setup persistence, actual matching recovery/full boot-DTBO-recovery hashes and final menu-return/unlock passed. Original vbmeta unchanged. |
| Cleanup | Owned markers/native helpers/fixtures removed; UID 2000, enforcing SELinux and Rooted debugging off. No app-root/logger added. |
| Limits | No exhaustive CTS/VTS/security/codec/endurance certification or new public HTTPS OTA install. Existing AVB/closed-vendor/BPF-version compatibility limitations remain. |

ROM SHA256: `8524422271201c2423e452f15eb575c1de23691a3f15599b431edd55f0501b30`.
No new keys, manual vbmeta flash or wipe occurred. Publication was authorized
after these local tests; distribution verification is recorded below.

## Initial port validation (historical)

The owner’s SM-P613 booted the ordinary logger-free LOS24/Android17 build on
2026-10-23. Sources: device `44bda91`, kernel `75a416868`, unchanged vendor
`4388d72`; exact snapshot: [known-good.xml](../manifests/known-good.xml).

| Check | Evidence/status |
| --- | --- |
| Compilation | Full ROM and recovery passed; ordinary incremental build 7m31s |
| Recovery | Source-built Lineage Recovery 24 boots; ADB/sideload work |
| Ordinary system boot | Android setup completed; subsequent same-key update booted |
| Data | FBE encrypted; mapped userdata mounted; setup/settings survived update |
| SELinux | Enforcing in Android |
| Keymaster / Keystore | Services registered after permission-rule fix |
| ADB | Normal and opt-in root tested; rooted debugging disabled afterward |
| USB / charging | USB HALs registered, charging reported |
| MTP | MTP+ADB functions/re-enumeration checked; file transfer untested |
| Wi-Fi | Owner smoke test passed |
| Front/rear cameras | Owner smoke test passed |
| Speakers | Owner playback smoke test passed |
| S Pen | Owner writing/hover smoke test passed; pressure-level accuracy untested |
| Crash buffer | Empty after ordinary build boot; not an endurance test |
| Bluetooth audio | Release1792961358: AirPods Pro2 AAC playback, reconnect, speaker fallback and separate volumes passed. Microphone/calls/other headsets untested; see [Bluetooth findings](bluetooth-audio.md). |
| Deep suspend / battery endurance | Initial overnight confounded by background media; controlled baseline pending ([audit](battery-audit.md)) |
| microSD | Untested |
| Credential-protected encryption after update/reboot | Original pattern unlock and saved-file checksum passed on corrected signed build |
| OTA endpoint / v2 feed fetch | OTA-enabled build installed; owner confirms Updater refresh succeeds |
| Private signing | Candidate verified: 126 standalone + 28 nested APKs, 38 APEXes, OTA/recovery/AVB |
| Private-key hardware bootstrap | Clean install and Android boot passed |
| Same-key Android Updater local install | Corrected signed build installed and booted; original pattern/setup/test data retained |
| Advertised public OTA download/install | Passed: live feed → GitHub download → signature verification → recovery install → boot; original pattern/data/setup retained |

Manual sideload updates were installed with recovery status 0 and full boot/DTBO
readback matching OTA images. ZIP CRC, OTA certificate continuity, AVB image
verification, and actual system/vendor filesystem content were checked. The
installed imported vbmeta configuration uses flags 3; the device tree also
retains a VINTF kernel-requirements bypass. Those are inherited limitations,
not proof of verified-boot security or complete Android17/kernel compatibility.
The [VINTF audit](vintf-audit.md) reproduces the skipped kernel failure: three
missing toolchain-reporting symbols, followed by disabled kernel CFI. Genuine
CFI enablement and removal of the bypass remain unbuilt and untested.

The prototype is signed with public development keys. Its OTA SHA-256 is
`21d9fd0f505ff93b8cd8b418b719dbcb1eefcdece66853490a69bb433e2de90a`.
No prototype binary is offered as a public release.

The earlier OTA-enabled follow-up (device `d4723ed`, same kernel/vendor)
compiled successfully in 5m09s.
It passed ZIP/certificate continuity checks; OTA boot/DTBO match the preceding
working package byte for byte, and its actual product filesystem contains the
correct endpoint. It was installed by recovery sideload-auto-reboot without
wiping. The subsequent Android boot reports its unique new timestamp and URL,
boot complete, encrypted data, enforcing SELinux, normal ADB UID 2000, and an
empty crash buffer. Rooted debugging stays off. The owner confirmed the live
Updater refresh succeeds with the empty v2 feed. This does not establish a
public release-signed OTA download/install or a key-migration procedure.
Follow-up OTA SHA-256:
`869cb070f474168b62d7b7a527898d65b5f924cf79f8db26afedc3cf0822aedc`.

## Private-key signing and update tests

Persistent signing keys are initialized and the OTA public certificate is pinned
in `ota/release-cert.sha256`. APK/container signatures, APEX public-key/payload
signatures, nested APKs, actual recovery ramdisk OTA trust, AVB signatures and
Android whole-file OTA signatures passed. The prescribed presigned CTS self-test
shim is retained. Twenty local tooling tests pass.

The first private-key recovery refused its OTA because mapped extra keys created
duplicate ZIP names in `otacerts.zip`. The owner cancelled that installation.
The wrapper now deduplicates mapped extra keys and the verifier rejects such
archives. The regenerated recovery and matching vbmeta booted, with full image
readback and its live single-certificate trust archive checked. The corrected
OTA then passed recovery's real signature check and installed with status 0.
Its boot/DTBO/recovery/vbmeta partition hashes matched the signed bundle.

The clean private-key Android installation completed setup and reported
release-keys, FBE, SELinux enforcing, normal ADB UID 2000, rooted debugging off,
and an empty crash buffer. Its installed Updater APK matched the private platform
certificate. Android Updater imported and verified a newer same-key full OTA,
then rebooted to recovery and installed it without a format. The new build
returned with timestamp `1792773624` and setup flags intact.

The first credential-protected reboot exposed a Gatekeeper policy defect: the
correct pattern was rejected and user 0 stayed `RUNNING_LOCKED`. QSEECom in the
`tee` domain could not access `gatekeeper_vendor_data_file`. Device `4c68bc9`
moved the two existing narrow allow rules out of the unincluded private policy
directory into the active vendor policy. Neverallow checks passed; the compiled
policy delta contains exactly those two added allow rules. SELinux stayed
enforcing and no credentials or data were removed.

The repair installed with the same keys and no wipe, passed recovery signature
verification/status 0, and booted at timestamp `1792775285`. The owner's original
pattern unlocked it; the original saved-file checksum matched and Gatekeeper
AVCs disappeared. A subsequent same-source, newer signed build then imported,
verified and installed through Android Updater's local-update path. It booted at
`1792775790`, unlocked with that same pattern, and retained setup and the saved
file. Android reports FBE, enforcing SELinux, normal shell UID 2000, disabled
Rooted debugging and an empty crash buffer. The owner repeated Wi-Fi, both
cameras, speakers and S Pen smoke checks successfully.

First signed release source: device `4c68bc975d304483675ceab24e75c31ab2d2c515`, kernel
`75a416868f994657bb1095f9e76864525c184f84`, vendor
`4388d72aed64812cf27496986bcf8fb3af64bf1d`. Its exact snapshot is attached as
[source-manifest.xml](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/download/lineage-24.0-20261023-gta4xlveu-1792775790/source-manifest.xml). The follow-up vendor policy is byte-
identical to the successful repair. Final tested ROM SHA-256:
`3f6464a2673b86a23aaf690fa3789d007b122f5f521a420af6f60042f0cb8c8c`.
Matching candidate recovery SHA-256:
`da434b6e7b8dd095a88f86daff568b057b5d38fd17496d7c3ff61a7d1e4e2767`.
The exact final recovery and padded vbmeta were transferred together through
the documented Heimdall command. Recovery booted; full partition hashes and its
live single-certificate OTA trust matched the release assets. The earlier
same-key recovery performed the preceding local update test.

The first signed release and v2 feed entry are now published. Public asset sizes
and GitHub SHA-256 digests match the local bundle; the downloaded public checksum
file matches. Android Updater on the prior same-source build detected the newer
release, downloaded it from GitHub, and verified the package using the installed
OTA trust. The normal Install confirmation rebooted into the exact released
recovery, installed the package, and returned to Android at timestamp1792775790.
The owner unlocked with the original pattern and confirmed setup intact. The
original saved-file SHA-256 matched, user 0 was RUNNING_UNLOCKED, FBE and SELinux
enforcing remained active, normal ADB UID 2000 and disabled Rooted debugging were
verified, and the crash buffer was empty with no Gatekeeper AVCs. No factory
reset was used. Temporary test files/local-import entry were removed and the
original screen-awake setting restored. This is an actual advertised network
OTA test, in addition to the earlier local-import test.

Published release: [lineage-24.0-20261023-gta4xlveu-1792775790](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261023-gta4xlveu-1792775790). Bluetooth audio, microSD, deep suspend/battery endurance, MTP file transfer,
and S Pen pressure accuracy remain untested.

## Wi-Fi tablet and lock-icon follow-up

Device `eb9bc69ee6b6750f66258a55535fa41ff008541a` adds the Wi-Fi-only tablet
configuration and SystemUI padding overlay. Kernel/vendor/platform revisions
are unchanged. All 1,242 revisions match the current [resolved manifest](../manifests/resolved.xml).

The product reconfiguration required broad SDK/app rebuilds. Earlier attempts
were stopped by the host's memory-pressure manager. Resuming cached work with
four compile jobs and verified Go runtime budgeting completed target files in
17m34s. This is an incremental recovery time, not a clean-build benchmark.

Signed local-test build `1792785825` passed recovery sideload and Android boot
without a wipe. Actual signed target-file content confirms tablet characteristics,
no bundled Phone/Contacts/Messaging/SIM Toolkit APKs, no unconditional IMS feature,
and a matching embedded recovery image. Android retains the contacts provider
and picker needed by other apps; these are separate from the removed launcher app.
Verification passed for 120 standalone APKs, 37 APEX containers/payloads and 26
nested APKs, the single-certificate recovery trust, AVB and the whole-file OTA
signature, using the existing persistent signing identity.

Runtime reports `ro.build.characteristics=tablet`, no telephony feature, and
voice/SMS/mobile-data capability resources set to false. Lock-icon padding
resolves to `24.0dip`: 36px per side at the unchanged native 240dpi, leaving a
36px foreground within the unchanged 108px target. The owner confirmed the icon
looks normal. The original pattern, setup and saved-file checksum survived;
FBE, SELinux enforcing, normal shell UID 2000, Rooted debugging disabled and an
empty crash buffer passed. Owner Wi-Fi, both cameras, speakers and S Pen smoke
tests passed again.

The newer same-source build `1792787032` is the [published follow-up](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261023-gta4xlveu-1792787032).
Comparison of 3,779 executable/package entries finds only the expected recovery
installer's image-digest change; all APK/APEX/native-library and remaining binary
entries, boot/DTBO images and vendor policy match the locally tested build.

All 12 public asset sizes/digests and the downloaded checksum file matched.
The installed previous same-key test build detected the new entry through the
canonical HTTPS feed, downloaded the GitHub asset, completed signature
verification, and installed it through Updater's normal recovery flow. Android
booted at1792787032 without a wipe. Encrypted data unlocked, the saved-file
checksum and setup flags persisted, SELinux was enforcing, ADB UID 2000 and
Rooted debugging off passed, and the crash buffer was empty with no observed
Gatekeeper data AVCs. A further recovery/Android round trip repeated the data
and security checks.

Automatic recovery updating also passed: the exact released recovery booted at
1792787032, and full boot/DTBO/recovery partition readback matched the release
assets. Its live trust archive contains exactly the pinned OTA certificate.
Ordinary OTA retained the preceding vbmeta partition
(`95bafe991ff7875da220522abd1b916d92ba563eaff42447e3eac8d01be80f10`), with the
inherited flags3 configuration. The new matching vbmeta asset was validated on
the host; it was not manually flashed for this routine update.

ROM SHA-256: `7947f4ddff96e85dc5772a7a7a30474d430b55af2938e2223b7781634bd278d3`.
Recovery SHA-256: `856aa83f9cba5f113b25a04f72a6d95ca7703b4058e8a00e9957c471a5cf22a8`.
The same 47 private signing identities and owner-held encrypted backup were
retained. Initial tablet feed checks received GitHub's cached old feed; after
cache revalidation the regular Updater refresh detected the new build. No ROM
or endpoint change was needed.

The Clock home widget's one-row text size remains constrained by its height;
increasing widget height is the proposed layout workaround. The launcher layout
and global density/font scale were not changed. Bluetooth audio, microSD, deep
suspend/battery endurance, MTP file transfer and S Pen pressure accuracy remain
outside the completed smoke matrix.


## CFI and upstream maintenance candidate (2026-10-24)

The [VINTF audit](vintf-audit.md) records the CFI-only signed build `1792849929`
and its successful Android/recovery/data-unlock/hardware tests. The subsequent
[combined candidate](source-upstream-audit.md#combined-maintenance-candidate-2026-10-24)
is build `1792851872`, with [separate exact source pins](../manifests/candidates/maintenance-20261024.xml).
After local testing, the owner authorized publication as public release
`1792851872`. All 12 public asset sizes/SHA256 digests, downloaded checksums and
the canonical HTTPS feed matched the tested bundle.

Full target-files/recovery compilation and strict VINTF checks passed, using
authentic kernel metadata with enforcing CFI. Persistent signing identity and
whole-file OTA/component signatures passed. A no-wipe recovery sideload booted
Android, retained the existing pattern/setup and saved-file checksum, and passed
FBE, enforcing SELinux, UID 2000, Rooted debugging off and empty initial crash
buffer checks. WebView reports 156.0.8078.47. The owner confirmed Wi-Fi, both
cameras, speakers, S Pen and general operation.

Automatic recovery updating passed: recovery boots at the new timestamp and
full boot/DTBO/recovery partition readback matches the signed images. The live
kernel config matches in both Android and recovery. A recovery-menu reboot
returned to Android with the original pattern/setup and saved-file checksum
intact; security checks and an empty crash buffer passed again. The temporary
test file was removed afterward. Bundled vbmeta was validated on the host; no new manual vbmeta flash
or clean-install test was performed. No new public HTTPS OTA test was performed.
Bluetooth audio, microSD, deep suspend/endurance, MTP and detailed S Pen pressure
coverage remain outstanding; startup SELinux denials remain under investigation.

ROM SHA256: `1cf7987f98ca09088f7c2133886b60009b3e1d3eb69e2ce010ec4706e1c23733`.
Recovery SHA256: `e2d75e181e20c4b555531a17f94913c4a0cb65196fdf06bf6921097945254d71`.


The tablet already ran `1792851872` before publication, so no separate public
older-to-newer Updater installation was repeated for this release. Existing
public Updater tests above are historical; this release's new evidence covers
signed local installation plus public distribution. Persistent keys are unchanged.

A fresh download of the public ROM ZIP matched the tested bundle SHA256. The
tablet also fetched the canonical three-entry HTTPS feed successfully.


## Hardening candidate 1792860066 (not published)

The signed candidate uses deviceb07f055, kernel0c5ccf4fc and vendor1c0a6f2,
with the other1,239 projects unchanged from public1792851872. Exact source:
[hardening manifest](../manifests/candidates/hardening-20261024.xml).
ROM SHA256: `bc901b5f5f7c3d22f55cb823af89ebca8610c1435cead341c78d48bb34614d41`.

- Full build passed with duplicate-rule/ELF-copy/image-filtering checks enabled,
  all six restored vendor ELF variants checked, actual media dependencies
  installed and audited proprietary binaries unchanged. Policy/neverallow/APEX
  policy checks and strict target-files VINTF passed; real embedded kernel config
  matches OTA metadata. CFI is enforcing; KPTI and dmesg restriction are enabled.
- Existing-key signing verification passed for120 standalone APKs,37 APEX
  containers/payloads,26 nested APKs, recovery trust and AVB components, and the
  whole-file OTA signature. The persistent OTA identity is unchanged.
- Signed no-wipe sideload and Android boot passed. Owner confirmed the original
  pattern/setup, Wi-Fi, both cameras, speakers, S Pen and auto-rotate. H.264
  encoder/decoder creation passed; legacy software OMX names remain absent from
  the actual CAF registry, as on the baseline.
- Recovery booted with the candidate timestamp/kernel. Full boot/DTBO/recovery
  partition hashes match the signed images; vbmeta remains the exact original
  backup. Recovery detects KPTI forced on for KASLR. Android reports Meltdown
  Not affected after the upstream Kryo silver identification backport; this is
  kernel reporting, not independent CPU vulnerability certification.
- Compiled policy has three inherited permissive userdebug domains instead of
  nine; six unused vendor factory-test domains were removed. Live matching
  recovery labels passed51 wakeup targets and3 SM5714 battery attributes, and
  vendor sensor child labels were present. Ordinary Android ADB does not expose
  the complete kernel audit stream, so elimination of all AVCs is not claimed.
- The final recovery-menu Android return retained unlocked encrypted data and
  the saved-file checksum. SELinux enforcing, normal UID 2000, Rooted debugging
  off, release-keys, expected WebView and an empty crash buffer passed. The owned
  temporary marker and probe DEX were removed. No reset, new keys, app-root or
  public OTA publication occurred.

See the [exceptions follow-up](build-exceptions-audit.md) for the recovered
boot-only diagnostic/recovery-updater hazard and Samsung's rejection of
verification-enabled custom vbmeta. AVB enforcement, old closed vendor components,
performance/endurance and broad CTS/VTS coverage remain separate limitations.


## USB and hardening release 1792876959 (2026-10-24)

Signed candidate **1792876959** uses device02b4ef7, kernel0c5ccf4fc and
vendor1c0a6f2; see the [candidate manifest](../manifests/candidates/usb-mtp-20261024.xml)
and [USB investigation](usb-mtp-audit.md). Only the device project differs from
the tested hardening candidate. ROM SHA256:
`d3ab698672ad0aa5d0c40f1945bb7e1c47fee0653cb9f9ac48c0b324a12c75ab`.

- Compilation, strict VINTF, kernel-config/metadata identity and existing-key
  APK/APEX/AVB/recovery trust/whole-OTA signature checks passed. Kernel, DTBO,
  compiled SELinux policy and shared QTI USB init are byte-identical to the
  tested hardening candidate. Normal boot selects HAL ownership configfs2.
- Signed no-wipe sideload and Android boot passed. Original pattern/setup and
  saved-file checksums persisted. File encryption, enforcing SELinux/CFI/KPTI,
  normal ADB UID 2000, disabled Rooted debugging and empty crash buffer passed.
- Five USB mode selections passed with exactly one ADB interface, plus one MTP
  interface when selected. ADB reattached without host-server restarts or
  debugging toggles. KDE KIO host/tablet/readback checksums matched. The owner
  confirmed physical unplug/reconnect and Dolphin browsing/file copying.
- Matching recovery boot and full partition readback passed. Boot SHA256:
  `1994ed1379fb833feabf8cf02f987e77fd320908a6bc26ef465df530a1ee7e27`;
  recovery SHA256:
  `f32a9b47f7dd5a2770be8383d99f047bf3da7b9f978e98ab55d21b3cd674770c`.
  DTBO matches the preceding candidate. Vendor recovery payload/updater target
  matches this recovery; original live vbmeta remains unchanged.
- Final recovery-menu Android return retained unlocked data and both saved
  probes. A further MTP/KDE checksum readback passed with one ADB interface.
  Both owned probes were removed, the post-reboot USB selection restored and
  normal ADB/Rooted debugging off verified. Owner files were left untouched.

The owner then authorized publication of this exact tested build as 1792876959.
All 12 public asset sizes and SHA256 digests, downloaded checksums and ROM, and
the canonical HTTPS feed matched the tested bundle. No wipe, new keys, app-root
or audio changes occurred. These checks establish the tested USB behavior;
long-term cable/host reliability and broader compatibility remain separate tests.


The tablet already ran 1792876959 before publication. Signed local no-wipe
installation and recovery/Android testing are separate from public distribution:
no additional older-to-newer public Updater installation was repeated. Earlier
public Updater installation tests remain historical evidence. Persistent signing
keys are unchanged. The release includes the hardening fixes tested in1792860066.


A subsequent [read-only correctness/performance review](performance-followup-audit.md)
identified thermal-framework integration and launch-bandwidth hint issues plus
compatibility/tuning follow-ups. These are investigation findings, not new
performance or hardware pass results. Release1792876959 and its OTA assets are
unchanged; no settings, root mode or ROM were modified during that review.


## Thermal and launch-hint release1792894491

Device f38d06f8845b55cf1011445b0b64aa4411c3fc14; kernel0c5ccf4fc/vendor1c0a6f2
unchanged. Exact source: manifests/candidates/performance-startup-fix-20261024.xml.
Signed ROM SHA256:
`a8fee3b61b96d8cb087401a00aa2e1888b1436b732f5852d8ca4489bf01d0199`.
Recovery SHA256:
`2c4d23d7e17094289c728bd3434cabe7183e96acdd2f4d44c20acb5a841b78ed`.
Boot/DTBO remain byte-identical to public1792876959. Full live partition hashes
matched, and original vbmeta95bafe991ff7875d… remained unchanged.

Full build/strict VINTF, existing-key APK/APEX/AVB/whole-OTA signatures, signed
no-wipe installation, Android boot and recovery round trip passed. Owner confirmed
usual pattern/setup, Wi-Fi, both cameras, speakers, S Pen, auto-rotate and Dolphin
File Transfer. Final unlocked data/checksum, FBE, enforcing SELinux, actual kernel
config, UID 2000, Rooted debugging off and empty crash buffer passed. Standard
thermal AIDL HAL reports four CPU/GPU/battery readings; repeated samples, raw-unit
scaling, thresholds and listener registration checked. No induced-hot callback,
calibrated skin/headroom or battery-endurance certification. Small Settings
startup samples showed no meaningful speed change. See the performance audit.

Predecessor1792893543 is rejected: thermal init scheduled after boot completion
blocked framework boot waiting for declared IThermal. Corrected on-boot startup
is hardware-tested above. All temporary marker/Perfetto files were removed.
No public OTA release/feed advancement was requested or performed.


The owner subsequently authorized [publication of1792894491](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261024-gta4xlveu-1792894491). All12
public asset sizes and SHA256 digests, a fresh downloaded ROM/checksum file, and
the canonical five-entry HTTPS feed fetched by host and tablet matched. The
public bundle is byte-identical to the locally installed signed ROM. No further
older-to-newer public Updater install was performed because the tablet already
ran this exact timestamp. Earlier no-publication statements describe local-test
history. Live source pins and feed now identify this release.


## Locally tested DMA-BUF + thermal candidate (2026-10-25)

Installed signed candidate **1792944959**, kernel **dc07aa16fd2e**, includes
thermal empty-query fix **d4f83b6** and the DMA-BUF/BTF/ARM64 JIT repairs. Exact
[resolved inputs](../manifests/candidates/dmabuf-jit-20261025.xml) and
[fork pins](../manifests/candidates/dmabuf-jit-forks-20261025.xml) are separate
from released manifests. Public release/feed remain **1792894491**.

Full ROM/recovery build, strict VINTF with genuine kernel metadata, existing-key
component/OTA signatures and actual embedded BTF checks passed. Signed no-wipe
installation, Android boot, owner original pattern/setup and Wi-Fi, both cameras,
speakers, S Pen, auto-rotate, video and Dolphin File Transfer passed. Live Android
BPF loader pins the DMA-BUF iterator; framework/native accounting works. The
1,024-buffer/four-read-size test, ten concurrent scans/2,667 allocation-free
operations and 200 early-close cycles passed without retained owned buffers.
Six follow-up samples and actual kernel BTF equality passed. No new observed
kernel faults or crash-buffer entries; userspace perf recording works.

The actual matching recovery booted with the exact config and full boot/DTBO/
recovery hashes; prior vbmeta remains unchanged. Recovery-menu reboot, original
unlock/data-file persistence, FBE, enforcing SELinux, UID 2000, Rooted debugging
off and empty crash buffer passed. Owned marker/probe/helpers removed. No new
public HTTPS OTA install, fresh-install, long endurance, induced ARM64 fault or
measured performance/battery improvement is claimed. See
[DMA-BUF findings and rejected candidates](dmabuf-accounting.md).


## Published DMA-BUF and thermal-query update

The owner subsequently authorized [release1792944959](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261025-gta4xlveu-1792944959), the exact locally
tested signed bundle above. All 12 asset sizes and GitHub SHA256 digests, a fresh
public ROM/checksum download and the canonical six-entry HTTPS feed fetched by
host and tablet matched. Public resolved/fork manifests pin kernel dc07aa16f,
Pixel d4f83b6, device f38d06f and vendor1c0a6f2. Earlier unchanged-feed statements
record the local-test stage. The tablet already ran this timestamp; no additional
older-to-newer public Updater installation is claimed. Local signed no-wipe,
data/hardware/accounting and matching recovery checks passed separately.


## Locally tested Bluetooth audio candidate 1792961358

Device038bb20 adds the standard AOSP AIDL Bluetooth audio provider; all other
1,241 project pins match release1792944959. See [Bluetooth findings](bluetooth-audio.md)
and manifests/candidates/bluetooth-audio-20261025.xml for exact inputs. Build,
strict VINTF, BTF checks, persistent-key component/whole-OTA signing and no-wipe
installation passed. Boot/DTBO images and kernel config are identical to the
release; audio XML/USB/SELinux/thermal inputs remain unchanged.

Actual provider registration and A2DP media output availability passed. Owner
confirmed AirPods Pro2 AAC playback, case/disconnect fallback to speakers,
separate device volume levels and playback after reconnect. Stream start/suspend
succeeded over software A2DP; no observed audio/Bluetooth AVCs, original A2DP
route rejection or crash-buffer entries. SCO microphone/call audio, other
codecs/headsets and long-term audio endurance remain untested. Other hardware
smoke results belong to the source-identical underlying released components;
no new full hardware matrix is claimed for this focused follow-up.

Matching actual recovery/config and full boot/DTBO/recovery partition hashes
passed, prior vbmeta unchanged. Final recovery-menu Android return/owner unlock,
data/test-file persistence, setup flags, FBE, enforcing SELinux, normal UID 2000
and Rooted debugging off passed. Owned test marker removed; no root was needed.
Public release/feed remain1792944959; no new OTA publication requested.


## Published Bluetooth media update1792961358

The owner authorized [publication](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261025-gta4xlveu-1792961358) of the exact signed locally tested
1792961358 bundle. All12 public asset sizes/GitHub SHA256 digests, downloaded
ROM/checksum file and canonical seven-entry HTTPS feed fetched by host/tablet
matched. Released manifests pin device038bb20, kerneldc07aa16f, vendor1c0a6f2
and Pixeld4f83b6. Earlier unchanged-feed/no-publication statements describe the
local-test stage. The tablet already ran this timestamp, so no additional
older-to-newer public Updater installation is claimed. Actual signed no-wipe,
AirPods playback/switch/reconnect and recovery/data/security checks passed
separately. Rooted debugging remains off; existing signing identity unchanged.


## Published security and compatibility update1793018822

The owner authorized [release1793018822](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261026-gta4xlveu-1793018822) after the documented staged tests.
The exact tested signed ROM was published without rebuilding. All 12 asset sizes
and GitHub SHA256 digests, downloaded checksum file, fresh public ROM hash and
canonical eight-entry HTTPS feed on host/tablet matched. Released resolved/fork
manifests pin six maintained forks; only kernel, frameworks/av and BPF loader change
from 1792961358. Existing identity and rollback releases are preserved.
The tablet already ran this timestamp, so no separate older-to-newer public
Updater installation was repeated. Local signed no-wipe, owner hardware, runtime
protection/accounting and matching-recovery/data checks passed independently.
Rooted debugging remains off. Known AVB/vendor/compatibility/endurance limits
remain documented; no new battery/performance or formal certification claim.


## Published OOM reporting update 1793039898

The owner authorized [release 1793039898](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261026-gta4xlveu-1793039898) after signed local installation,
hardware, live BPF and matching-recovery/data tests. The exact tested ROM was
published without rebuilding or changing keys. All 12 public asset sizes and
GitHub SHA256 digests, downloaded checksums, fresh public ROM hash and canonical
nine-entry HTTPS feed on host/tablet matched. Only kernel f0f9fc679 differs from
1793018822; the other 1,241 project pins and nine legacy native libraries are
unchanged. ROM SHA256:
`50a3cb9756c3e9e956dfdc6d0821b8a2c8da05f03574ecd7f019f35beeda32bb`.

The tablet already ran the exact timestamp before publication, so no additional
older-to-newer public Updater installation is claimed. Local installation and
actual AMS attachment/accounting/DMA-BUF/recovery/data proof are separate from
distribution checks. No deliberate OOM/end-to-end OOM record-content test or
new manual vbmeta flash occurred. Rooted debugging remains off. Existing
AVB/vendor/version-override and endurance limits remain documented.

## Assisted GPS release 1793279242 — 2026-10-29

Device `1099a44` and vendor `ec725c3` on `fix/los24-assisted-gps` move XTRA
supervision to init, changing only two of 1,242 released project revisions.
Full build/strict archive VINTF, signing/image/component/whole-OTA checks passed.
Signed no-wipe sideload, original pattern/setup/data persistence, owner available
hardware checks, enforcing/FBE and actual matching recovery passed. Full
boot/DTBO/recovery hashes match; original vbmeta is unchanged.

Live toggle and enabled-state reboot passed. Enabled positive control captured
six A/AAAA questions for the three XTRA hosts. Off-state capture ran for 720.6 seconds
with 47 samples, zero matching DNS questions, zero XTRA processes/respawns, stable
other location processes and zero drops. The off setting/process absence survived
recovery-menu Android return. Ordinary ADB cannot read the vendor service-status
property; blank output is not interpreted as stopped. With assistance off, an
ordinary temporary probe recorded 94 fresh nonmock GPS fixes, up to 23 satellites used;
owner confirmed fixes. No coordinates recorded and no cold-start benchmark claim.

Final UID2000/rootdebugOFF/encrypted-unlocked/enforcing/crash0 passed. Probe,
owned marker, capture/PID files and root helper removed; AGPS0 and screen-awake0
retained. All 1,655 compared vendor bin/lib archive entries and kernel/config/policy
match the release except the generated recovery installer; paired config and
matching signed recovery payload verified. No new keys, wipe or manual AVB flash.

Exact ROM SHA256:
`2228d2fd11dff98a99394ddecb0a1418e9b6847ec8bf06305dc37863b4de6135`.
[Implementation, scope and evidence](assisted-gps.md) and candidate manifests
record the tested source. The exact 12-asset bundle is [published](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261029-gta4xlveu-1793279242). Installed and public release,
source pins and the 10-entry feed now identify1793279242. All public asset sizes/
GitHub digests, downloaded checksums, fresh ROM hash and host/tablet canonical
HTTPS feed matched. The tablet already ran the tested candidate, so no additional
older-to-newer public HTTPS OTA installation is claimed.
