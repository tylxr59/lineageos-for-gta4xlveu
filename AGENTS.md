# Agent instructions

## Late-November maintenance release 1795884558 (2026-11-28)

Owner asked to ship now rather than wait for the December ASB. Build 1795884558
(tag lineage-24.0-20261128-gta4xlveu-1795884558) is PUBLISHED; public release,
feed and resolved.xml match, with all 12 assets and the host/tablet feed verified.
ROM SHA256 7301bfb7f917c745bcdb734b1acfd51a0a12a1448b51592a37f6e9c64ebd4733. It adds device `7a781a4` (issue 8
concurrent-capture policy fix `7d94767`, camcorder gain and unprocessed-mic
route), kernel `259f885f2` (Lineage base through `6513d2ab8`, which fixes the
swapped freezer `cgroup_leave_frozen` arguments), and frameworks/av `f9b4995`
on top of the Nov 25 upstream merge. Pins: manifests/candidates/release-20261128*.xml.
Use `tools/device-smoke` (docs/testing.md) for repeatable device checks; its
29-pass run plus owner S Pen/rotation and a recovery round trip passed. Not
hand-checked: audio by ear, AirPods, powered-off charging. UNPROCESSED capture is
routed but quiet (~-71 dBFS), and a memcg `mem_cgroup_update_lru_size` WARN_ONCE
fires each boot; both remain open. Private evidence: artifacts/release-20261128/.
For December, re-sync with these fork pins; do not run `tools/sync-source upstream`.

## December preparation (2026-11-25, superseded by 1795884558)

Owner first chose to integrate merged upstream now and build/release after the
December ASB series lands. Read docs/december-2026-prep.md. Replacement-host workspace now
follows upstream lineage-24.0 with local manifest
manifests/candidates/december-prep-forks-20261125.xml: frameworks/av changes
to f9b4995 on maintenance/los24-december-20261125, and device to ca4bc70
(dead swappiness write removed; newer than the first build). Do not run
`tools/sync-source upstream` (it copies release pins) over this. The first fresh-out
unsigned build, strict VINTF and BTF checks passed; not signed or installed. The
fresh out generated a new kernel module-signing key, so the kernel bytes differ from
release despite an identical config/source. Public release/feed/resolved remain
1793916221. Private prep evidence: artifacts/december-prep-20261125/.

## November5 follow-up published and verified

Installed candidate1793916221, kernelbe84fa84d/HWC64fd995, final candidate
manifests pinned. Public/feed/resolved now1793916221; owner explicitly authorized publication. ROM SHA256:
`d4f9cd63ab5776344594e0e9dba6f731ac0be8efe2af4bfb8c57af330592b78c`.
Full host build/VINTF/BTF/hardening/existing47-key signatures/paired images pass.
Signed no-wipe Android/data/setup/hardware/native tests, rooted SCO/BPF/DMA/
accounting/14hooks/OOM ABI+AMS attachment, matching recovery/full partition
hashes/live policy/QTI health/display reservation and owner offline charging pass.
Original vbmeta unchanged. Final Android data/setup/marker check passed; owned
marker/helpers removed, screenawake0, UID2000/rootOFF/FBEunlocked/enforcing/crash0.
Private evidence artifacts/november5-final-candidate-20261105/progress.json is
COMPLETE_PUBLISHED. Release evidence artifacts/november5-release-20261105/
public-verification.json:12assets/size/GitHubSHA, freshpublicROM/checksums and
canonical12-entry HTTPS feed on host/tablet match. No new older-to-newer public
Updater install claimed. Issue4 closed at owner request with firmware limits.
Preserve exact signed bundle and keys;
no rebuild/re-sign/newkeys occurred for publication. Eight closed firmware entries
remain unverified, so no fullNov5 patch-level claim; platform date staysNov1.
[Review and limits](docs/november5-kernel-review.md). TI work remains paused.

## November public release complete (2026-11-05)

Published1793911332, device dd2a0d3/kernel939ccbcb/AVa7dd9c12; vendor/Pixel/BPF
unchanged. All1,242 pins in manifests/candidates/november-charger-20261105.xml
and november-charger-forks-20261105.xml. Source branches pushed. The merged
November platform supplies2026-11-01; no fullNovember5 kernel/vendor claim.
[Candidate evidence and limits](docs/november-2026-candidate.md).

Private evidence artifacts/november-charger-fix-20261105/progress.json is
COMPLETE_PUBLISHED; preceding hardware/runtime evidence in
artifacts/november-candidate-20261105. Full build/strictVINTF/BTF/OOM/hardening/
DTBO and existing47-key signatures/components/OTA passed. Signed no-wipe install,
unlocked encrypted data/setup/marker, actual matching recovery/full partition
hashes/live policy and original vbmeta continuity passed. Owner hardware matrix
and live display/BPF/accounting/DMA checks passed on preceding same kernel/DTBO.
The charger follow-up changes only read-only charger_vendor battery-file access;
owner confirmed powered-off charging fixed. Final Android/data/setup/crash0 and
owned-marker/helper cleanup passed; normal UID2000/rootdebugOFF/FBE/enforcing,
screenawake0. Build/install units inactive/exit0. No wipe/newkeys/manualvbmeta.
ROM SHA256fce3f4dcb022cecd98204fa8f21e12b80f9823e4bffd868f29b4a40eb9ae3651.
Keep exact signed bundle; do not rebuild/re-sign it for publication.

Owner explicitly authorized publication. Public release/resolved/feed now1793911332,
immutable taglineage-24.0-20261105-gta4xlveu-1793911332. Release evidence
artifacts/november-release-20261105/public-verification.json:12assets/hash/size,
fresh ROM/checksums and canonical11-entry HTTPS feed on host/tablet pass.
No new older-to-newer publicUpdaterinstall claimed; tablet already runs release.
Separate November5 kernel/vendor investigation underway; preserve exact release.
Existing keys/Documents backup unchanged; rawlogs private; TI remains paused.

## Assisted GPS public release complete (2026-10-29)

Installed AND public release is **1793279242**, immutable tag
lineage-24.0-20261029-gta4xlveu-1793279242. Owner explicitly authorized publication
after local validation. Exact tested ROM SHA256:
`2228d2fd11dff98a99394ddecb0a1418e9b6847ec8bf06305dc37863b4de6135`.
All 12 public asset sizes/GitHub SHA256 values, downloaded checksums, fresh public
ROM hash and canonical 10-entry HTTPS feed on host/tablet matched. No rebuild,
re-sign or new keys. Device1099a44/vendor ec725c3 onfix/los24-assisted-gps are the
only two changed projects among1,242; the other four maintained forks are unchanged.
Current source manifests pin the tested revisions; candidate snapshots retained.

