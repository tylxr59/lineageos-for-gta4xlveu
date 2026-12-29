# Port findings

## Scheduler group limit

On build `1798031387`, the root group and five children exhausted the
kernel's six schedtune slots. The [LineageOS sm8150 change](https://github.com/LineageOS/android_kernel_qcom_sm8150/commit/4a6b6ab5a1e403c66326d8591d9f8f357c8a1eb7)
raises the limit to eight. On the same SM-P613 running `1798551444`,
`/proc/cgroups` reported eight schedtune groups and both
`/dev/stune/nnapi-hal` and `/dev/stune/foreground-boost` were present.
The groups were also present on `1798555740`. This confirms group creation. Performance and battery impact remain unmeasured.

## Codec2 HD integration

The [combined candidate](../manifests/candidates/codec2-hd.xml) adds
ctackes's [TrueHD](https://github.com/tylxr59/android_external_ffmpeg_codec2/pull/1)
and [DTS-HD](https://github.com/tylxr59/android_external_ffmpeg_codec2/pull/2)
decoders to the optional HIDL store. Both downmix to stereo PCM16 at the
source rate. Atmos object rendering and bitstream passthrough remain outside
the scope of this store.

TrueHD accepts Android's `audio/vnd.dolby.mlp` and Media3's `audio/true-hd`.
After a flush the decoder waits for major sync. Only skipped units in the
first group that produces PCM shift its timestamp, including during negative
preroll. DTS-HD uses `audio/vnd.dts.hd` and accepts complete core-plus-extension
or coreless packets grouped up to 128 KiB. The ordinary DTS path stays
core-only with a 32 KiB limit.

On SM-P613 build `1798031387`, Android's Matroska extractor mapped FFmpeg's `A_DTS`
label to ordinary DTS even for DTS-HD MA. The core-backed track played
through the core decoder and the coreless track failed. Changing the label
to `A_DTS/LOSSLESS` while keeping the audio bytes intact selected the HD
decoder for both. Players that inspect the payload can also request the
HD decoder directly. Explicit HRA and MA profile lookups returned no match.

The follow-up [framework mapper](https://github.com/tylxr59/android_frameworks_av/pull/1)
and [component](https://github.com/tylxr59/android_external_ffmpeg_codec2/pull/3)
let apps request DTS-HD High Resolution Audio or Master Audio explicitly.
The component advertises only those two profiles. FFmpeg still detects the
actual profile from the audio packets when the app omits it.

`C2SettingResultsBuilder::plus` keeps the status of its left-hand side. The
profile setter started from `Ok()`, so an unsupported profile returned `C2_OK`
alongside a field failure on SM-P613. [Codec2 429aa0f](https://github.com/tylxr59/android_external_ffmpeg_codec2/commit/429aa0f0a22f584090e76c186594c051483ff099)
starts from `BadValue` and still restores the previous value.

For local Matroska files, the [extractor](https://github.com/tylxr59/android_frameworks_av/pull/2)
checks generic `A_DTS` tracks for standalone lossless XLL. It scans up to
32 entries in the first cluster once, retaining earlier blocks so that
track order cannot consume the budget twice. It inspects at most 260 bytes
of the first frame per eligible track. WebM, live, caching, prefetching
and content-encoded inputs skip this check. Core-bearing streams keep the
ordinary DTS route, so generic core-backed 7.1 lookup remains unresolved.
Record the track MIME, requested profile and actual decoder separately
when collecting [playback results](testing.md#codec2-hd-integration).

## Codec2 audio prerelease

Prerelease `1797868368` adds AC-3, E-AC-3 and DTS core to the
[January kernel candidate](../manifests/candidates/rc-202601.xml).
The [resolved candidate manifest](../manifests/candidates/codec2-dts.xml)
pins the following sources. The earlier two-project manifest records the
upstream starting point only.

| Project | Revision |
| --- | --- |
| device/samsung/gta4xlveu | [1653355](https://github.com/tylxr59/android_device_samsung_gta4xlveu/commit/16533554f66cd46b37f6e64c4584494567118260) |
| external/ffmpeg_codec2 | [3cd0fd5](https://github.com/tylxr59/android_external_ffmpeg_codec2/commit/3cd0fd523a8540ec3fbc60714799265514b98d98) |
| external/ffmpeg | [4528a5d](https://github.com/LineageOS/android_external_ffmpeg/commit/4528a5d4c49d5d520f843284bbb4e8c9cc1c6e03) (LineageOS 9.0.2, unchanged) |

The platform selects one Codec2 transport. Qualcomm uses HIDL `default`, so
the new ARM64 vendor service registers HIDL 1.2 `default1`, allowed by FCM 7.
It adapts the [former LineageOS service](https://github.com/LineageOS/android_external_ffmpeg_codec2/commit/b2a14bc829e82c315b0415478d15761068a00c03)
and leaves the AIDL target separate. Init starts it in class `hal` under
`mediacodec` with the platform Codec2 seccomp policy and the FFmpeg extension.
The component list and both creation paths accept only AC-3, E-AC-3 and DTS core.
These decoders run on the CPU. On the AC-3/E-AC-3 prototype, Android reported
`isVendor()=true`, `isHardwareAccelerated()=false` and `isSoftwareOnly()=false`.

The general FFmpeg wrapper takes one decoded frame per work item and describes
bitrates only through 320 kb/s. This target handles complete syncframes grouped
in one input, keeps dependent substreams together and downmixes to stereo PCM16
at the source rate. Each input is limited to 32 KiB and 49,152 output sample
frames. No passthrough, JOC MIME registration or Atmos rendering is provided.

Android maps Matroska `A_DTS` to `audio/vnd.dts`. The DCA decoder consumes
a whole packet after one core, so the wrapper splits grouped cores at their
declared frame boundaries and skips appended extension data by length. FFmpeg
runs with `core_only=1`. The advertised limits follow Android's DTS capabilities
of 44.1 or 48 kHz, up to six input channels and 96–1,524 kb/s. The store does
not register DTS-HD or DTS-UHD. Tracks exposed separately as `A_DTS/LOSSLESS`
use a different MIME type. Players can still request transcoding.

**Startup risk.** The framework waits for every declared HIDL store. All three
decoders worked after boot and a controlled service restart on the SM-P613.
A persistent startup failure could still block system codec discovery.
Keep the package, VINTF fragment and audio XML together. Include
both pinned FFmpeg projects in security reviews and review distribution rights
before publication. See [validation](testing.md#codec2-audio-prerelease).

The [development branch](building.md#codec2-development) adapts
[ctackes's switch](https://github.com/ctackes/android_device_samsung_gta4xlveu/commit/6c01bdefe3c44a4469a31cf7dc2c97f9fdceef28)
to the HIDL 1.2 service. `GTA4XLVE_FFMPEG_AUDIO=false` omits the service
and its VINTF fragment. The common catalog still includes
`media_codecs_ffmpeg_audio.xml`, which contains an empty `<Included />`
in that mode. Add new decoder declarations only to the enabled file.

The [speaker audio audit](audio-audit.md) records the current vendor calibration,
TI amplifier route, AudioFX capabilities, unresolved ACDB table errors and the
checks required before audio tuning. It made no changes to tablet audio settings.

The pinned Sevenrock LOS24 baseline compiled unchanged, but compilation did not
establish bootability. Initial boot testing on SM-P613 found four independent defects.

| Defect | Evidence | Fix |
| --- | --- | --- |
| Missing recovery init | New ramdisk lacked init.recovery.qcom.rc; init could not establish bootdevice/cache paths or USB/backlight setup | Device `e44d4d7`: explicitly copy recovery/root/init.recovery.qcom.rc with PRODUCT_COPY_FILES; remove unused TARGET_RECOVERY_DEVICE_DIRS |
| Removed reserved memory | Baseline recovery returned to Download Mode; replacing only DTB with the installed known-good DTB booted the new kernel/recovery | Kernel `75a416868`: restore five-line disp_rdump_region@9c000000 node and symbol in atoll.dtsi |
| Obsolete ueventd path | init reached storage, but QSEECom/ION nodes had restrictive default permissions and Keymaster could not register | Device `78014df`: install rules at vendor/etc/ueventd.rc, imported by Android17, instead of vendor/ueventd.rc |
| Missing USB controller | QTI gadget HAL exited “UDC name not defined”; system_server watchdog stack waited in UsbService boot phase, causing repeated animation | Device `44bda91`: vendor.usb.controller=a600000.dwc3, matching live UDC and boot command line |

The working DTB matches the original installed DTB byte for byte. This retains
the newer kernel’s clone3/TLS backports and module signing; no kernel downgrade
or global SELinux relaxation was needed. The DTB substitution establishes the
node’s practical requirement on this tablet without claiming a proven internal
bootloader failure mechanism.

A temporary userdebug cache logcat service was used to capture logs before
userdata mounted. It was removed from source and actual final system image.
No diagnostic logger should enter a public build.

The source forks preserve imported lineage-24.0 branches. Working fixes are on
device fix/los24-usb-controller and kernel fix/los24-boot-dtb; the OTA candidate
adds one product property on device fix/los24-updater. The exact known-good and
current-candidate manifests preserve all platform project revisions separately.

During testing, plain `adb reboot` once returned to recovery. Recovery-menu
normal reboot uses `sys.powerctl=reboot,userrequested,recovery`; with the BCB
command clear, that route consistently booted Android. Read actual state before
using this workaround. Recovery ADB may need Advanced → Enable ADB after each
sideload. Successful adb transfer alone is insufficient: check recovery status 0.

Heimdall recovery/vbmeta transfers worked after fresh entry into the blue Samsung
Downloading screen using amo13/Heimdall commit
`8378ba4081875e220d31815ccb7e907112c16481`. Reusing a stale USB session failed
before transfer. Fastboot answered queries but rejected flash commands; it is
not the supported installation path. No PIT rewrite or bootloader firmware
flash was needed. Original partition backups and rollback resources are local.

## Release-signing trust archive

The first private-key recovery booted, but refused the matching signed OTA before
signature verification. Its log reported `Duplicate entries in archive` while
opening `otacerts.zip`, followed by `Failed to load keys`. Mapping the upstream
extra Lineage recovery key to our primary release key made releasetools write the
same ZIP filename twice. Checking certificate fingerprints alone missed this.
The install was cancelled rather than accepting the signature warning.

The signing wrapper now removes extra OTA/recovery keys that map to an already
listed primary identity before invoking releasetools. It handles the empty
`META/otakeys.txt` case, which falls back to `default_system_dev_certificate`.
The original unsigned archive and persistent keys remain unchanged. Component
verification rejects empty trust archives and duplicate ZIP entries, including
inside the actual recovery ramdisk. The regenerated image booted and accepted the signed OTA with a real recovery
whole-file signature check and installation status 0.

## Pattern unlock after reboot

The first signed same-key update installed through Android Updater and booted,
but a correct setup-created pattern was rejected after restart. This was the
first credential-protected reboot test; an update-triggered reboot exposed the
defect without establishing that the update introduced it. User 0 remained
`RUNNING_LOCKED`. QSEECom in the `tee` domain was denied read/search access to
`gatekeeper_vendor_data_file`, and Samsung Gatekeeper reported secure-failure-
record load/save errors (`-506`).

The tree already had the intended directory/file allow rules in
`sepolicy/private/tee.te`, but BoardConfig includes only the vendor and
system_ext/public policy directories. Device `4c68bc9` moves these existing
narrow rules to `sepolicy/vendor/tee.te`. The real build/neverallow checks passed. A no-wipe, same-key repair restored
the original pattern and saved data with SELinux enforcing. A subsequent signed
Android Updater local install also retained the pattern/setup/test file, with
no further Gatekeeper AVCs. Never remove lock settings or set SELinux permissive
to make this test appear successful.

## Cosmetic sizing on the first release

The very small lock-screen padlock is reproducible at the native 1200×2000,
240 dpi configuration (font scale 1.0; resolution scale 1.0), without a display-size
override. On this non-UDFPS device, SystemUI's `DefaultDeviceEntrySection` creates
a 72 dp device-entry icon container:108 px at density 1.5. The running resource
`com.android.systemui:dimen/lock_icon_padding` resolves to 48 px on **each side**,
and `DeviceEntryForegroundViewModel` passes that padding to the foreground image.
The live view bounds are 108×108 px, leaving only 12×12 px for the drawable.

Device `eb9bc69` adds a SystemUI resource overlay setting
`lock_icon_padding` to 24 dp: at the default density this leaves 36 px (24 dp)
of foreground space inside the unchanged 108×108 px touch target. It also
switches from `full_base_telephony.mk` / `common_full_tablet.mk` to
`full_base.mk` / `common_full_tablet_wifionly.mk`, sets
`PRODUCT_CHARACTERISTICS := tablet`, and removes the unconditional IMS feature
declaration. The cellular product packages (Phone/Dialer, Contacts and Messaging)
are no longer inherited. Shared Qualcomm vendor components and the existing
SKU-specific LTE permission are retained; this does not add SM-P619 support.
No global density or font-scale override is used. See [testing](testing.md)
for build and on-device validation of this follow-up. Runtime lookup now returns
`24.0dip`, and the owner confirms normal icon appearance on the signed update.

The built-in Clock digital home widget is a separate sizing case. A 4×1 widget
on the six-column/five-row launcher grid gets about 684×180 px. DeskClock's
`DigitalAppWidgetProvider` searches for a font that fits **both** dimensions;
one row constrains the clock even when it is wide. The device's maximum widget
clock-font resource resolves to 124 dp, so a low global font cap is not the cause.
Long-pressing the widget and increasing its **height** to two or more grid rows
should allow a larger clock. This is a layout workaround inferred from measured
bounds and source behavior, not a tested resize or a platform rendering fix.
No density/font-scale settings or launcher layout were changed in this audit.
Screenshots and raw diagnostic dumps remain private local artifacts.


## Remaining build/security exceptions

See [the 2026-10-24 audit](build-exceptions-audit.md) for disabled KPTI, three
build-validation exceptions, four vendor ELF-check exclusions, known AVB/vendor
limitations and unresolved runtime policy checks. The audit made no source or
tablet changes; findings are separate from the resolved CFI/VINTF defects.

## Assisted GPS switch and XTRA supervision

Release 1793039898 continued vendor XTRA retries after disabling Assisted GPS.
The framework control property has no consumer in the selected Samsung prebuilt
GPS utility. The paired candidate gives init ownership of XTRA while retaining
vendor binaries and other services. See [findings and validation](assisted-gps.md).

## Inherited swappiness write has no effect

The inherited device init writes `vm.swappiness 145`, but this 4.14 kernel
limits the value to 0–100, so the write fails. Qualcomm's post-boot memory
script, which would set 100, returns early by design. A rooted read of release
1793916221 on 2026-11-27 showed swappiness 60 (kernel default), page-cluster 3,
min_free_kbytes 7319, extra_free_kbytes 28125 (three 2000×1200 frames),
watermark_scale_factor 10, and 4 GiB lz4 zram at swap priority -2. These are
working memory settings, not a known defect. Device `ca4bc70` removes the dead
write for the December candidate; effective tuning is unchanged. The similar
`bg` memory-cgroup swappiness write in init.qcom.rc targets a path absent on
this release and was left alone.

## Concurrent microphone capture (issue 8)

Read-only plus temporary rooted tests on release 1793916221 (2026-11-28)
reproduced the [issue 8](https://github.com/tylxr59/lineageos-for-gta4xlveu/issues/8)
symptom without GApps. Policy gives `primary input` `maxOpenCount`/`maxActiveCount`
2, so a second client gets a second HAL input stream. With
`vendor.audio.feature.concurrent_capture.enable=true`, the CAF HAL assigns the
first stream `USECASE_AUDIO_RECORD` and moves the second onto
`USECASE_AUDIO_RECORD_COMPRESS2` (compress device 37, MultiMedia17). On this
tablet that stream never delivers data: `cin_read` loops on poll timeouts, so the
client gets no audio. An idle, never-started AudioRecord held by another process
is enough to trigger it, because the HAL claims the record usecase when the
stream opens. The stream stays broken after the other client goes away.

A temporary bind mount with `primary input` 1/1 (the AOSP default), followed by an
audioserver restart, made clients share one `audio-record` stream. Both the
held-recorder case and two active recordings (VOICE_RECOGNITION plus CAMCORDER)
then received audio. The original file was restored afterwards. Device `7d94767`
sets both `primary input` and `record_24` to 1/1. A pair spanning those two
profiles (16-bit and 24-bit) can still reach the compress usecase. The HAL's `err_open` path also clears
`pcm_record_uc_state` without checking which stream owns it.

The Samsung DBMDX sound-trigger HAL (`sound_trigger.primary.atoll.so`, DBMD8 DSP,
OK Google firmware supported) reports `supportsConcurrentCapture=false`. It does
not export the `sound_trigger_hw_call_back` that the CAF audio HAL looks for, so
the audio HAL runs without its sound-trigger extension (`st_dev NULL`). The
framework concurrent-capture handler still pauses recognition during captures.
Whether a GApps DSP hotword model adds a further failure is unverified.

## Camcorder level and unprocessed capture

The CAF HAL's input device names are aliased to Samsung's mixer paths near
the end of `mixer_paths.xml`. A speaker-to-microphone loopback (1 kHz tone;
`tools/device-smoke`) on 2026-11-28 measured these levels with the tablet flat:

| Source | HAL device / mixer path | ACDB id | Before | After device `7a781a4` |
| --- | --- | --- | --- | --- |
| MIC | `handset-mic` → `voip-comm-handset-mic` (TX_DEC 104, ADC 10) | 57 | -24.5 dBFS | unchanged |
| CAMCORDER (mono and stereo) | `camcorder-mic` | 4 | -56 dBFS (`camcorder-main-mic`, TX_DEC 92, ADC 0) | -27 dBFS (main mic, TX_DEC 104, ADC 10) |
| VOICE_RECOGNITION | `voice-rec-mic` | 4 | -29 to -35 dBFS | unchanged |
| VOICE_COMMUNICATION | VoIP path | 58 | -24.5 dBFS | unchanged |
| UNPROCESSED | `unprocessed-mic` | 143 | all-zero samples; `unable to find path 'unprocessed-mic'` | signal present, about -71 dBFS |

The ACDB id is not what made camcorder audio quiet: VOICE_RECOGNITION uses the
same id 4 at a normal level. Samsung's camcorder path gains assume the stock
HAL's processing. Samsung's ACDB has no id 143 (`CmnDevinfo ... 0x8F not found`), but
remapping UNPROCESSED to 57 or adding mixer gain left it near -71 dBFS. Its low
level remains unexplained and is not claimed fixed. Camera AAC profiles are
stereo; a stereo CAMCORDER capture uses the same mono `camcorder-mic` route on
both channels.
