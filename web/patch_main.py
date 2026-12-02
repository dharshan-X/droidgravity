#!/usr/bin/env python3
"""
web/patch_main.py - Dynamic patcher for web/main.js.

Locates the Appearance settings block and injects the Desktop Mode toggle
if not already present. Safe, idempotent, and resilient to upstream changes.
"""

import sys
import os
import re

def patch_folder_picker_initial_path(content):
    if "externalStorageDir" in content:
        print("[web-patch] Folder picker initialPath already patched in main.js")
        return content, True

    pattern = re.compile(r'(initialPath:)([^,]+)(,fetchDirectoryContents:)')
    m = pattern.search(content)
    if not m:
        print("[web-patch] Interactive folder picker initialPath not matched in main.js", file=sys.stderr)
        return content, False

    orig_expr = m.group(2)
    new_expr = (
        '(window.__APP_CONFIG__?.externalStorageDir||'
        '(typeof window!=="undefined"&&window.Android?"/storage/emulated/0":'
        f'({orig_expr})))'
    )
    content = content[:m.start(2)] + new_expr + content[m.end(2):]
    print("[web-patch] Successfully patched folder picker initialPath into main.js")
    return content, True


def patch_main(file_path):
    if not os.path.isfile(file_path):
        print(f"[web-patch] file not found: {file_path}", file=sys.stderr)
        return False

    with open(file_path, "r", encoding="utf-8") as f:
        content = f.read()

    changed = False

    if "Desktop Mode" in content or "ag_desktop_mode" in content:
        print("[web-patch] Desktop Mode toggle already present in main.js")
    else:
        # 1. Locate Theme element in Appearance settings
        theme_idx = content.find('{label:"Theme"')
        theme_match = None
        react_id = "A"
        if theme_idx != -1:
            window_start = max(0, theme_idx - 100)
            window_end = min(len(content), theme_idx + 500)
            window_text = content[window_start:window_end]
            theme_pattern = re.compile(
                r'([A-Za-z0-9_$]+)\.createElement\(([A-Za-z0-9_$]+),\{label:"Theme",.*?onSelect:[A-Za-z0-9_$]+\}\)'
            )
            theme_match = theme_pattern.search(window_text)
            if theme_match:
                react_id = theme_match.group(1)

        if not theme_match:
            print("[web-patch] Theme element not matched in main.js", file=sys.stderr)
            return False

        # 2. Locate hook injection site before the Appearance return statement
        hook_region_start = max(0, theme_idx - 500)
        hook_region = content[hook_region_start:theme_idx]
        ret_pattern = re.compile(
            r'return\s+' + re.escape(react_id) + r'\.createElement\(' + re.escape(react_id) + r'\.Fragment,null,' + re.escape(react_id) + r'\.createElement\([A-Za-z0-9_$]+,\{title:"Appearance"[\s,}]'
        )
        ret_match = ret_pattern.search(hook_region)
        if not ret_match:
            print("[web-patch] Appearance return statement not matched in main.js", file=sys.stderr)
            return False

        ret_abs_pos = hook_region_start + ret_match.start()

        injected_hook = (
            f"var [isDesktop,setIsDesktop]=(0,{react_id}.useState)(()=>{{"
            "try{if(window.Android&&typeof window.Android.isDesktopMode==='function')return window.Android.isDesktopMode();"
            "var s=localStorage.getItem('ag_desktop_mode');return s===null?!1:s==='true'}catch(_){return !1}});"
            f"var onDesktopToggle=(0,{react_id}.useCallback)(v=>{{"
            "setIsDesktop(v);try{localStorage.setItem('ag_desktop_mode',String(v));"
            "if(window.Android&&typeof window.Android.setDesktopMode==='function')window.Android.setDesktopMode(v)}catch(_){}},[]);"
        )

        # 3. Detect setting item and switch components from any rightElement switch row
        item_comp = None
        switch_comp = None
        for m in re.finditer(r'rightElement:', content):
            pos = m.start()
            re_window = content[max(0, pos - 220):min(len(content), pos + 220)]
            item_m = re.search(
                r'([A-Za-z0-9_$]+)\.createElement\(([A-Za-z0-9_$]+),\{label:[^}]*?rightElement:',
                re_window,
            )
            sw_m = re.search(
                r'rightElement:[^}]*?([A-Za-z0-9_$]+)\.createElement\(([A-Za-z0-9_$]+),\{checked:',
                re_window,
            )
            if item_m and sw_m:
                item_comp = item_m.group(2)
                switch_comp = sw_m.group(2)
                break

        if not item_comp or not switch_comp:
            item_comp = item_comp or "v3"
            switch_comp = switch_comp or "dX"

        orig_theme = theme_match.group(0)
        injected_theme = (
            orig_theme
            + f',{react_id}.createElement({item_comp},{{label:"Desktop Mode",description:"Use desktop viewport and user agent for the workspace",'
            + f'rightElement:{react_id}.createElement({switch_comp},{{checked:isDesktop,onCheckedChange:onDesktopToggle}})}})'
        )

        # Inject hook before return (ret_abs_pos < theme_idx), then replace theme element
        content = content[:ret_abs_pos] + injected_hook + content[ret_abs_pos:]
        content = content.replace(orig_theme, injected_theme, 1)
        changed = True
        print(f"[web-patch] Successfully patched Desktop Mode toggle into main.js (item={item_comp}, switch={switch_comp})")

    content, picker_ok = patch_folder_picker_initial_path(content)
    if not picker_ok:
        return False

    content, sp_changed = patch_side_panel_browser(content)
    changed = changed or sp_changed

    content, sb_changed = patch_strict_sandbox_toggle(content)
    changed = changed or sb_changed

    content, hlw_changed = patch_halloween_theme(content)
    changed = changed or hlw_changed

    if changed or "externalStorageDir" in content:
        with open(file_path, "w", encoding="utf-8") as f:
            f.write(content)

    return True


