#!/usr/bin/env python3
"""
android_sandbox.py - Enables Android-native terminal sandbox via exebox urpc.Local.

1. Patches google3/devtools/ai/sandbox/exebox.Availability to return (true, "")
   so language_server and the Web UI treat Terminal Sandbox as available on Android
   despite blocked Linux user namespaces / Landlock.
2. Patches google3/devtools/ai/sandbox/exebox.(*Box).init so the `ldrb + tbz` guard
   that branches into initSbox (CLONE_NEWUSER/mount/pivot_root) is replaced with NOP,
   routing exebox through its built-in in-process urpc.Local + startLocalProxy path
   while preserving buildEnv, writeProxyCert, and EXEBOXESCAPE for agy-sandbox.
"""
import os
import struct
import sys
from typing import Any, Dict, List, Tuple

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
PATCHES_ROOT = os.path.abspath(os.path.join(SCRIPT_DIR, "..", ".."))
sys.path.insert(0, os.path.join(PATCHES_ROOT, "engine"))

import elf_scanner
import pclntab_scanner

AVAIL_FUNC = "google3/devtools/ai/sandbox/exebox.Availability"
INIT_FUNC = "google3/devtools/ai/sandbox/exebox.(*Box).init"

# Stack-split check prologues:
#   ldr x16, [x28, #16]        (0xf9400b90)
#   cmp sp, x16                (0xeb3063ff)  -- or sub x17, sp, #imm; cmp x17, x16
#   b.ls morestack             ((insn & 0xff00001f) == 0x54000009)
LDR_X16_X28_16 = 0xF9400B90
CMP_SP_X16 = 0xEB3063FF
CMP_X17_X16 = 0xEB10023F

# mov x0, #1; mov x1, xzr; mov x2, xzr; ret
AVAIL_PATCH = b"\x20\x00\x80\xd2\xe1\x03\x1f\xaa\xe2\x03\x1f\xaa\xc0\x03\x5f\xd6"

# nop (0xd503201f)
NOP_INSN = 0xD503201F
NOP_BYTES = b"\x1f\x20\x03\xd5"

SEARCH_WINDOW = 0x200


def _scan_availability(data: bytearray, base: int, text_off: int, text_size: int, pcln: Dict[str, Any]) -> Tuple[List[int], List[int]]:
    clean: List[int] = []
    patched: List[int] = []
    fn_info = pclntab_scanner.find_function(data, pcln, AVAIL_FUNC)
    if not fn_info:
        return clean, patched

    entry_off, _ = fn_info
    fn_base = text_off + entry_off
    end = min(fn_base + SEARCH_WINDOW, text_off + text_size - len(AVAIL_PATCH))

    for pos in range(fn_base, end + 1, 4):
        if data[pos:pos + len(AVAIL_PATCH)] == AVAIL_PATCH:
            patched.append(pos)
            break
        w0, w1, w2 = struct.unpack_from("<III", data, pos)
        if w0 != LDR_X16_X28_16:
            continue
        if w1 == CMP_SP_X16 and (w2 & 0xFF00001F) == 0x54000009:
            clean.append(pos)
            break
        if (w1 & 0xFF0003FF) == 0xD10003F1 and w2 == CMP_X17_X16:
            w3 = struct.unpack_from("<I", data, pos + 12)[0]
            if (w3 & 0xFF00001F) == 0x54000009:
                clean.append(pos)
                break
    return clean, patched


def _scan_box_init(data: bytearray, base: int, text_off: int, text_size: int, pcln: Dict[str, Any]) -> Tuple[List[int], List[int]]:
    clean: List[int] = []
    patched: List[int] = []
    fn_info = pclntab_scanner.find_function(data, pcln, INIT_FUNC)
    if not fn_info:
        return clean, patched

    entry_off, fn_size = fn_info
    fn_base = text_off + entry_off
    scan_len = max(fn_size + 0x100, 0x300)
    end = min(fn_base + scan_len, text_off + text_size - 12)

    for pos in range(fn_base, end + 1, 4):
        w0, w1 = struct.unpack_from("<II", data, pos)
        # Match `ldrb wRt, [xRn]` (immediate unsigned offset 0: 0x39400000 | Rn<<5 | Rt)
        if (w0 & 0xFFFFFC00) != 0x39400000:
            continue
        rt = w0 & 0x1F
        # Clean: `tbz wRt, #0, forward_offset` -> op=0x36, b40=0, Rt matches, imm14 > 0
        if (w1 & 0xFFF8001F) == (0x36000000 | rt):
            imm14 = (w1 >> 5) & 0x3FFF
            if 0 < imm14 < 0x200:
                clean.append(pos + 4)
                break
        # Patched: `nop` directly following `ldrb wRt, [xRn]`
        if w1 == NOP_INSN:
            patched.append(pos + 4)
            break
    return clean, patched


def scan(data: bytearray) -> Dict[str, List[int]]:
    elf_bases = elf_scanner.find_elf_headers(data)
    avail_clean: List[int] = []
    avail_patched: List[int] = []
    init_clean: List[int] = []
    init_patched: List[int] = []

    for idx, base in enumerate(elf_bases):
        region_end = elf_bases[idx + 1] if idx + 1 < len(elf_bases) else len(data)
        text_info = elf_scanner.get_text_section(data, base)
        if not text_info:
            continue
        text_off, text_size = text_info
        pcln = pclntab_scanner.find_pclntab(data, base, region_end)
        if not pcln:
            continue

        ac, ap = _scan_availability(data, base, text_off, text_size, pcln)
        ic, ip = _scan_box_init(data, base, text_off, text_size, pcln)
        avail_clean.extend(ac)
        avail_patched.extend(ap)
        init_clean.extend(ic)
        init_patched.extend(ip)

    return {
        "avail_clean": avail_clean,
        "avail_patched": avail_patched,
        "init_clean": init_clean,
        "init_patched": init_patched,
    }


def apply(data: bytearray, verify: bool = False, dry_run: bool = False, allow_missing: bool = False) -> Tuple[bool, Dict[str, Any]]:
    sites = scan(data)
    ac = sites["avail_clean"]
    ap = sites["avail_patched"]
    ic = sites["init_clean"]
    ip = sites["init_patched"]

    info: Dict[str, Any] = {
        "name": "android_sandbox",
        "description": "Enable exebox.Availability and route (*Box).init via urpc.Local on Android",
        "avail_clean": [hex(x) for x in ac],
        "avail_patched": [hex(x) for x in ap],
        "init_clean": [hex(x) for x in ic],
        "init_patched": [hex(x) for x in ip],
    }

    avail_total = len(ac) + len(ap)
    init_total = len(ic) + len(ip)

    if avail_total == 0 or init_total == 0:
        if allow_missing:
            info["status"] = "skipped_missing"
            return True, info
        info["status"] = "signature_not_found"
        return False, info

    if verify:
        ok = (len(ac) == 0 and len(ap) == 1 and len(ic) == 0 and len(ip) == 1)
        info["status"] = "verified" if ok else "verify_failed"
        return ok, info

    if len(ac) == 0 and len(ic) == 0:
        info["status"] = "already_patched"
        return True, info

    if len(ac) > 1 or len(ic) > 1:
        info["status"] = "ambiguous_sites"
        return False, info

    if not dry_run:
        if len(ac) == 1:
            pos = ac[0]
            data[pos:pos + len(AVAIL_PATCH)] = AVAIL_PATCH
        if len(ic) == 1:
            pos = ic[0]
            data[pos:pos + len(NOP_BYTES)] = NOP_BYTES
        info["status"] = "patched"
    else:
        info["status"] = "dry_run"

    return True, info
