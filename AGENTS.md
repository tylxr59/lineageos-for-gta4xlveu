# AGENTS.md

## Scope and current state

Maintains an unofficial LineageOS 24.0 / Android 17 build, manifests, and signed OTA channel for **Samsung Galaxy Tab S6 Lite 2022 Wi-Fi (`SM-P613` / `gta4xlveu`)**. Read [docs/maintenance.md](docs/maintenance.md), [docs/building.md](docs/building.md), [docs/port-findings.md](docs/port-findings.md), [docs/testing.md](docs/testing.md), and [docs/ota.md](docs/ota.md) before making changes.

- **Current published release:** `1796845291` (`lineage-24.0-20261209-gta4xlveu-1796845291`, platform patch `2026-12-01`; no `2026-12-05` claim). Owner authorized build, install and publication.
- **Pinned forks (`manifests/resolved.xml` & `manifests/gta4xlveu.xml`):** device `7a781a4`, kernel `259f885f2`, vendor `ec725c3`, Pixel `d4f83b6`, frameworks/av `e0ccec6` (branch `maintenance/los24-20261209`), system/bpf `c2621ec`, CAF display `64fd995`.
- **Open items:** `UNPROCESSED` mic capture is routed but quiet (~-71 dBFS); a `mem_cgroup_update_lru_size` `WARN_ONCE` fires each boot. S Pen/rotation/audio by ear were not hand-checked on `1796845291` (input stack, kernel and device tree unchanged from `1795884558`).
- **Pending upstream work:** the shared kernel `lineage-20` kbuild/Kconfig backport (158 commits through `7fca05ff4`, Dec 5) is not integrated; it removes `option env=`, which our VINTF/FORTIFY toolchain probes in `init/Kconfig` use (see [docs/december-2026-prep.md](docs/december-2026-prep.md)). LineageOS `lineage-24.2` (Android 17 QPR2, API 37.2) bring-up has begun; treat it as a port.
- **Next sync warning:** Re-sync from the `1796845291` fork pins; do not blindly run `tools/sync-source upstream` over active prep branches. Projects that LineageOS newly forks from AOSP need a one-time `repo sync --force-sync <path>` after checking they are clean.

## Commands

```sh
python3 -m unittest discover -s tests -v
tools/ota.py validate ota/gta4xlveu.json
tools/device-smoke   # repeatable hardware smoke suite (see docs/testing.md)
```

## Hard rules and pitfalls

- **Device & security boundaries.** Target `SM-P613` only. Never silently add GApps or app-root tooling, relax SELinux enforcing, disable kernel CFI/VINTF checks, or drop compatibility checks to force a build through. Retain the vendor `tee` Gatekeeper policy fix (`device 4c68bc9`) and boot fixes.
- **Audit vs release requests.** For "check/look for updates", follow [docs/maintenance.md](docs/maintenance.md#start-here-request-scope-and-update-sources) (checking both LOS24 platform, shared Qualcomm kernel base, and Sevenrock/gta4xlve-dev forks) and report the delta only; do not install or publish. An explicit request to ship/push an update authorizes the full pipeline through validation and OTA publication.
- **Exact SHAs and workspace preservation.** Pin exact tested SHAs in manifests (never moving branch tips). Use the existing Android checkout, rootless Ubuntu 24.04 wrapper, and incremental outputs when present; do not resync hundreds of repos unnecessarily. Keep imported upstream branches intact and commit fixes on maintained work branches.
- **Signing and OTA rules.** LOS24 Updater expects a **v2 JSON array** at `ota/gta4xlveu.json`, and this non-A/B device requires full packages. Keep signing on the existing 47 persistent private keys (never regenerate keys or ship test-key builds; keys stay outside Git with owner backup; see [docs/signing.md](docs/signing.md)). `tools/ota.py` prepares/validates metadata; `tools/publish-update` publishes release assets *before* updating the feed. Never advertise nonexistent/draft assets.
- **Owner device safety & privacy.** Only modify the owner's tablet when authorized (otherwise read-only ADB), never wipe personal data for ordinary updates, and redact serials/network info/personal data from logs. Keep generated artifacts, logs, and keys in git-ignored paths.
- **Keep docs current, not append-only.** Replace the "Current published release" bullets above when shipping a new release rather than appending multi-hundred-line session logs. Record lasting findings in `docs/port-findings.md`, release summaries in `CHANGES.md`, and test evidence in `docs/testing.md`. Distinguish source checks, compilation, recovery boot, Android boot, and real hardware checks clearly.