def patch_strict_sandbox_toggle(content):
    if "Strict Sandbox (proot)" in content or "__agStrictSbRow" in content:
        print("[web-patch] Strict Sandbox (proot) toggle already present in main.js")
        return content, False

    # Anchor on literal substring first to avoid scanning the whole multi-MB bundle with backtracking regex
    sb_anchor = None
    anchor_start = 0
    anchor_end = 0
    sb_pat = re.compile(
        r'([A-Za-z0-9_$]+)\.createElement\(([A-Za-z0-9_$]+),\{label:"Enable sandbox mode",[^}]*rightElement:\1\.createElement\(([A-Za-z0-9_$]+),\{checked:'
    )
    pos = 0
    while True:
        idx = content.find('label:"Enable sandbox mode"', pos)
        if idx == -1:
            break
        w_start = max(0, idx - 100)
        w_end = min(len(content), idx + 700)
        m = sb_pat.search(content[w_start:w_end])
        if m:
            sb_anchor = m
            anchor_start = w_start + m.start()
            anchor_end = w_start + m.end()
            break
        pos = idx + 1

    if not sb_anchor:
        print("[web-patch] Sandbox settings block not matched in main.js", file=sys.stderr)
        return content, False

    react_id = sb_anchor.group(1)
    item_comp = sb_anchor.group(2)
    switch_comp = sb_anchor.group(3)

    strict_comp_expr = (
        f'(window.__agStrictSbRow||(window.__agStrictSbRow=function(){{'
        f'var _s=(0,{react_id}.useState)(function(){{try{{return window.Android&&typeof window.Android.isStrictSandbox==="function"?!!window.Android.isStrictSandbox():!1}}catch(_){{return !1}}}}),'
        f's=_s[0],setS=_s[1];'
        f'return {react_id}.createElement({item_comp},{{label:"Strict Sandbox (proot)",'
        f'description:"Use proot bind-mount isolation to mask ~/.gemini, ~/.config, and runtime/ (auto-installs proot via pkg)",'
        f'rightElement:{react_id}.createElement({switch_comp},{{checked:s,onCheckedChange:function(v){{setS(!!v);try{{window.Android&&typeof window.Android.setStrictSandbox==="function"&&window.Android.setStrictSandbox(!!v)}}catch(_){{}}}}}})}})'
        f'}}))'
    )

    did_change = False
    win_start = max(0, anchor_start - 500)
    win_end = min(len(content), anchor_end + 5500)
    win_slice = content[win_start:win_end]

    # 1. Inject into modern Permissions Advanced / Local Details fragment (F.Fragment,null,Nd,Dc)
    frag_m = re.search(
        r'(' + re.escape(react_id) + r'\.createElement\(' + re.escape(react_id) + r'\.Fragment,null,([A-Za-z0-9_$]+),([A-Za-z0-9_$]+)\))',
        win_slice,
    )
    if frag_m:
        nd_var = frag_m.group(2)
        dc_var = frag_m.group(3)
        repl_frag = (
            f'{react_id}.createElement({react_id}.Fragment,null,{nd_var},{dc_var},'
            f'{react_id}.createElement({strict_comp_expr},null))'
        )
        win_slice = win_slice.replace(frag_m.group(1), repl_frag)
        did_change = True

    # 2. Also inject inside Ef() right after the sandbox toggle block (!cb&&Ee,C&&!cb&&Nd)
    ef_m = re.search(
        r'(![A-Za-z0-9_$]+&&[A-Za-z0-9_$]+,[A-Za-z0-9_$]+&&![A-Za-z0-9_$]+&&[A-Za-z0-9_$]+)(\))',
        win_slice,
    )
    if ef_m:
        ins_at = ef_m.end(1)
        win_slice = (
            win_slice[:ins_at]
            + f',{react_id}.createElement({strict_comp_expr},null)'
            + win_slice[ins_at:]
        )
        did_change = True

    if did_change:
        content = content[:win_start] + win_slice + content[win_end:]
        print(f"[web-patch] Injected Strict Sandbox (proot) toggle into main.js (item={item_comp}, switch={switch_comp})")
    return content, did_change


