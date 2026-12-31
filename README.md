<h1 align="center">LineageOS for Galaxy Tab S6 Lite (SM-P613)</h1>

<p align="center">
  Unofficial LineageOS 24 (Android 17) builds, source manifests, and OTA updates for the Galaxy Tab S6 Lite (SM-P613).
</p>

<p align="center">
  <a href="https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/latest">Latest release</a> ·
  <a href="docs/installing.md">Install guide</a> ·
  <a href="CHANGES.md">Changelog</a> ·
  <a href="LICENSE">MIT License</a>
</p>

---

An independent, unofficial LineageOS 24.0 / Android 17 port for the Samsung Galaxy Tab S6 Lite 2022 Wi-Fi (`SM-P613` / `gta4xlveu`), based on Sevenrock's port and gta4xlve-dev / danielml3's work. This repo hosts installation docs, reproducible source manifests, and the signed OTA feed; the maintained ROM forks are linked in [docs/building.md](docs/building.md#sources). Google apps and app-root tools are not included.

> [!WARNING]
> **SM-P613 only.** Do not flash these images on the 2020 Exynos SM-P610/P615 or the LTE SM-P619.

## Codec2 audio test build

[Download the signed prerelease for SM-P613](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/codec2-24.0-20261221-gta4xlveu-1797868368)
to test AC-3, E-AC-3 and DTS core in apps that use Android MediaCodec. Audio
is decoded locally to stereo. Apps may still transcode or use their own decoders.
See the [test results](docs/testing.md#codec2-audio-prerelease) and
[exact sources](manifests/candidates/codec2-dts.xml).

**Testing TrueHD and DTS-HD?** The [January RC manifest](manifests/candidates/rc-20261229.xml)
combines both formats with the December 29 LineageOS 24.0 updates. See the
[build instructions](docs/building.md#codec2-development) and
[test status](docs/testing.md#codec2-hd-integration). The signed ZIP above
predates both additions and the build switch.

This test build is distributed separately from the stable Updater feed.
Back up first. If you're already on an older signed release from this project,
follow the manual [same-key update instructions](docs/installing.md#updates).
If you're coming from another ROM or signing key, read the first-install guide
before flashing. To return to stable, wait for a newer signed release.

## What works

Encrypted data and SELinux enforcing (checked on every release), Wi-Fi, front/rear cameras, speakers, S Pen writing and hover, Bluetooth audio (AAC media + reconnect), USB debugging/MTP/charging, an Assisted GPS toggle for Qualcomm background assistance, and signed OTA updates via **Settings → System → Updater**. See [docs/testing.md](docs/testing.md) for what remains unverified.

## Latest stable download

**[December security update (`1796845291`)](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261209-gta4xlveu-1796845291)** (LineageOS 24.0 / Android 17, platform security patch **2026-12-01**, closed-source vendor firmware at 2025-05-01). Adds the December 2026 Android security fixes and merged upstream LineageOS changes. Every release includes the ROM, matching recovery/vbmeta package, `SHA256SUMS`, and its exact source manifest.

## Installing and updating

**Requirements:** SM-P613 with an unlocked bootloader (trips Knox), Heimdall or Odin, and `adb`. Maintainer-tested on firmware base `P613XXS7CXJ1`; community-confirmed on `P613XXS8CYE1` ([#2](https://github.com/tylxr59/lineageos-for-gta4xlveu/issues/2)).

First installation requires a factory reset (as does migrating from danielml3's ROM or another signing key), so back up your files first:

1. Download the release ROM and **matching recovery/vbmeta** from the same release and verify `SHA256SUMS`.
2. Flash the matching Lineage Recovery and vbmeta from Download Mode.
3. Boot recovery, format data, and sideload the ROM:

```sh
adb sideload lineage-24.0-YYYYMMDD-UNOFFICIAL-gta4xlveu.zip
```

Full walkthrough (including community MindTheGapps notes): [docs/installing.md](docs/installing.md).

**OTA updates:** Once installed, update through **Settings → System → Updater**. Because this is a non-A/B device, updates reboot into recovery and preserve apps/data within the same release-key channel (keep a backup anyway).

## Troubleshooting

- **Signature error (error 21) while sideloading:** Never choose to install anyway. Check that the ROM and recovery came from the same release, then follow the [signature error steps](docs/installing.md#signature-errors-while-sideloading).
- **ADB sideload stops around 47%:** Normal; rely on recovery's **Install complete** message.
- **Boot failure:** Return to recovery and pull a redacted recovery log before wiping or flashing more partitions.
- **Heimdall connection failures:** Reboot into a fresh blue Downloading screen for each session.

## Acknowledgements and license

Thanks to [LineageOS](https://lineageos.org/), [Sevenrock](https://github.com/sevenrock), [gta4xlve-dev](https://github.com/gta4xlve-dev), [danielml3](https://github.com/danielml3), and [Nokuty](https://github.com/Nokuty) ([#2](https://github.com/tylxr59/lineageos-for-gta4xlveu/issues/2)). Report issues specific to this unofficial build in [GitHub Issues](https://github.com/tylxr59/lineageos-for-gta4xlveu/issues) with redacted logs (not official LineageOS channels).

This repo's docs and tools are under the [MIT License](LICENSE); the ROM itself follows LineageOS and Android source licenses.
