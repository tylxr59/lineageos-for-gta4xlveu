# OTA channel and release signing

## Architecture and current state

Danielml3 hosts ROM assets on [GitHub Releases](https://github.com/danielml3/releases)
and publishes a [v2 static feed](https://github.com/danielml3/releases/blob/main/v2_lineage_gta4xlveu.json).
We use the same model, without a paid service or a separate update server:

- Feed: `https://raw.githubusercontent.com/tylxr59/lineageos-for-gta4xlveu/main/ota/gta4xlveu.json`
- ROM property: `lineage.updater.uri` in the device’s product properties.
- Assets: this repository’s GitHub Releases, published before feed updates.
- Format: a JSON **array** matching LOS24’s `NetworkUpdate` / `NetworkUpdateFile`.
  The old `{ "response": [...] }` API is not accepted by this client.
- Device: non-A/B, full block OTA. Updater downloads/verifies and recovery installs.

Source references: [Updater network parser](https://github.com/LineageOS/android_packages_apps_Updater/blob/lineage-24.0/app/src/main/java/org/lineageos/updater/data/source/network/NetworkUpdate.kt)
and [endpoint selection](https://github.com/LineageOS/android_packages_apps_Updater/blob/lineage-24.0/app/src/main/java/org/lineageos/updater/data/source/network/UpdatesNetworkDataSource.kt).
The client requires HTTPS and does not follow redirects for the feed, so use the
raw URL directly. An empty `[]` is a valid no-updates response.

[The first signed release](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261023-gta4xlveu-1792775790) and its v2 feed entry are published.
All 12 release assets were uploaded before the feed commit. Public checksum
contents match the local bundle; asset byte sizes and GitHub's SHA-256 digests
match. Exact release recovery/vbmeta flashing, recovery boot, full image readback
and live OTA trust passed. Private-key clean bootstrap and corrected same-key
local Updater installation retained the original credential/setup/test data.
The advertised HTTPS Updater path also passed: the prior identical-source,
same-key build detected and downloaded the public release, verified its signature,
installed through recovery and rebooted. The original pattern/setup/test file
survived without wipe, with encrypted storage and SELinux enforcing.
Persistent keys and their public pin remain unchanged; see [signing operations](signing.md).

## Persistent signing identity

Follow [LineageOS signing builds](https://wiki.lineageos.org/signing_builds).
Read the signing tools from the checked-out Android branch before running them;
Android major releases can change APK/APEX payload/container keys and options.

1. Generate the complete APK, OTA, AVB and APEX key set required by this target’s
   `META/apkcerts.txt`, `META/apexkeys.txt` and signing configuration. Use private
   storage such as ignored `keys/` with restrictive permissions. Back it up to a
   separate owner-controlled location. Do not print private material or place it
   in Git, GitHub artifacts, issue reports, release bundles or CI logs.
2. Use `sign_target_files_apks` on the unsigned target-files ZIP, with the private
   APK/APEX/AVB mappings. Retain the signed target files for future reproductions.
   Supplying only an OTA releasekey does not replace the platform/APEX identities.
3. Generate the full non-A/B ZIP using `ota_from_target_files -k ...` with the
   persistent OTA key. Extract the matching recovery and images from the signed
   target files. Check the signed recovery trusts the OTA key. Do not mix a
   test-key recovery/vbmeta tar with a newly signed public ROM.
4. Verify the package’s whole-file signature against the public certificate;
   certificate comparison alone is not signature verification. Boot/install it
   using the matching recovery and verify encrypted data and enforcing SELinux.
5. Commit only the OTA public certificate’s SHA-256 DER fingerprint as
   `ota/release-cert.sha256` (one lowercase hex line). Example:

   ```sh
   openssl x509 -in keys/releasekey.x509.pem -outform DER | sha256sum
   ```

Do this once, before public users establish a signing identity. Never rotate the
keys as part of an ordinary platform update. Transitioning the local prototype
or another maintainer’s builds requires separately tested key migration or a
clean installation. Do not promise data preservation across different identities.

## Prepare metadata locally

After signing and validation, choose a unique immutable release tag and run:

```sh
tools/ota.py prepare artifacts/release/lineage-24.0-YYYYMMDD-UNOFFICIAL-gta4xlveu.zip \
  --tag lineage-24.0-YYYYMMDD-gta4xlveu-TIMESTAMP \
  --output artifacts/release/candidate-feed.json
tools/ota.py validate artifacts/release/candidate-feed.json
```

The tool reads device, build timestamp, SDK, patch level and metadata ranges
from the ZIP, verifies the ranges against the actual stored entries, computes
SHA-256/byte size, checks the pinned certificate and rejects development-key
build tags, then prepends a new v2 entry. It writes a **candidate**, not the live
feed. The timestamp is the ROM’s `post-timestamp`, never the upload time.

`tools/ota.py` does not sign packages or verify their whole-file cryptographic
signature. Run `tools/verify-ota`; the publisher now performs that check too.
Recovery installation/boot checks remain required. The initial known test-key
ROM is refused.

## Publish an authorized release

Prepare a release directory with the ROM, matching recovery.img, padded
vbmeta.img, recovery.tar, exact source-manifest.xml and SHA256SUMS covering all
assets except the checksum file itself. Release notes must state upgrade
requirements, signing identity, tests, changes and remaining limitations.

```sh
tools/publish-update \
  --rom artifacts/release/lineage-24.0-YYYYMMDD-UNOFFICIAL-gta4xlveu.zip \
  --candidate-feed artifacts/release/candidate-feed.json \
  --notes artifacts/release/notes.md \
  --asset artifacts/release/recovery.img \
  --asset artifacts/release/vbmeta.img \
  --asset artifacts/release/recovery.tar \
  --asset artifacts/release/SHA256SUMS \
  --asset artifacts/release/source-manifest.xml
```

This is a dry-run. Add `--execute` only for an owner-authorized release with
completed signing/install checks. It checks local hashes and metadata, requires
clean main matching origin/main, creates/uploads the GitHub release, then
commits/pushes the feed. If upload fails, it does not change the feed. If feed
push fails after release creation, reconcile the branch and publish the feed;
do not delete/recreate a release or force-push blindly. The script deliberately
has no unattended GitHub Actions deployment or embedded signing credentials.

Finally verify raw feed HTTP 200, checksums and downloadable assets, then test
refresh/download/install on the prior same-key build. Public HTTPS reachability
alone is not evidence of successful recovery installation.


GitHub's raw-file CDN can cache the feed for five minutes after publication.
If a refresh still shows the preceding feed, compare the canonical endpoint
from the tablet's network and allow for cache expiry or HTTP revalidation.
A successful refresh with an older cached feed is separate from package
signature/installation failure; do not rebuild or change signing keys for it.


## Previous maintenance release1792851872

[Build 1792851872](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261024-gta4xlveu-1792851872) is published with the same persistent signing identity.
All 12 assets were uploaded before the feed, and public asset sizes/digests,
downloaded checksums and the canonical HTTPS feed were verified. Signed local
installation, recovery partition readback and Android/data/security tests passed.
The tablet already ran this timestamp at publication, so no separate older-to-newer
public Updater installation is claimed for this build. See [testing](testing.md).

A fresh download of the public ROM ZIP matched the tested bundle SHA256. The
tablet also fetched the canonical three-entry HTTPS feed successfully.


## Previous USB and hardening release

[Build 1792876959](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261024-gta4xlveu-1792876959) publishes the exact signed, locally tested USB/hardening
build with the existing signing identity. All 12 public assets, downloaded ROM
and checksums, and canonical four-entry HTTPS feed matched the tested bundle.
Source manifests pin device02b4ef7, kernel0c5ccf4fc and vendor1c0a6f2.
The tablet already ran this build before publication, so no separate
older-to-newer public Updater installation is claimed. See [testing](testing.md).


## Previous thermal and launch-hint release

[Build1792894491](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261024-gta4xlveu-1792894491) publishes the exact signed, locally tested thermal and
launch-hint update with the same persistent identity. All12 public assets,
freshly downloaded ROM/checksums and canonical five-entry HTTPS feed matched.
The tablet fetched the canonical feed too. Source manifests pin devicef38d06f,
kernel0c5ccf4fc and vendor1c0a6f2. The tablet already ran this build, so no new
older-to-newer public Updater installation is claimed. See [testing](testing.md)
and [performance findings](performance-followup-audit.md).


## Published DMA-BUF and thermal-query update

The owner subsequently authorized [release1792944959](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261025-gta4xlveu-1792944959), the exact locally
tested signed bundle above. All 12 asset sizes and GitHub SHA256 digests, a fresh
public ROM/checksum download and the canonical six-entry HTTPS feed fetched by
host and tablet matched. Public resolved/fork manifests pin kernel dc07aa16f,
Pixel d4f83b6, device f38d06f and vendor1c0a6f2. Earlier unchanged-feed statements
record the local-test stage. The tablet already ran this timestamp; no additional
older-to-newer public Updater installation is claimed. Local signed no-wipe,
data/hardware/accounting and matching recovery checks passed separately.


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


The publisher needs Python3, OpenSSL, Git and an authenticated GitHub CLI in the
same execution environment. It can run on the host when the Android build
container lacks `gh`; it does not need Android build binaries. Keep Android
building/signing in the configured build environment. Check tool availability
before publication and inspect remote release/feed state before retrying a
failed command; do not move credentials or recreate an existing release blindly.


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


## Published Assisted GPS update 1793279242

[Release 1793279242](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261029-gta4xlveu-1793279242) publishes the exact signed ROM installed and tested
locally without wiping. The owner authorized publication after data/pattern/setup,
available hardware, actual matching recovery, live toggles and boot states,
720.6 seconds without matching off-state DNS queries and 94 fresh nonmock GPS fixes
with assistance disabled passed. All 12 public asset sizes and GitHub SHA256 digests, downloaded
checksums, fresh public ROM hash and canonical 10-entry HTTPS feed on host/tablet matched.
Released manifests pin all 1,242 tested projects; only device/vendor changed. Signing
identity and original live vbmeta are unchanged; no rebuild, re-sign or manual AVB flash.

The tablet already ran this build, so no extra older-to-newer public Updater
installation is claimed. Rooted debugging is off, and temporary probes/markers
were removed. Existing AVB/vendor/version-override and certification limits remain.


## Published late-November maintenance 1795884558

Owner-authorized [release 1795884558](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261128-gta4xlveu-1795884558)
publishes the exact signed, locally tested bundle with the unchanged identity.
All 12 assets were uploaded before the feed commit. Sizes, digests, a fresh ROM
download and the canonical 13-entry feed on the host and tablet were verified.
The tablet already ran this build, so no separate older-to-newer public
Updater install is claimed. See [testing](testing.md).

## Published November kernel/display follow-up1793916221

Owner-authorized [release1793916221](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261105-gta4xlveu-1793916221) publishes the exact signed locally
tested build without rebuilding or re-signing. All12 public asset sizes/GitHub
hashes, fresh ROM/checksums and canonical12-entry HTTPS feed on host/tablet
match. Seven maintained forks and1242 exact project pins identify the build.
Local no-wipe Android/data/hardware/runtime/recovery/offline-charging tests
passed separately. Tablet already ran this timestamp; no additional public
older-to-newer Updater installation is claimed. Existing keys and original
live vbmeta are retained. Closed firmware coverage remains unverified; platform
patch stays2026-11-01. See [review and limits](november5-kernel-review.md).