def patch_side_panel_browser(content):
    if "__agWcvBrowser" in content:
        print("[web-patch] Side Panel browser already patched in main.js")
        return content, False

    did_change = False

    # 1. Hook Gpb() so __agWcvBrowser is recognized alongside electronNative.wcvBrowser
    gpb_old = "a?.electronNative?.wcvBrowser)&&typeof a.acquire===\"function\""
    gpb_new = "a?.electronNative?.wcvBrowser||a?.__agWcvBrowser)&&typeof a.acquire===\"function\""
    if gpb_old in content:
        content = content.replace(gpb_old, gpb_new, 1)
        did_change = True
        print("[web-patch] Hooked __agWcvBrowser into Gpb() in main.js")
    else:
        print("[web-patch] Gpb() pattern not matched in main.js", file=sys.stderr)

    # 2. Enable browserAuxPane, browserSubagentWebview, and browserSubagentWebviewUx when window.Android is present
    lob_m = re.search(
        r'customFlag:"enable-hub-builtin-browser"\},feature:[A-Za-z0-9_$]+\?([A-Za-z0-9_$]+):!1',
        content,
    )
    if lob_m:
        lob_id = lob_m.group(1)
        bap_old = "browserAuxPane:{feature:!1,"
        bap_new = f'browserAuxPane:{{feature:(typeof window!=="undefined"&&window.Android?{lob_id}:!1),'
        if bap_old in content:
            content = content.replace(bap_old, bap_new, 1)
            did_change = True
            print(f"[web-patch] Enabled browserAuxPane for Android (pane={lob_id})")
    else:
        print("[web-patch] browserAuxPane LOb identifier not matched in main.js", file=sys.stderr)

    for flag_key in ("browserSubagentWebviewUx",):
        old_s = f"{flag_key}:{{feature:!1,"
        new_s = f'{flag_key}:{{feature:(typeof window!=="undefined"&&window.Android?!0:!1),'
        if old_s in content:
            content = content.replace(old_s, new_s, 1)
            did_change = True
            print(f"[web-patch] Enabled {flag_key} for Android")

    # 3. Register Side Panel browser opener hook so CDP agent tabs open inside the Side Panel
    opener_m = None
    xu_idx = content.find("=xU();")
    if xu_idx != -1:
        xu_start = max(0, xu_idx - 64)
        xu_end = min(len(content), xu_idx + 128)
        m = re.search(
            r'([A-Za-z0-9_$]+)=xU\(\);(\(0,([A-Za-z0-9_$]+)\.useEffect\)\(\(\)=>fZa\()',
            content[xu_start:xu_end],
        )
        if m:
            open_fn = m.group(1)
            react_var = m.group(3)
            injected_effect = (
                f"{open_fn}=xU();"
                f"(0,{react_var}.useEffect)(()=>{{window.__agWcvHost?.registerSidePanelOpener?.((tid,u)=>{{try{{"
                f"{open_fn}({{type:\"customView\",customView:{{customPaneKey:\"browser\",serializedInputs:JSON.stringify({{tabId:tid,initialUrl:u||\"about:blank\"}})}}}},tid,{{keepOpen:!0}})"
                f"}}catch(_){{}}}})}},[{open_fn}]);"
                f"{m.group(2)}"
            )
            abs_s = xu_start + m.start()
            abs_e = xu_start + m.end()
            content = content[:abs_s] + injected_effect + content[abs_e:]
            did_change = True
            opener_m = m
            print(f"[web-patch] Registered Side Panel browser opener in main.js (fn={open_fn})")

    if not opener_m:
        hp_idx = content.find("header_plus_dropdown_new_browser_click")
        opener_v2 = None
        v2_start = 0
        if hp_idx != -1:
            v2_start = max(0, hp_idx - 128)
            v2_end = min(len(content), hp_idx + 512)
            opener_v2 = re.search(
                r'(,)([A-Za-z0-9_$]+=\(0,([A-Za-z0-9_$]+)\.useCallback\)\(\(\)=>\{[A-Za-z0-9_$]+\("header_plus_dropdown_new_browser_click"\);'
                r'if\([^)]+\)[^;]+;\s*else if\([^)]+\)\{var [^;]+;([A-Za-z0-9_$]+)\(\{type:"customView",customView:\{customPaneKey:"browser")',
                content[v2_start:v2_end],
            )
        if opener_v2:
            react_var = opener_v2.group(3)
            open_fn = opener_v2.group(4)
            injected_effect = (
                f",_agSpOpener=(0,{react_var}.useEffect)(()=>{{window.__agWcvHost?.registerSidePanelOpener?.((tid,u)=>{{try{{"
                f"{open_fn}({{type:\"customView\",customView:{{customPaneKey:\"browser\",serializedInputs:JSON.stringify({{tabId:tid,initialUrl:u||\"about:blank\"}})}}}},tid,{{keepOpen:!0}})"
                f"}}catch(_){{}}}})}},[{open_fn}])"
                f",{opener_v2.group(2)}"
            )
            abs_s = v2_start + opener_v2.start()
            abs_e = v2_start + opener_v2.end()
            content = content[:abs_s] + injected_effect + content[abs_e:]
            did_change = True
            print(f"[web-patch] Registered Side Panel browser opener in main.js (fn={open_fn})")
        else:
            print("[web-patch] Side Panel opener hook not matched in main.js", file=sys.stderr)

    return content, did_change