Signed no-wipe/data/setup/pattern, owner available hardware, actual recovery/full
partition hashes and original vbmeta passed. Live off/on and enabled reboot,
saved off state, 720.6sec/47sample zero-query off capture and94fresh nonmock GPS
fixes with assistance off passed. The unchanged native/kernel/policy bytes retain
prior OOM/BPF/hardening fixes. FinalUID2000/rootdebugOFF/FBE/unlocked/enforcing/
crash0/AGPS0 and probe/marker/helper cleanup passed. Ordinary shell cannot read the
vendor service-status property; blank is not stopped-state proof. See
 docs/assisted-gps.md and docs/testing.md. Existing 47 keys/backups unchanged;
TI work remains paused. Tablet already ran this timestamp, so no additional
older-to-newer public HTTPS OTA install is claimed. Preserve this tag and assets.

Before BPF compatibility or legacy-library changes, read
[docs/bpf-vendor-compatibility.md](docs/bpf-vendor-compatibility.md). The baseline
audit found the OOM format mismatch repaired by the current release below.
Removing the version override alone does not remove API37 platform-header
minimum assumptions. API37.1 introduces a separate Connectivity5.15 admission
gate; review actual capabilities before changing it. Legacy crypto has a real
ASN1_ITEM layout difference, not just a missing function. Preserve credential
continuity and the existing library identities until an ABI-safe replacement
is validated. Detailed findings and staged evidence remain in the audit.

The previous OOM release1793039898 supplied the detailed mark_victim layout and
actual AMS attachment with kernel f0f9fc679. Those changes and its bounded live
network/accounting/DMA-BUF validation remain documented and are retained unchanged
in the current Assisted GPS release. No deliberate OOM/pressure/content-delivery
test or fresh manual recovery/vbmeta-pair installation is claimed. Earlier notes
about unpublished candidates refer to historical phases.

## Goal and repository boundaries

