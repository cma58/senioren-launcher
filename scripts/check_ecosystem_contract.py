#!/usr/bin/env python3
"""Check the legacy command catalog and four source-level compatibility pairs."""

import argparse
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[1]
LAUNCHER_BASELINE = "eab0bf21a85f43b8b15ad8a7f99d90c64f6e4282"
ADMIN_BASELINE = "9e5411a0d3b578fe9b2d75055be2bf2bcc0a1334"
LAUNCHER_RECEIVER = "app/src/main/java/com/seniorenlauncher/receiver/SmsReceiver.kt"
ADMIN_SOURCE = "app/src/main/java/com/example/seniorenbeheerder"
ADMIN_UI = ("DashboardScreen", "SafetyScreen", "SettingsScreen", "ZorgAgendaScreen")
LEGACY_SWITCHES = {"#WIFI", "#BT", "#STIL", "#VEILIG", "#SLOT"}


def git(repo, *args):
    return subprocess.check_output(["git", "-C", str(repo), *args], text=True)


def launcher_commands(repo, ref):
    source = git(repo, "show", f"{ref}:{LAUNCHER_RECEIVER}")
    return set(re.findall(r'cmdUpper\.(?:startsWith|contains)\("((?:#|LAUN_)[A-Z_]+)"\)', source))


def admin_commands(repo, ref):
    calls = []
    for screen in ADMIN_UI:
        source = git(repo, "show", f"{ref}:{ADMIN_SOURCE}/ui/{screen}.kt")
        calls.extend(re.findall(r'onSendCommand\("([^\n]*?)\)\s*}', source))
    names = {call.split()[0].strip('"') for call in calls}
    english_switches = {
        call.split()[0] for call in calls
        if call.split()[0] in LEGACY_SWITCHES and '"ON"' in call and '"OFF"' in call
    }
    return names, english_switches


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("admin_repo", type=Path)
    parser.add_argument("--launcher-ref", default="HEAD")
    parser.add_argument("--admin-ref", default="HEAD")
    args = parser.parse_args()
    catalog = (ROOT / "docs" / "PROTOCOL_SPECIFICATION.md").read_text()
    expected = set(re.findall(r'^\| `((?:#|LAUN_)[A-Z_]+)` \|', catalog, re.M))
    actual = launcher_commands(ROOT, args.launcher_ref)
    if actual != expected:
        raise SystemExit(f"Catalogusafwijking. Ongedocumenteerd: {sorted(actual - expected)}. Verouderd: {sorted(expected - actual)}")

    for l_old, l_ref in ((True, LAUNCHER_BASELINE), (False, args.launcher_ref)):
        for a_old, a_ref in ((True, ADMIN_BASELINE), (False, args.admin_ref)):
            sent, english = admin_commands(args.admin_repo, a_ref)
            if not sent or not LEGACY_SWITCHES.issubset(sent):
                raise SystemExit(f"Beheerder-UI-dekking onvolledig in {a_ref}")
            missing = sent - launcher_commands(ROOT, l_ref)
            if missing:
                raise SystemExit(f"Onbekende launchercommando's in {l_ref}: {sorted(missing)}")
            if english != (LEGACY_SWITCHES if a_old else set()):
                raise SystemExit(f"Onverwachte waarde voor sms-schakelaars in {a_ref}: {sorted(english)}")
            switch_warning = sorted(english) if l_old else []
            print(f"Launcher {git(ROOT, 'rev-parse', '--short', l_ref).strip()} / "
                  f"Beheerder {git(args.admin_repo, 'rev-parse', '--short', a_ref).strip()}: "
                  f"{len(sent)} commandonamen. Historische schakelafwijkingen: {switch_warning or 'geen'}.")


if __name__ == "__main__":
    main()