def patch_halloween_theme(content):
    if 'Halloween:{background:' in content and "Halloween Theme" in content and "data-ag-halloween" in content:
        print("[web-patch] Halloween theme already present in main.js")
        return content, False

    did_change = False
    hlw_seed = (
        'Halloween:{background:"#120D1A",foregroundOverride:"#F4EDE4",'
        'primary:"#FF7518",primaryForegroundOverride:"#120D1A",codeForegroundOverride:"#FFB86C"}'
    )
    hlw_syntax = (
        'Halloween:{comment:"#7B6B99",punctuation:"#D6CBE5",property:"#4ADE80",'
        'deleted:"#FF4D6D",inserted:"#4ADE80",tag:"#FF7518",constant:"#C084FC",'
        'number:"#C084FC",string:"#FACC15",attrName:"#4ADE80",builtin:"#C084FC",'
        'operator:"#FF7518",variable:"#F4EDE4",attrValue:"#FACC15",keyword:"#FF7518",'
        'function:"#4ADE80",className:"#FFB86C",regex:"#FB7185"}'
    )
    hlw_semantic = (
        'Halloween:{link:"#C084FC",success:"#4ADE80",warning:"#FACC15",'
        'error:"#FF4D6D",homeGlow:"#FF7518",sidebar:"#160F22",card:"#1B1328",'
        'border:"#2F2145",cardBorder:"#3A2756"}'
    )

    # 1. Inject Halloween seed into c$.dark preset table
    vesper_anchor = 'Vesper:{background:"#101010",foregroundOverride:"#FFFFFF",primary:"#FFC799"}'
    if vesper_anchor in content and 'Halloween:{background:"#120D1A"' not in content:
        content = content.replace(vesper_anchor, f"{vesper_anchor},{hlw_seed}", 1)
        did_change = True

    # 2. Inject Halloween syntax tokens alongside Dracula in b$.dark
    drac_idx = content.find('Dracula:{comment:"#6272A4"')
    if drac_idx != -1 and 'Halloween:{comment:"#7B6B99"' not in content:
        brace_end = content.find("}", drac_idx)
        if brace_end != -1:
            content = content[:brace_end + 1] + "," + hlw_syntax + content[brace_end + 1:]
            did_change = True

    # 3. Inject extended semantic surface tokens into Ezc and H0d
    ezc_anchor = "let Ezc={light:{},dark:{}},Fzc"
    if ezc_anchor in content:
        content = content.replace(ezc_anchor, f"let Ezc={{light:{{}},dark:{{{hlw_semantic}}}}},Fzc", 1)
        did_change = True
    h0d_idx = content.find("function H0d(")
    if h0d_idx != -1:
        h0d_slice = content[h0d_idx:h0d_idx + 220]
        if ",d={light:{},dark:{}}," in h0d_slice:
            new_h0d = h0d_slice.replace(",d={light:{},dark:{}},", f",d={{light:{{}},dark:{{{hlw_semantic}}}}},", 1)
            content = content[:h0d_idx] + new_h0d + content[h0d_idx + 220:]
            did_change = True

    # 4. Sync data-ag-halloween + Android variant inside N0 when active preset updates
    agy_theme_idx = content.find('toggleAttribute("data-agy-theme"')
    if agy_theme_idx != -1 and "data-ag-halloween" not in content[max(0, agy_theme_idx - 400):agy_theme_idx]:
        n0_start = max(0, agy_theme_idx - 400)
        n0_win = content[n0_start:agy_theme_idx]
        m_g0 = re.search(
            r'([A-Za-z0-9_$]+)=([A-Za-z0-9_$]+)!==([A-Za-z0-9_$]+)\[([A-Za-z0-9_$]+)\],\3\[\4\]=\2\)',
            n0_win,
        )
        if m_g0:
            n_var = m_g0.group(2)
            l_var = m_g0.group(4)
            ins_pos = n0_start + m_g0.end() - 1
            sync_expr = (
                f',document.documentElement?.toggleAttribute("data-ag-halloween",{l_var}==="dark"&&{n_var}==="Halloween")'
                f',window.__agThemeSync?.setHalloween?.({l_var}==="dark"&&{n_var}==="Halloween")'
            )
            content = content[:ins_pos] + sync_expr + content[ins_pos:]
            did_change = True

    # 5. Add a quick "Halloween Theme" toggle in Settings -> Appearance right below Desktop Mode
    dm_idx = content.find('label:"Desktop Mode"')
    if dm_idx != -1 and "Halloween Theme" not in content[max(0, dm_idx - 500):dm_idx + 900]:
        q_start = max(0, dm_idx - 1800)
        q_head = content[q_start:dm_idx]

        # Anchor F0, ic(ni,...), y0d locally near their literal strings
        f0_idx = content.find("`theme-preset-${")
        f0_fn = "F0"
        if f0_idx != -1:
            m_f0 = re.search(r'function ([A-Za-z0-9_$]+)\([A-Za-z0-9_$]+\)\{return`theme-preset-\$\{', content[max(0, f0_idx - 80):f0_idx + 40])
            if m_f0:
                f0_fn = m_f0.group(1)

        y0d_idx = content.find('"--syntax-default-fg"')
        y0d_fn = "y0d"
        if y0d_idx != -1:
            m_y0d = re.search(r'function ([A-Za-z0-9_$]+)\(', content[max(0, y0d_idx - 350):y0d_idx])
            if m_y0d:
                y0d_fn = m_y0d.group(1)

        kzc_idx = content.find("customThemeSeedsProvider")
        ic_fn, ni_var = "ic", "ni"
        if kzc_idx != -1:
            m_ic = re.search(r'([A-Za-z0-9_$]+)\(([A-Za-z0-9_$]+),c\)', content[kzc_idx:kzc_idx + 350])
            if m_ic:
                ic_fn, ni_var = m_ic.group(1), m_ic.group(2)

        dm_row_m = re.search(
            r'([A-Za-z0-9_$]+)\.createElement\(([A-Za-z0-9_$]+),\{label:"Desktop Mode",description:"Use desktop viewport and user agent for the workspace",rightElement:\1\.createElement\(([A-Za-z0-9_$]+),\{checked:isDesktop,onCheckedChange:onDesktopToggle\}\)\}\)',
            content[max(0, dm_idx - 100):dm_idx + 350],
        )
        m_izc = re.search(r'([A-Za-z0-9_$]+)=izc\(\)', q_head)
        m_gvar = re.search(r'([A-Za-z0-9_$]+)=\(0,[A-Za-z0-9_$]+\.useMemo\)\(\(\)=>[A-Za-z0-9_$]+\.find', q_head)
        m_dark = re.search(r'([A-Za-z0-9_$]+)=D0\("dark"\),([A-Za-z0-9_$]+)=kzc\("dark"\)', q_head)
        m_stor = re.search(r'([A-Za-z0-9_$]+)=wd\(\)\?\.core\.storageService', q_head)
        odt_idx = q_head.find("var onDesktopToggle=")
        ret_word_idx = q_head.find("return ", odt_idx) if odt_idx != -1 else -1

        if dm_row_m and m_izc and m_gvar and m_dark and m_stor and ret_word_idx != -1:
            react_id = dm_row_m.group(1)
            item_comp = dm_row_m.group(2)
            switch_comp = dm_row_m.group(3)
            d_var = m_izc.group(1)
            g_var = m_gvar.group(1)
            z_var = m_dark.group(1)
            a_var = m_dark.group(2)
            c_var = m_stor.group(1)

            abs_ret = q_start + ret_word_idx
            hlw_hook = (
                f'var isHalloween={g_var}!==2&&({z_var}?.preset==="Halloween"||(!{z_var}?.preset&&String({z_var}?.background||"").toLowerCase()==="#120d1a"));'
                f'var onHalloweenToggle=(0,{react_id}.useCallback)(hlw=>{{try{{'
                f'if(hlw){{if({g_var}===2){d_var}(3);{c_var}?.store?.({f0_fn}("dark"),"Halloween");'
                f'{a_var}({ic_fn}({ni_var},{{background:"#120D1A",foregroundOverride:"#F4EDE4",primary:"#FF7518",primaryForegroundOverride:"#120D1A",codeForegroundOverride:"#FFB86C",preset:"Halloween"}}));'
                f'{y0d_fn}("dark","Halloween");window.localStorage?.setItem("ag_halloween_theme","1");window.__agThemeSync?.setHalloween?.(!0);}}'
                f'else{{{c_var}?.store?.({f0_fn}("dark"),"Default Dark");{a_var}({ic_fn}({ni_var},{{}}));'
                f'{y0d_fn}("dark","Default Dark");window.localStorage?.removeItem("ag_halloween_theme");window.__agThemeSync?.setHalloween?.(!1);}}'
                f'}}catch(_){{}}}},[{g_var},{d_var},{a_var},{c_var}]);'
            )
            hlw_row = (
                f'{dm_row_m.group(0)},{react_id}.createElement({item_comp},{{'
                f'label:"Halloween Theme",'
                f'description:"Spooky midnight plum & pumpkin orange theme",'
                f'rightElement:{react_id}.createElement({switch_comp},{{checked:isHalloween,onCheckedChange:onHalloweenToggle}})}})'
            )
            # Insert hook at abs_ret (< dm_idx) after replacing row at dm_idx, or replace row cleanly
            content = content.replace(dm_row_m.group(0), hlw_row, 1)
            content = content[:abs_ret] + hlw_hook + content[abs_ret:]
            did_change = True

    if did_change:
        print("[web-patch] Injected Halloween theme preset, tokens, and Settings toggle into main.js")
    return content, did_change

if __name__ == "__main__":
    path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), "main.js")
    if not patch_main(path):
        sys.exit(1)