Maintain an ordinary unofficial LineageOS installation for **SM-P613 / gta4xlveu**.
A request such as “get us up to date with mainline LineageOS and push an update”
means carry the process through upstream review, source fixes, reproducible
build, release signing, validation, and publication of a working OTA. Follow
[docs/maintenance.md](docs/maintenance.md); report material blockers candidly.
For **“check/look for updates”**, start with the exact repository/branch map and
fetch/compare procedure in [docs/maintenance.md](docs/maintenance.md#start-here-request-scope-and-update-sources).
Report the delta against released manifest pins; do not install or publish from
an audit-only request. Check both the LOS24 platform and shared Qualcomm kernel
base (historically `lineage-20`), plus the Sevenrock/gta4xlve-dev device forks.
The dated [source audit](docs/source-upstream-audit.md) records the last reviewed
kernel base; refresh live heads rather than assuming it is still current.

Do not silently change the supported device, add app-root tooling or GApps,
relax SELinux, or drop compatibility checks to get a build through.

README is for users. Keep agent/build details here and under docs/. Document
current facts without copying chat logs, stale handoffs, private host topology,
or app inventories. Record findings in docs/port-findings.md and test evidence
in docs/testing.md. Update manifests when sources change. Imported upstream
branches should remain intact; use maintained work branches in the source forks.

## Source and build state

Read docs/building.md, docs/port-findings.md, docs/testing.md, and docs/ota.md first.
`manifests/known-good.xml` retains the earlier tested development prototype;
`manifests/resolved.xml` pins released 1795884558: device `7a781a4`, kernel
`259f885f2`, vendor `ec725c3`, Pixel `d4f83b6`, frameworks/av `f9b4995`,
system/bpf `c2621ec`, active CAF display `64fd995`. Public release/feed and tested installation match.
`manifests/gta4xlveu.xml` pins the same seven maintained forks; dated candidate
snapshots retain staging history. Use exact tested SHAs, not moving branch tips
or the preceding kernel's test-only400e commit.

Earlier clean bootstrap and same-key Android Updater local installs retained the
original unlock pattern, setup and saved data. Keep hardware/local-install
proof separate from advertised public HTTPS OTA download/install evidence.
`manifests/gta4xlveu.xml` pins seven maintained forks, including the Pixel HAL,
frameworks/av and system/bpf fixes.
Platform source updates and Android major-version migrations are separate risk
levels: review compatibility and installation/signing implications explicitly.

Use the existing Android checkout and incremental outputs when available.
Determine the actual workspace and read applicable parent AGENTS.md. On the
original host, this public checkout is inside the existing build workspace;
its private sibling checkout/history, Android sources, rootless Ubuntu, logs,
and artifacts were deliberately retained. Do not resync hundreds of projects
or relocate the checkout just because this public repository is small.
Inspect OS, CPU/RAM/swap, free space and package tools before setup/sync.
The existing rootless Ubuntu 24.04 wrapper is documented in docs/building.md.
Keep generated sources, logs, archives, and keys in ignored local directories.
Do not create paid cloud resources or upload proprietary/private local data.

## OTA and signing

LOS24 Updater consumes a **v2 JSON array**, not the old `response` object.
The ROM sets `lineage.updater.uri` to this repo’s HTTPS raw ota/gta4xlveu.json.
Full packages are required for this non-A/B device; recovery performs installation.
Keep this release channel on stable private signing keys. Public test-key builds
are not release candidates. The live feed advertises approved, signed releases. Never advertise nonexistent/draft assets.

Use tools/ota.py to prepare/validate metadata; it never publishes. Pin the
release certificate in ota/release-cert.sha256 before the first public build.
Use tools/publish-update only when publication is authorized; it publishes the
release assets before pushing the feed. Do not regenerate signing keys between
builds. Keys must stay outside Git and have a separate owner-held backup.
Persistent keys are already initialized and pinned. Read docs/signing.md before
using them; restore the existing owner backup on a new builder, never generate a
replacement release identity. The current inventory has 47 private identities.

The owner explicitly authorized the first full public release on 2026-10-23
after successful signed bootstrap/local-update tests. An explicit request to
ship/push a ROM update authorizes release publication after validation. Source
repo creation alone does not authorize an otherwise unrequested ROM release.
Tablet modification permission applies only to the owner’s tablet and existing
session authorization. Otherwise use read-only ADB unless authorized. Never
wipe personal data as an ordinary update step. Do not collect device identifiers
or personal data; redact local logs before showing excerpts.

## Verification and completion

Read [docs/vintf-audit.md](docs/vintf-audit.md) before kernel compatibility work.
The previous release `1792787032` had an OTA kernel-check bypass hiding missing
toolchain-reporting symbols and disabled kernel CFI. The current release fixes
both and restores strict kernel checks. Separately pushed candidate branches
`fix/los24-vintf-cfi` provide genuine detection, enforcing CFI and restored checks;
build1792849929 passed signed no-wipe installation, Android/recovery boot,
original pattern/data persistence and owner hardware smoke checks. See the audit
for exact revisions/evidence. Combined candidate `1792851872` uses device
`12c0e2d`, kernel `88b63b7ae` (shared Lineage base `285869032`), and vendor
`4388d72`, with current platform changes. Its separate resolved manifest is
`manifests/candidates/maintenance-20261024.xml`. Signed no-wipe Android boot,
owner hardware smoke checks, recovery partition verification and a final
recovery-menu Android return with pattern/data persistence all passed. The owner
then authorized publication; build `1792851872` is now the current public release
with matching source pins and OTA feed. Host-only edited
diagnostic configs are not a fix. Keep this separate from AVB and paused audio.

Run `python3 -m unittest discover -s tests -v`, `tools/ota.py validate ota/gta4xlveu.json`, and shell syntax checks after tooling changes.
Test security-sensitive metadata failure cases. Build source changes in the
real Android environment. Record build, manifest, hashes, signing identity,
recovery status, full image readback, boot completion/encryption/SELinux, and
actual hardware evidence as applicable. Distinguish source checks, successful
compilation, recovery boot, Android boot, and hardware functionality.

The first full public ROM release and v2 feed entry are published (tag
`lineage-24.0-20261023-gta4xlveu-1792775790`). Private-key bootstrap and a subsequent
same-key Android Updater local install passed. The Gatekeeper credential-unlock
defect was fixed by including the existing narrow tee rules in vendor policy
(device `4c68bc9`); retain that fix and the four boot fixes. The first release’s tested
build timestamp was `1792775790`, release-keys, FBE, SELinux enforcing, normal
ADB UID2000, Rooted debugging disabled, empty crash buffer, original pattern/
setup/test file retained. Owner hardware smoke passed for Wi-Fi, both cameras,
speakers and S Pen. See docs/testing.md for hashes and remaining tests.
Public HTTPS Updater detection, download, signature verification, recovery
installation and boot passed from timestamp1792775285 to1792775790 with no wipe.
The original pattern/setup/test file persisted; FBE, enforcing SELinux, normal
ADB, disabled Rooted debugging and empty crash buffer were verified. The exact
released recovery/vbmeta pair was boot-tested and fully hash/trust-checked.


## Wi-Fi tablet / UI follow-up

Device `eb9bc69` switches SM-P613 to the Wi-Fi-only tablet product, sets tablet
characteristics, removes the incorrect IMS declaration and bundled Phone,
Contacts, Messaging and SIM Toolkit apps, and overlays SystemUI lock-icon padding
to 24dp. Keep Android's shared providers/picker and Qualcomm vendor components;
the removed launcher apps do not require stripping shared APIs or LTE-SKU blobs.
Native density remains 240dpi. The Clock widget still needs sufficient row height.

Signed build1792785825 passed a no-wipe recovery sideload, Android boot, original
pattern/setup/test-file persistence, FBE, enforcing SELinux, normal UID2000,
Rooted debugging off and an empty crash buffer. Owner confirmed normal lock-icon
appearance and Wi-Fi/both cameras/speakers/S Pen operation. The newer same-source
build1792787032 was published as the [Wi-Fi tablet update](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261023-gta4xlveu-1792787032). Actual advertised
HTTPS Updater detection/download/signature verification/recovery installation
and Android boot passed from1792785825 to1792787032 without a wipe. Encrypted
data unlocked, setup flags and the saved-file checksum persisted, SELinux stayed
enforcing, normal ADB/Rooted debugging off and an empty crash buffer passed.
The automatically updated release recovery booted; full boot/DTBO/recovery
partition hashes and its single live OTA trust certificate match the assets.
Ordinary OTA retained the preceding vbmeta; the new bundled vbmeta was verified
on the host. All 12 public assets and the two-entry feed were checked. The
existing 47 private signing identities and owner backup remain unchanged.

A shared-host product reconfiguration exhausted memory at higher concurrency.
The helper now defaults to four jobs. Read the demonstrated memory-budget notes
in docs/building.md; plain Go environment exports may be stripped by the build
launchers. Preserve completed outputs and verify effective executor settings.


## Previous maintenance release 1792851872

Published build `1792851872` combines genuine enforcing CFI, restored OTA kernel
checks and upstream LineageOS changes. See docs/source-upstream-audit.md for the
project delta and shared kernel base `285869032633b3de3c6bdefd8f3b553f988c11da`.
The prior two release sections above retain historical validation evidence.
Current build passed signed no-wipe installation, Android/recovery boot, exact
partition hashes, original pattern/setup/test-file persistence and owner hardware
smoke checks. All public asset sizes/digests and the HTTPS feed were verified.
The test tablet already ran this timestamp before publication: no new older-to-newer
public Updater install is claimed for this release. Earlier public Updater tests
remain valid history; distinguish them from this release's distribution checks.

A fresh download of the public ROM ZIP matched the tested bundle SHA256. The
tablet also fetched the canonical three-entry HTTPS feed successfully.


Before further hardening, read [the build/security exceptions audit](docs/build-exceptions-audit.md).
The audited1792851872 baseline disables KPTI and reports Meltdown Vulnerable,
but physical susceptibility/exploitability is unproved. That baseline also had
three BUILD_BROKEN flags and vendor ELF-check exclusions, resolved below. Do not blindly flip AVB flags,
relock the bootloader, enable root or treat boot sleep_disabled=1 as a proven
standby failure; runtime post-boot handling and access limitations are documented.


## Hardening test history (superseded by release 1792876959)

Read the follow-up in docs/build-exceptions-audit.md before changing these sources.
Historical candidate1792860066 is signed and hardware-tested: deviceb07f055, kernel0c5ccf4fc,
vendor1c0a6f2 on fix/los24-hardening. See
manifests/candidates/hardening-20261024.xml. Its fixes are included in the later
public release 1792876959; retain this earlier validation record.

KPTI requires kernel entry fix18eeda8c4: apply_ssbd clobbered NZCV later used to
select native/compat return. Both mitigations remain enabled. The candidate adds
upstream Kryo silver CPU identification; Android reports Not affected, while
matching recovery explicitly detects KPTI forced on for KASLR. Enforcing CFI,
strict VINTF, all three removed BUILD_BROKEN switches, restored vendor ELF checks,
actual dependency installation and full policy/neverallow/image checks passed.
Six unused permissive vendor test domains are removed; normal userdebug's su,
backuptool and qti-testscripts remain. Live recovery labels passed51 wakeup and3
battery checks. Full Android kernel-audit visibility was unavailable to normal
ADB; do not claim all legacy denials disappeared.

Signed no-wipe installation, owner original pattern/setup/hardware smoke checks,
matching recovery/full boot-DTBO-recovery hashes and final Android return passed.
Encryption/enforcing SELinux/normal ADB/Rooted debugging off passed, with no app-root
added. Temporary probe/test file removed; signing identity/backup unchanged.
Verification-enabled vbmeta was tested and rejected by Samsung bootloader trust;
original metadata restored. Do not repeat a flags-only AVB experiment or relock.
No newer maintained vendor blobs were found; do not fake the vendor patch date.

Boot-only diagnostic tests must account for automatic recovery updating. The
installed /vendor/etc/recovery.img can replace a manually preserved recovery
after Android boots. Verify the live partition before another recovery reboot;
prefer complete matched updates, or deliberately manage/restore Updater's recovery
update setting (persist.vendor.recovery_update). The combined candidate's vendor
recovery payload/updater target matches its signed recovery and live partition.
A pending sideload-auto-reboot request can show No command while ADB is already
in sideload mode; inspect USB/ADB state before another bootloader restore.

## Previous USB and hardening release 1792876959

Read docs/usb-mtp-audit.md before USB init changes. Release 1792876959 uses
manifest manifests/candidates/usb-mtp-20261024.xml: device02b4ef7, kernel0c5ccf4fc,
vendor1c0a6f2. Only the device project differs from the tested hardening candidate.
Normal on boot now selects HAL configfs2; charger legacy mode remains1. Shared
QTI USB stays upstream0d32cd0; maintain the existing three forks.

Signed no-wipe installation, Android/data/security checks, five mode selections,
exactly one ADB interface, automatic ADB reattachment and KDE KIO checksum copies
passed without rooted debugging. Owner physical-reconnect/Dolphin/pattern checks
also passed. Matching recovery/full partition hashes passed; original vbmeta is
unchanged. Final recovery-menu Android return, unlocked encrypted data, saved
checksums and another KDE MTP readback passed. Both owned probes were removed;
normal ADB/Rooted debugging off remain. The owner authorized publication, and
release 1792876959 is published with matching manifests and feed. All 12 public
assets and canonical HTTPS feed were verified. The tablet already ran this
timestamp; no separate older-to-newer public Updater installation is claimed.
See docs/testing.md for hashes and remaining limitations.


## Follow-up correctness/performance audit

Read docs/performance-followup-audit.md before new performance tuning. Read-only
review of release1792876959 confirmed missing framework thermal HAL feedback
while the vendor thermal engine runs, failed launch LLCC bandwidth hint writes,
and the inherited BPF kernel-version override (5.10.239 over actual4.14.357).
Prioritize truthful thermal integration and diagnosing the failed hint. Audit
BPF capabilities/backports separately; do not remove the override blindly.
DMA-BUF iterator errors have a sysfs fallback requiring validation. Old ART and
Samsung properties are cleanup leads, not proof of global AOT failure. Active
SurfaceFlinger offsets need controlled traces before changing them. Normal ADB
cannot inspect all HAL/sysfs state; shell inspection AVCs are not product bugs.
No tuning/build/install/release change was made by this follow-up audit.

Performance follow-up work is now authorized, but the owner explicitly said
**do not flash anything yet**. Do not install, flash, wipe or reboot a candidate
without renewed instruction. Device branch fix/los24-performance-followup at72a336a
contains reporting-only thermal staging, the diagnosed 8137->8136 launch-hint fix
and obsolete-property cleanup. Build pending; no hardware success claimed.
Read the latest follow-up section in docs/performance-followup-audit.md. Release
pins/feed1792876959 remain unchanged. Temporary rooted inspection was cleaned up
and normal ADB/Rooted debugging off verified. BPF override/active graphics tuning
remain, DMA-BUF fallback is confirmed absent, and newer-kernel work is only a
researched lead. Retain these limits in future claims and source reviews.


The owner later explicitly authorized flashing/testing this performance candidate
on the same evening. A signed no-wipe local update is now authorized; publishing
an OTA is not. The earlier no-flash constraint above is historical. Final device
source d61cc85 includes source-proven startup Power HAL client/config access and
scheduled IStats Binder dependencies. Full corrected build passed; signing and
runtime validation pending. See manifests/candidates/performance-followup-20261024.xml.
Public release/feed stays1792876959 until a separate shipping request.


Performance runtime update: signed candidate1792893543 (d61cc85) installed but
stalled before boot completion because framework waits for declared IThermal
before the sys.boot_completed service trigger. Do not install/publish that image.
Source f38d06f starts reporting at `on boot`; rebuilding in a separate local
artifact directory. See manifests/candidates/performance-startup-fix-20261024.xml.
Thermal startup permission queries passed using Android libsepol, but inherited
Qualcomm policy already permits thermal sysfs writes; the reporting-only boundary
is configuration/code behavior, not a full-policy write prohibition. Public feed
remains1792876959. Owner authorized no-wipe local correction/testing.


Latest tested installation is now **1792894491**, device **f38d06f**, kernel/vendor
unchanged from public1792876959. Manifest:
`manifests/candidates/performance-startup-fix-20261024.xml`. Full corrected build,
existing-key signing, signed no-wipe installation, owner pattern/setup/hardware
(including rotate and Dolphin MTP), standard thermal HAL/four readings, matching
recovery/full partition hashes and final recovery-menu Android return passed.
FBE/enforcing SELinux/normal ADB/Rooted debugging off, retained marker checksum
and empty crash buffer passed. Owned marker/Perfetto configuration/traces cleaned.
Public resolved/fork pins and feed deliberately remain release1792876959; this
local test authorization does not authorize publication. Earlier1792893543 is
rejected for the startup cycle. No general launch-speed or battery gain claimed;
headroom/skin calibration, BPF capabilities, DMA-BUF and graphics work remain.


The owner has now explicitly requested publication of tested1792894491. Release
preparation pins resolved/fork manifests to devicef38d06f (kernel/vendor unchanged).
The exact signed local-test bundle is being packaged; live feed remains1792876959
until all release assets upload successfully. Do not rebuild or publish rejected
1792893543. Check actual release/feed state and local publish progress before
retrying any publication command.


## Published thermal and launch-hint release1792894491

The owner authorized publication. [Release1792894491](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261024-gta4xlveu-1792894491) now includes the
exact signed/hardware-tested local candidate; resolved/fork manifests and live
feed match devicef38d06f, kernel0c5ccf4fc, vendor1c0a6f2. All12 public asset sizes/
SHA256 digests, downloaded checksums/ROM and canonical five-entry HTTPS feed from
both host and tablet matched. The tablet already ran this timestamp; no new
older-to-newer public Updater installation is claimed. Earlier local no-wipe,
owner hardware/pattern/data and matching recovery/full partition hashes passed.
No new keys, logger or app-root. Rooted debugging remains off. See testing and
performance audit for limits, including no demonstrated speed/battery gain.
The earlier no-publication sections above record historical authorization states.


Before log cleanup or further thermal/audio changes, read docs/runtime-log-audit.md.
Read-only release1792894491 capture found no current crash/ANR/watchdog/AVC, but
identified TYPE_SKIN empty-threshold queries incorrectly throwing EX_ILLEGAL_STATE
in Pixel thermal helper. CPU/GPU/battery still work. Do not fake SKIN data to hide
it. TI IV-width/VBAT module0x1000fc00 rejection persists from the paused audio
investigation; DMA-BUF iterator and fallback remain absent. Historical22:13–22:24
watchdog DropBox entries belong to rejected1792893543, not the current boot.
No device/source/OTA changes made by this audit; raw logs stay private.


Current runtime follow-up: read docs/runtime-fixes.md and CHANGES.md. Installed
signed candidate1792933707 is NOT public; release/feed still1792894491. New fourth
fork tylxr59/android_hardware_google_pixel, fix/los24-thermal-empty-queries,
d4f83b6 based on released8bd3c71. All11 native tests, clean full ROM/strict VINTF,
persistent-key signatures, no-wipe sideload, owner pattern/setup/hardware tests,
live thermal queries, matching recovery/full partition hashes and recovery-menu
Android return passed. Only the Pixel project changes from the released resolved
manifest; kernel/DTBO identical, original vbmeta unchanged. No thermal query
exceptions or crashes observed, no fabricated skin/cooling. Rooted debugging off,
UID2000, temporary native tests and data marker removed. See candidate manifests
runtime-fixes-20261025.xml and runtime-fixes-forks-20261025.xml. Workspace local
manifest selects this candidate; preserve before any sync-source overwrite.

The isolated kernel branch wip/los24-dmabuf-iterator at423e21526 adds optional
DMA-BUF iteration plus BTF host-tool repairs bbac598e2 and conditional ID fix
2756333ec. Two Image builds passed, including source-integrated host tooling;
duplicate-name regression/missing-BTF negative tests passed. BTF kinds1–15 and
DMA-BUF ID verified. Default-off, NOT in installed thermal ROM or release pins.
No kernel boot, CO-RE loader, accounting/stress/suspend/performance proof yet.
TI audio source review found unowned-mux cleanup risk in the saved prototype;
no live audio changes. Keep factory calibration/gain/protection untouched.
User overnight report100→97 included30minYouTube; exact duration not supplied,
no measured suspend/energy proof or ROM battery-gain claim.

Maintain CHANGES.md with links to implementation commits in the relevant forks
and project tooling. Keep uninstalled work under Unreleased; promote entries only
after the release runbook checks. Do not list experiments as shipped fixes.

DMA-BUF follow-up active: read docs/dmabuf-accounting.md. Kernel candidate branch
fix/los24-dmabuf-candidate at1d5531f9a adds legacy reader resume/close repair52847c63d,
device BTF/iterator enable0618060fb, host ASan/UBSan lifecycle harness40dd1806a,
and Android-sandbox LLVM host-tool selection1d5531f9a. Host actual-source tests
and all9 Android-object field relocations passed; device loader/accounting/race
proof pending. Candidate manifests dmabuf-20261025.xml and dmabuf-forks-20261025.xml
change only the kernel from locally tested thermal1792933707. Public release
manifests/feed remain1792894491. Do not reinstall the earlier iterator prototype:
it can truncate output at legacy read boundaries. Main workspace kernel checkout
now selects this candidate; preserve before syncing. No audio source changes.

DMA-BUF candidate1792935924 atkernel1d5531f9a is REJECTED: full ROM/host checks
passed, no-wipe sideload succeeded, owner reported bootloop before Android.
Do not reinstall/publish unchanged. Known thermal1792933707 recovery restored
only; collect pstore before any system boot, then restore full known signed ROM.
Do not boot mismatched restored recovery/new vendor recovery payload without
restoring the full ROM. Public feed remains unchanged. See dmabuf-accounting.md.

Follow-up BTF diagnosis: failed-boot pstore says hdr_len not found, then kernel
BTF malformed in critical NetBpfLoad. Parser used obsolete weak binary symbols
(undefined/zero), while linker/sysfs use __start_BTF/__stop_BTF. Fix4823beeb2
aligns consumers. Review also found16-bit type/name limits insufficient for full
vmlinux; fix8861e8c76 matches pinned Android UAPI20/24-bit limits and propagates
btf_add_type allocation failure. Supported kinds unchanged. Symbol-only build
stopped before install. Corrected full ROM rebuilding from8861e8c76; not tested.
Full working1792933707 rollback boot/data/security was verified, rootdebugOFF.
Keep rejected1792935924 evidence, do not overwrite/reinstall. Preserve local
candidate pins; public release/feed remain1792894491. No audio work resumed.

Parser-only8861e8c76 bundle passed full build/BTF boundary+limits/sign checks but
was superseded BEFORE install. Review traced duplicated seq_file BTF through
perf_event.rb to perf/trace both using tag ring_buffer. Backport4c536a5bc of Linux
56de4e8f9146 renames only perf tag in4files/64occurrences; no fields/statements/
function names change. New guard requires unique seq_file and equal iterator
metadata/typed-helper IDs; rejects pre-rename blob. Latest kernel candidate
branchfix/los24-dmabuf-candidate now4c536a5bc; full ROM pipeline active separately.
No device test yet for these repairs. Preserve rejected1d/1792935924, never flash
it. Last verified installed remains thermal1792933707 with data/security intact.

Use tools/verify-kernel-btf.py for every BTF-enabled kernel build before install.
It checks actual object/ELF symbols, generated BTF against consumer limits, unique
seq_file and actual iterator/helper BTF ID equality. Positive actual-kernel and
negative obsolete-ELF checks passed; negative check still rejects under python-O.
See dmabuf-accounting.md for invocation. Real boot/accounting tests still required.


DMA-BUF newest checkpoint (2026-10-25): earlier candidate notes above are history.
Signed1792944959 / kerneldc07aa16fd2eb4be6dea6a9a14d3385bcb663d3a is now installed
and has working pinned iterator/accounting. Branch fix/los24-dmabuf-candidate
(and fix/los24-dmabuf-jit) is pushed. Sources are candidate manifests
dmabuf-jit-20261025.xml and dmabuf-jit-forks-20261025.xml, including Pixel thermal
fixd4f83b6, devicef38d06f/vendor1c0a6f2 unchanged. Do not sync back to released
three-fork pins without preserving this candidate. Public release/feed remain
1792894491; no new publication requested. Read docs/dmabuf-accounting.md.

The final ARM64 repair adapts upstream exception-table handling282b0b486 and
user-address guardecf66a6f9, with actual-source host testsdc07aa16f. Full signed
ROM/VINTF/BTF checks passed, no-wipe boot/data/security passed, live1024-buffer
probe at1/17/4096/65536-byte chunks returned all owned inodes exactly once, ten
concurrent scans/2667allocation-free ops and200early-close owned-resume tests
passed with no owned buffers retained. Six accounting snapshots, live BTF/ELF
equality, user-space perf functionality and no new observed faults/crashes passed.
Owner confirmed pattern/setup, video, Wi-Fi, both cameras, speakers, S Pen,
auto-rotate and File Transfer. No induced ARM64 data-abort test, long endurance,
energy/memory reduction or blanket modern-BPF compatibility claim.

Temporary probe removed; Rooted debugging disabled through official service and
UID2000/settingfalse verified. Matching recovery/kernel/config and full boot/DTBO/
recovery partition hashes passed; old vbmeta unchanged. Final recovery-menu Android return and
owner unlock, data-marker persistence/security checks passed. Owned marker and
temporary helpers removed; Rooted debugging off/UID2000 verified. Local evidence stays private
under artifacts/dmabuf-jit-candidate-20261025/. Do not publish raw logs/helpers.
TI audio remains paused; no factory calibration/gain/protection changes.


Owner explicitly authorized publication of tested1792944959. Exact tested bundle
is prepared under artifacts/dmabuf-release-20261025. Pins prepared; live feed
stays1792894491 until successful upload. Kernel upstream hint corrected to
fix/los24-dmabuf-candidate without changing any revision. Inspect actual remote
release/feed before retrying publication.


## Published DMA-BUF and thermal-query release1792944959

Owner authorized publication. [Release1792944959](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261025-gta4xlveu-1792944959) publishes the exact
signed, locally installed/tested bundle, ROM SHA256
b4805ab09c75b65b4157a34bec6e1919e5a1d8593a8008cf657f0ac1c2f6b6ee.
All12 public asset sizes/SHA256 digests, downloaded ROM/checksums and canonical
six-entry HTTPS feed on host/tablet passed. Only kernel and Pixel HAL differ
from1792894491 among all1242project pins. Kernel upstream hint now correctly
names fix/los24-dmabuf-candidate; revision unchanged. Four maintained forks are
needed, including Pixel fix/los24-thermal-empty-queries. Update-source map and
building guide record them. Do not sync using the old three-fork manifest.

Tablet already ran1792944959, so no additional older-to-newer public Updater
install is claimed. Signed local no-wipe update, pinned iterator/live bounded
probe, owner hardware/pattern/data checks and matching recovery round trip passed
as documented above. Final boot/UID2000/rootdebugfalse checks passed. Existing
keys/rollback assets unchanged; no app-root/logger/audio experiments included.
Earlier no-publication/pending statements are historical. See CHANGES/testing.


## Active Bluetooth media fix (2026-10-25)

Owner's first real AirPods Pro2 audio test exposed connected A2DP/AAC but no
media route: policy rejects adding A2DP, output stays on speakers. Read
docs/bluetooth-audio.md. Device branch fix/los24-bluetooth-audio at038bb20 adds
AOSP android.hardware.bluetooth.audio-impl + automatic VINTF fragment. Existing
audio service loads it; legacy session utilities already bridge AIDL. No root
enabled or device settings changed during diagnosis. Full signed pipeline
los24-bluetooth-candidate.service active; logs/bluetooth-airpods-build.log and
artifacts/bluetooth-airpods-20261025/progress.json are actual state. No automatic
installation in pipeline. Follow signing/host/no-wipe/audio tests before claiming
fix. Current installed/public release1792944959 and livefeed unchanged; no new
publication request. Local manifest selects candidate device038bb20, preserves
kerneldc07aa16f/Pixeld4f83b6/vendor1c0a6f2. TI audio remains paused.


Bluetooth candidate1792961358 is now installed and locally complete, superseding
the earlier build-pending checkpoint. Device038bb20 only changed project among
1242pins vs1792944959; kernel/DTBO/boot identical, Pixel/vendor unchanged. Full
build/strictVINTF/BTF/existing-key signing/no-wipe install passed. Real AIDL
provider registered; A2DP route available. Owner confirmed AirPodsPro2 AAC audio,
speaker fallback, independent volume and reconnect playback. Standard software
A2DP start/suspend passed; no original route errors/new observed audio AVCs or
crashes. No SCO mic/other headset/codec/endurance proof. No root ever enabled.
Matching recovery/full boot/DTBO/recovery hashes and final Android unlock/data/
setup/security/cleanup passed; old vbmeta unchanged. Owned Bluetooth marker
removed. Evidence artifacts/bluetooth-airpods-20261025/progress.json. Local
manifest selects device038bb20; preserve candidate before sync. Public released
manifests/feed stay1792944959 until separate release request. Read Bluetooth doc.


Owner authorized publishing tested Bluetooth candidate1792961358. Exact tested
bundle prepared under artifacts/bluetooth-release-20261025; source pins prepared,
live feed remains1792944959 until successful asset upload. Preserve releases
and inspect actual remote state before retrying publisher.


## Published Bluetooth media release1792961358

Owner authorized publication. [Release1792961358](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261025-gta4xlveu-1792961358) contains the exact
signed installed/tested ROM, SHA256
422a5e58b584c5855b6d66683763b8387efae0ae32ecb201a90fc0d025e9bef6.
All12 public asset sizes/GitHubSHA256, freshly downloaded ROM/checksums and
canonical seven-entry HTTPS feed on host/tablet passed. All1242source pins
compared with prior1792944959: only device038bb20 differs. Four maintained
forks retained; device branch now fix/los24-bluetooth-audio. Full no-wipe local
install, owner AirPods AAC/speaker fallback/volume/reconnect, recovery/full
partition hashes and final Android/data/security checks passed as documented.
Final provider/boot/UID2000/rootdebugOFF checks passed. Existing keys/backups and
rollback releases unchanged. No new public older-to-newer Updater install was
repeated because tablet already ran this exact timestamp. No fresh vbmeta flash,
SCO mic/other-headset/codec/endurance proof. Earlier pending/no-publication notes
are historical. See Bluetooth findings, testing and CHANGES for implementation.


## Practical security/compatibility audit (2026-10-25)

Owner is not pursuing official status; prioritize actual device behavior/security.
Read docs/security-compatibility-audit.md before further hardening. Baseline
1792961358 unchanged: no ROM source/build/install/reboot/release or sysctl changes.
Temporary rooted inspection restored OFF via official service, helpers removed.
Evidence artifacts/security-compat-audit-20261025/summary.json and private raw
snapshots/reproducers. Live actual policy queried with Android source-matched
libsepol (Ubuntu validator rejects Android serialization). Ordinary/isolated app
BPF/perf/privileged-cap grants denied in sampled decisions;21 app UID processes
had CapEff0. No blanket unprivileged-BPF disable: trusted map consumers matter.

New priority1: public NDK codec-catalog lookup returns successfully, but caller
aborts at libmediandk capability cleanup. Minimal header-typed lookup reproduces;
no-teardown control succeeds. Ownership bug in capability performance points.
No ROM fix made; preserve private repro details.48 catalog entries incl hardware
AVC/HEVC and C2 H263/MPEG4. System/media-service PIDs unchanged. Audit-owned client
crashes remain in crash buffer/tombstones; do not claim it is empty or clear it.

Priority2: shipped wakelock BPF object has CMPXCHG/fetch atomics rejected by
legacy verifier/JIT; live EINVAL and no aggregate duration. Need real backport
or capability gate. FUSE-BPF absent/disabled with working non-BPF fallback;
gate loader rather than backport filesystem just to hide errors. Kernel-version
override remains compatibility debt. Filesystem protected_* live0, REFCOUNT_FULL
off, old FORTIFY excluded under Clang, JIT harden0/kallsyms1 are isolated future
candidates, not proven exploits or changes to apply blindly. Existing CFI/KPTI/
SELinux/stack+allocation zeroing/module signatures remain. No AVB retry/relock.
Vendor May2025 date unchanged; no exhaustive CVE/firmware availability audit.
Correct vm.unprivileged_userfaultfd live value not read; source gate/default
reviewed, ordinary shell denied after root cleanup. No disabling ART UFFD or
Perfetto solely for permissive-looking sysctls. Updated test-doc current header
separates history from present; retain remaining hardware/endurance limits.


## Active fixes following the practical audit (2026-10-26 continuation)

Owner requested fixing the actionable audit findings. Current installed/public
1792961358 remains rollback baseline. No new publication requested. Userspace
candidate artifacts/security-userspace-candidate-20261025 includes new maintained
forks tylxr59/android_frameworks_av b911f1a (fix/los24-codec-lifetime) and
android_system_bpf c2621ec (fix/los24-fuse-capability), both pushed. Six-fork local
manifest and candidate manifests security-userspace-20261025.xml /
security-userspace-forks-20261025.xml preserve existing four source pins.
Do not sync using released four-fork pins over this active work.

Codec original extracted wrappers fail ASan; corrected alias-owner lifetime and
100copy/teardown cycles pass ASan/UBSan, including retained point outliving its
wrapper/original reference. Actual-source host regression lives in framework fork.
Loader has seven FUSE-entry parser tests plus original release-parser test;
test binaries archived privately outside product staging, not run on tablet yet.
Initial Clippy nested-if build failure fixed without disabling warnings. Full
ROM/recovery/check-vintf-all build finished; host guard rejected only inherited
EMPTY DATA/nativetest directories, not test files. Guard now rejects files only;
los24-security-userspace-package.service verifies/signs exact archived targetfiles.
Check actual unit/log/progress; no install was performed as of this checkpoint.

Kernel backport preparation is isolated at artifacts/kernel-security-source-20261025
on fix/los24-bpf-atomics; main Android kernel and userspace candidate remain dc07.
Generic atomics commits adapted with original authors: d420e8e44,56613e4ec,
8a905eec2,cf273dacb,4317c7a6f,a381f62f1. ARM64 JIT/encoder prerequisites and
security follow-ups still in progress; no kernel build/device claim. Private
upstream patches/history/helpers in artifacts/security-compat-fixes-20261025.
Never ship incomplete generic support before correct JIT and verifier tests.
User asked to continue; tablet currently absent from ADB, reconnect question pending.
Rooted debugging stays off. Fix syscall/FS/refcount/FORTIFY/JIT hardening in
isolated candidates; no blind BPF-disable, AVB retry/relock, or audio TI work.

Security continuation: userspace1792969106 is now installed with original kernel.
Both native loader test ABIs passed8 tests each as UID2000. Minimal NDK lookup
and complete48-entry catalog both exit0 with NORMAL teardown; no _Exit bypass,
allocator suppression or crash-buffer clearing. Empty current crash buffer and
standard encrypted/unlocked/enforcing/UID2000/RooteddebugOFF checks passed.
Owner confirmed pattern/setup/video and hardware smoke checks. Actual boot log
has bpfloader exit0 and no old missing-FUSE-entry error; fuseMedia object remains
in the package. Backend remains unsupported and normal filesystem fallback stays.
Wakelock errors remain expected with unchanged dc07 kernel. Matching recovery and
full boot/DTBO/recovery hashes passed; original vbmeta unchanged. Owner recovery-
menu Android return is pending. Private evidence in security-userspace candidate.

Atomic-only full isolated kernel build and public BTF validator passed at e803
(code) plus test-only321c39c9f. Atomic source branch pushed. Main Android kernel
now321c39c9f on fix/los24-bpf-atomics; six-fork local manifest updated. Separate
artifacts/security-atomic-candidate-20261026 queues full ROM/signing after isolated
hardening build to bound memory; unitlos24-security-atomic-rom. No auto-install.
Its expected baseline is1792969106; do not run installer against another build.

Separate worktree branch fix/los24-security-hardening has931040132 (Clang-aware
FORTIFY adaptation/actual attribute+version probe),739fbedf7 (full refcounts,
FS protections and all-program JIT blinding/no JIT exports),936030e83 (actual-source
FORTIFY host tests), pushed. Hardening config has real FORTIFY/REFCOUNT_FULL enabled;
full isolated kernel unitlos24-security-hardening is compiling/linking. No runtime
hardening success claimed and main atomic ROM excludes these changes. Private
preparation and results under artifacts/security-compat-fixes-20261025/; keep
independent artifacts/security-{kernel,hardening}-candidate-20261026 outputs.
Do not edit source used by an active full kernel compilation. Legacy wrappers
retain object-size type0; this does not add newer member-bound checking. Both
Clang22/GCC actual-wrapper valid/constant-overflow/dynamic-trap host tests pass.

Latest checkpoint: userspace1792969106 recovery-menu Android return completed;
owner pattern/setup and saved marker persisted, standard final checks passed.
Owned marker removed; no temporary native binaries remain. Progress COMPLETE in
artifacts/security-userspace-candidate-20261025/. Public feed still1792961358.
Hardening full isolated kernel AND BTF checks passed. Binary checker confirms672
real FORTIFY calls and actual intended protected*/JIT defaults, not config-only
claims. No hardening runtime install/test yet. Atomic-only ROM pipeline is active
los24-security-atomic-rom.service/logs/security-atomic-rom-build.log, no automatic
install. Helpers/output artifacts/security-atomic-candidate-20261026/. Its signing
uses existing47 identities. Device remains booted/unlocked1792969106, UID2000,
RooteddebugOFF. Keep atomic vs hardening candidates separate for fault isolation.


Atomic1793017415 is now locally COMPLETE: owner original-pattern/setup/hardware,
43live atomic cases +1024concurrent unique fetch values, both AOSP ABI suites
6pass/2intentional-disabled-skip each, initialized productionmap and real suspend
aggregate duration, no BPFloader errors, DMA1024buffers/200earlycloses/concurrent
allocation and final recovery/full partition hashes/menu-return/data checks pass.
RooteddebugOFF/UID2000/enforcing/FBE/emptycrashbuffer; probes/marker removed.
Correct vm.unprivileged_userfaultfd runtime0 confirmed. Initial malformed EXTRA
probe corrected in a99cbdcd5; kernel unchanged and verifier rejection preserved.
Private stageB/runtime retains all original/retry logs. No OTA publication.

Full hardening ROM now building separately in artifacts/security-hardening-rom-20261026,
unitlos24-security-hardening-rom, logs/security-hardening-rom-build.log. Main
Android kernel a99cbdcd54c31cbfab2a6699e0731c99df04bf73 on local
fix/los24-security-hardening-rom; local six-fork manifest points canonical pushed
fix/los24-security-hardening branch. Other five forks unchanged. Code remains
931040132/739fbedf7 plus test-only commits. Actual matched targetfiles/kernel
metadata, binary defaults/FORTIFY callsites, BTF, signing and one-project diff
must pass before installing. prepare-install.py allows only specific hardening
config deltas plus already-disabled PROFILE_ALL_BRANCHES prompt disappearing
because its Kconfig prompt depends !FORTIFY_SOURCE; it remains disabled.
Current installed/rollback remains tested1793017415. Hardening tests/installation
are authorized by owner fixing request, no new publication request.


## Completed local security/compatibility candidate1793018822

Owner-requested actionable fixes are installed/tested, not publicly released.
Exact sources: frameworksb911f1a, loaderc2621ec, kernela99cbdcd5; device038bb20,
vendor1c0a6f2, Pixeld4f83b6 unchanged. Six-fork candidate manifests are committed.
Kernelcanonicalfix/los24-security-hardening now has test-only 400e815c0 beyond ROM
pina99; do not rebuild/publish a moving tip as though it were this tested image.

Full strict build/signing/VINTF/BTF and actualbinary672FORTIFYcalls/defaults passed.
Live FS1/1/2/2 and JITharden2 pass behavioral/regressiontests, including capless
cross-owner filesystem checks, atomic43+1024uniqueconcurrentreturns, bothAOSP
6pass/2intentional-skip accountingABIs, initializedproductionduration and DMA1k/
200earlyclose/no-retained tests. Standard NetBpfLoad writes kallsyms1, but kernel
bpf_jit_kallsyms_enabled returnsfalsewhenharden>0; actualhashedJITsymbolcount0.
Do not add a Connectivity fork or blind sysctl counterwrite for this benign
request. vm.unprivileged_userfaultfd0 observed; trustedBPF/ART/Perfetto preserved.

Owner usualpattern/setup/video/Wi-Fi/cameras/speakers/AirPods/SPen/rotate/MTP passed.
Matchingrecovery/fullboot-DTBO-recoveryhashes/originalvbmeta and finalmenuAndroid
return/FBE/unlockedmarker/setupflags passed. Markers/helpers/FSfixtures removed,
normalUID2000/rootdebugOFF/SELinuxenforcing/emptycrashbuffer. No wipe/logger/rootapp,
AVBretry/relock or new keys. Rawlogs stay private in the workspace; evidence
artifacts/security-hardening-rom-20261026/progress.json COMPLETE and final-cleanup.json.
Earlier pending notes above are historical. Public release/feed still1792961358;
no shipping request was given. Docs/CHANGES reflect bounded proof and limitations.
An explicit future push-update request can publish the exact tested candidate
using existing keys/runbook after preparing/verifying all release assets.


Owner explicitly authorized publication of tested1793018822. Exact12-asset bundle
prepared in artifacts/security-release-20261026/release; sourcepins promoted to
testedmanifest, feed unchanged until successful upload. No rebuild or key change.
Only3/1242projects differ from priorrelease (kernel/frameworksAV/BPFloader).
Preserve releases and inspect actual remote state before any retry.


## Published security/compatibility release1793018822

Owner authorized [publication](https://github.com/tylxr59/lineageos-for-gta4xlveu/releases/tag/lineage-24.0-20261026-gta4xlveu-1793018822) after complete signed no-wipe local testing.
Exact tested ROM SHA2568524422271201c2423e452f15eb575c1de23691a3f15599b431edd55f0501b30;
12assets/GitHubSHA256/sizes, freshpublicROM/checksums and canonical8entryHTTPSfeed
onhost/tablet allverified. Resolved/fork pins match1242projects; onlykernel,
frameworksAV andBPFloader differ from1792961358. Six maintainedforks nowreleased.
Newertest-onlykernel400e isnotROMpina99. No rebuild/newkeys/wipe/manualvbmetaflash.
Alllocalhardware/data/rootOFF/recovery/runtimeproof remains documented separately.
Tablet alreadyruns1793018822, so no new older-to-newer publicUpdaterinstallclaim.
Earlier pending/no-publication statements are historical. Source/docs/README and
feed now identifythisrelease. Evidence artifacts/security-release-20261026/.
Publisher isstandalonePython/OpenSSL/Git/gh andranonhostwithauthenticatedgh;
Ubuntu signing/buildenvironment lacksgithubCLI. No credentials copied or newpackages.


## November5 completion in progress (2026-11-05)

Owner requested finishing the work. See docs/november5-kernel-review.md and the
97-entry docs/november5-coverage.json. Eight closed Qualcomm firmware entries
remain unverified; no2026-11-05 patch-date claim. All public Qualcomm references
now obtained via CodeLinaro-mirror; older vendor/firmware limitations remain.

Candidate kernel be84fa84d (HID/network/SCO plus timer NULL-sighand ordering)
and newly maintained CAF sm8150 display64fd995 (bounds HDR metadata before copy)
are pushed on security/los24-november5-20261105. Seven exact maintained fork pins
and1,242-project snapshot are manifests/candidates/november5-final[-forks]-20261105.xml.
Only kernel and selected hardware/qcom-caf/sm8150/display revisions change from
release; similarly named hardware/qcom/sm8150/display is not the HWC build input.
Source-object/focused modeled negative-control tests pass; no device proof yet.
Full build/sign pipeline unitlos24-november5-final-build runs in private
artifacts/november5-final-candidate-20261105; progress.json authoritative. First graph
attempt stopped before display source expansion and preserved separately.
Normal local checkouts/manifests now select candidate pins; public resolved/feed
remain release1793911332. No publication of this new candidate authorized.

Fresh owned November5 continuity marker on tablet must remain through final
recovery/data tests, then be removed. Baseline normalADB/rootOFF/unlocked and
bounded loopback/sendfile/epoll/timer regressions pass. Helper removed, raw logs
private. Keep existing47keys/backup unchanged. Candidate needs full host checks,
installation, owner hardware, runtime/recovery/data verification and cleanup.

Preceding expanded snapshot passed full unsigned host checks; signing stopped
before adding the independently applicable timer release/acquire hunk. Earlier
artifacts preserved. ARM64 timer IR negative control confirms new barriers.
