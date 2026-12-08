# Senioren Launcher — development roadmap

Restart: 2026-12-08. Original upstream: cma58/senioren-launcher. Baseline: eab0bf21a85f43b8b15ad8a7f99d90c64f6e4282 (0.8.8). Existing GPL rights remain unchanged.

## P0 — baseline and security
- [x] Create isolated development branch; preserve main.
- [x] Inspect previous CI result (run 30816375789 succeeded).
- [x] Replace suffix-based SMS sender matching with full international number comparison (implementation only; tests pending).
- [ ] Verify fresh debug build and tests; add regression tests for international numbers and invalid senders.
- [ ] Review all remote commands, require explicit pairing and authentication for sensitive reads and writes; do not describe ordinary SMS as encrypted.
- [ ] Audit PIN storage, retry limits, exported components, logs, backups, permissions and update signature validation.
- [ ] Verify compatibility with Senioren Beheerder before changing protocol.
- [ ] Review license notices, contributor rights and official distribution identity; preserve existing GPL grants.

## P1 — accessibility and reliability
- [ ] Regression-test existing SOS, calls, SMS, medication, alarms, fall detection, home grid and offline behavior.
- [ ] Test large font/display scaling, TalkBack, setup and permission recovery on Android 8+ supported devices.
- [ ] Extract UI strings and introduce reviewed translations incrementally.
- [ ] Separate transport, authorization and command handling; no mandatory Telegram dependency.

## P2 — expansion
- [ ] Evaluate optional communication providers and secure pairing architecture.
- [ ] Improve documentation, website and official release channels.
- [ ] Evaluate proposed external contributions individually, preserving attribution and license obligations.

## Release gates
No production merge or release until build, regression tests, privacy/security review, migration and signing compatibility checks are complete. Test emergency features with controlled contacts, never live emergency numbers. Keep signing keys and credentials outside the repository. No new external access or licensing changes without owner approval.
