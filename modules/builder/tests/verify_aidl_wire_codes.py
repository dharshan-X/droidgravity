#!/usr/bin/env python3
"""
verify_aidl_wire_codes.py - Verify pure-Java AIDL Stub wire codes & zero androidx deps.
"""
import os
import re
import sys

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_ROOT = os.path.dirname(os.path.dirname(os.path.dirname(SCRIPT_DIR)))
APP_JAVA = os.path.join(PROJECT_ROOT, "app", "src", "main", "java")


def parse_transactions(java_path):
    with open(java_path, "r", encoding="utf-8") as f:
        text = f.read()
    # Matches: static final int TRANSACTION_foo = (android.os.IBinder.FIRST_CALL_TRANSACTION + 107);
    pattern = re.compile(
        r"static\s+final\s+int\s+TRANSACTION_([A-Za-z0-9_]+)\s*=\s*"
        r"\(android\.os\.IBinder\.FIRST_CALL_TRANSACTION\s*\+\s*(\d+)\)\s*;"
    )
    return {m.group(1): 1 + int(m.group(2)) for m in pattern.finditer(text)}


def main():
    ishizuku = os.path.join(APP_JAVA, "moe", "shizuku", "server", "IShizukuService.java")
    if not os.path.isfile(ishizuku):
        print(f"FAIL: missing {ishizuku}", file=sys.stderr)
        sys.exit(1)

    tx = parse_transactions(ishizuku)
    expected = {
        "getVersion": 3,
        "getUid": 4,
        "checkPermission": 5,
        "newProcess": 8,
        "getSELinuxContext": 9,
        "getSystemProperty": 10,
        "setSystemProperty": 11,
        "addUserService": 12,
        "removeUserService": 13,
        "requestPermission": 15,
        "checkSelfPermission": 16,
        "shouldShowRequestPermissionRationale": 17,
        "attachApplication": 18,
        "exit": 101,
        "attachUserService": 102,
        "dispatchPackageChanged": 103,
        "isHidden": 104,
        "dispatchPermissionConfirmationResult": 105,
        "getFlagsForUid": 106,
        "updateFlagsForUid": 107,
        "getVirtualMachineManager": 108,
        "getStorageProxy": 109,
        "getAICorePlus": 110,
        "getWindowManagerPlus": 111,
        "getContinuityBridge": 112,
        "updatePlusFeatureEnabled": 113,
        "getOverlayManagerPlus": 114,
        "getNetworkGovernorPlus": 115,
        "getActivityManagerPlus": 116,
        "setPlusSetting": 117,
        "elevateApp": 118,
        "getRecentLogs": 119,
        "getPlusSetting": 120,
        "isPlusFeatureEnabled": 121,
        "registerAIAutomationBridge": 122,
        "getStatusBarGovernorPlus": 123,
        "getPackageGovernorPlus": 124,
        "getDisplayTunerPlus": 125,
        "getAppInspector": 126,
        "getPrivilegedDataSource": 127,
        "getBackupRestorePlus": 128,
        "getApkPatcher": 129,
        "getDeviceControlPlus": 130,
        "getTaskManagerPlus": 131,
    }
    for name, code in expected.items():
        actual = tx.get(name)
        if actual != code:
            print(f"FAIL: IShizukuService.{name} expected wire={code}, got={actual}", file=sys.stderr)
            sys.exit(1)

    af_dir = os.path.join(APP_JAVA, "af", "shizuku", "server")
    plus_interfaces = sorted(
        f for f in os.listdir(af_dir) if f.startswith("I") and f.endswith(".java")
    )
    if len(plus_interfaces) != 18:
        print(f"FAIL: expected 18 Plus interfaces, found {len(plus_interfaces)}: {plus_interfaces}", file=sys.stderr)
        sys.exit(1)

    for rel_dir in ("moe", "af", "rikka"):
        base = os.path.join(APP_JAVA, rel_dir)
        for root, _, files in os.walk(base):
            for fname in files:
                if not fname.endswith(".java"):
                    continue
                fpath = os.path.join(root, fname)
                with open(fpath, "r", encoding="utf-8") as f:
                    content = f.read()
                if "androidx." in content:
                    print(f"FAIL: androidx reference left in {fpath}", file=sys.stderr)
                    sys.exit(1)

    print(f"[OK] Verified {len(expected)} IShizukuService codes and {len(plus_interfaces)} Plus AIDL interfaces (zero androidx)")


if __name__ == "__main__":
    main()
