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

    content, ssh_changed = patch_ssh_host_toggle(content)
    changed = changed or ssh_changed

    content, shz_changed = patch_shizuku_plus_settings_row(content)
    changed = changed or shz_changed

    content, ssh_chooser_changed = patch_ssh_project_choosers(content)
    changed = changed or ssh_chooser_changed

    content, effort_slider_changed = patch_effort_slider(content)
    changed = changed or effort_slider_changed

    content, ctx_bar_changed = patch_composer_ask_anything_and_context(content)
    changed = changed or ctx_bar_changed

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


def patch_ssh_host_toggle(content):
    if "SSH Host (sshd)" in content or "__agSshHostRow" in content:
        print("[web-patch] SSH Host (sshd) toggle already present in main.js")
        return content, False

    row_pat = re.compile(
        r'([A-Za-z0-9_$]+)\.createElement\(([A-Za-z0-9_$]+),\{label:"(?:Halloween Theme|Desktop Mode)",description:"[^"]+",rightElement:\1\.createElement\(([A-Za-z0-9_$]+),\{checked:[^}]+\}\)\}\)'
    )
    anchor_m = None
    for needle in ('label:"Halloween Theme"', 'label:"Desktop Mode"'):
        idx = content.find(needle)
        if idx != -1:
            w_start = max(0, idx - 120)
            w_end = min(len(content), idx + 450)
            m = row_pat.search(content[w_start:w_end])
            if m:
                anchor_m = m
                break

    if not anchor_m:
        print("[web-patch] SSH Host anchor row not matched in main.js", file=sys.stderr)
        return content, False

    react_id = anchor_m.group(1)
    item_comp = anchor_m.group(2)
    switch_comp = anchor_m.group(3)

    ssh_comp_expr = (
        f'(window.__agSshHostRow||(window.__agSshHostRow=function(){{'
        f'function rd(){{try{{if(!window.Android||typeof window.Android.getSshHostStatus!=="function")return null;'
        f'var tok=(window.__APP_CONFIG__&&window.__APP_CONFIG__.blobBridgeToken)||"";'
        f'var raw=window.Android.getSshHostStatus(tok);return raw?JSON.parse(raw):null}}catch(_){{return null}}}}'
        f'var _e=(0,{react_id}.useState)(function(){{try{{return window.Android&&typeof window.Android.isSshHostEnabled==="function"?!!window.Android.isSshHostEnabled():!0}}catch(_){{return !0}}}}),'
        f'en=_e[0],setEn=_e[1];'
        f'var _s=(0,{react_id}.useState)(rd),st=_s[0],setSt=_s[1];'
        f'(0,{react_id}.useEffect)(function(){{var x=rd();if(x){{setSt(x);if(typeof x.enabled==="boolean")setEn(x.enabled);}}}},[en]);'
        f'var desc=st?'
        f'(st.running?("Running"+(st.pid?" · PID "+st.pid:"")):(st.installed===!1?"Waiting for openssh install":(en?"Starting...":"Stopped")))'
        f'+" · "+((st.ips&&st.ips.length)?(st.user+"@"+st.ips[0]+":"+st.port):(st.adb_command||("port "+st.port)))'
        f'+(st.initial_password?" · Init pass: "+st.initial_password:"")'
        f':(en?"OpenSSH host enabled (port 8022)":"Enable native OpenSSH server (sshd) on port 8022");'
        f'return {react_id}.createElement({item_comp},{{label:"SSH Host (sshd)",description:desc,'
        f'rightElement:{react_id}.createElement({switch_comp},{{checked:en,onCheckedChange:function(v){{'
        f'var nxt=!!v;setEn(nxt);try{{if(window.Android&&typeof window.Android.setSshHostEnabled==="function"){{'
        f'var tok=(window.__APP_CONFIG__&&window.__APP_CONFIG__.blobBridgeToken)||"";'
        f'var raw=window.Android.setSshHostEnabled(tok,nxt);'
        f'if(raw){{var p=JSON.parse(raw);setSt(p);if(typeof p.enabled==="boolean")setEn(p.enabled);}}'
        f'}}}}catch(_){{}}}}}})}})'
        f'}}))'
    )

    replacement = f'{anchor_m.group(0)},{react_id}.createElement({ssh_comp_expr},null)'
    content = content.replace(anchor_m.group(0), replacement, 1)
    print(f"[web-patch] Injected SSH Host (sshd) toggle into main.js (item={item_comp}, switch={switch_comp})")
    return content, True


def patch_shizuku_plus_settings_row(content):
    if "Shizuku+ API Integration" in content or "__agShizukuSettingsRow" in content:
        print("[web-patch] Shizuku+ API Integration row already present in main.js")
        return content, False

    row_pat = re.compile(
        r'([A-Za-z0-9_$]+)\.createElement\(([A-Za-z0-9_$]+),\{label:"(?:Halloween Theme|Desktop Mode)",description:"[^"]+",rightElement:\1\.createElement\(([A-Za-z0-9_$]+),\{checked:[^}]+\}\)\}\)'
    )
    anchor_m = None
    for needle in ('label:"Desktop Mode"', 'label:"Halloween Theme"'):
        idx = content.find(needle)
        if idx != -1:
            w_start = max(0, idx - 120)
            w_end = min(len(content), idx + 450)
            m = row_pat.search(content[w_start:w_end])
            if m:
                anchor_m = m
                break

    if not anchor_m:
        print("[web-patch] Shizuku+ Settings row anchor not matched in main.js", file=sys.stderr)
        return content, False

    react_id = anchor_m.group(1)
    item_comp = anchor_m.group(2)

    shz_comp_expr = (
        f'(window.__agShizukuSettingsRow||(window.__agShizukuSettingsRow=function(){{'
        f'function rd(){{try{{return window.__agShizukuPlus&&typeof window.__agShizukuPlus.getStatus==="function"?window.__agShizukuPlus.getStatus():null}}catch(_){{return null}}}}'
        f'var _s=(0,{react_id}.useState)(rd),st=_s[0],setSt=_s[1];'
        f'(0,{react_id}.useEffect)(function(){{'
        f'var onUp=function(ev){{setSt(ev&&ev.detail?ev.detail:rd())}};'
        f'window.addEventListener("ag-shizuku-status-updated",onUp);'
        f'return function(){{window.removeEventListener("ag-shizuku-status-updated",onUp)}}'
        f'}},[]);'
        f'var desc=window.__agShizukuPlus&&typeof window.__agShizukuPlus.formatSummary==="function"'
        f'?window.__agShizukuPlus.formatSummary(st)'
        f':"Manage Shizuku+ Binder permissions, Plus API scopes, and diagnostics";'
        f'return {react_id}.createElement({item_comp},{{label:"Shizuku+ API Integration",description:desc,'
        f'rightElement:{react_id}.createElement("button",{{type:"button",style:{{padding:"5px 11px",borderRadius:"8px",border:"1px solid var(--border,rgba(255,255,255,.18))",background:"var(--secondary,rgba(255,255,255,.08))",color:"inherit",fontSize:"12px",fontWeight:"500",cursor:"pointer"}},'
        f'onClick:function(){{try{{window.__agShizukuPlus&&window.__agShizukuPlus.openModal()}}catch(_){{}}}}}},"Configure")}})'
        f'}}))'
    )

    replacement = f'{anchor_m.group(0)},{react_id}.createElement({shz_comp_expr},null)'
    content = content.replace(anchor_m.group(0), replacement, 1)
    print(f"[web-patch] Injected Shizuku+ API Integration row into main.js (item={item_comp})")
    return content, True


def patch_ssh_project_choosers(content):
    if "__agOpenLocalFolderProject" in content and "sshRemoteFeature:{feature:(typeof window" in content:
        print("[web-patch] SSH project choosers already patched in main.js")
        return content, False

    did_change = False

    # 1. Enable sshRemoteFeature whenever window.sshRemote is present (not Electron-only)
    feat_idx = content.find("sshRemoteFeature:{feature:null,applyAll:[")
    if feat_idx != -1:
        w = content[feat_idx:min(len(content), feat_idx + 320)]
        feat_m = re.search(
            r'sshRemoteFeature:\{feature:null,applyAll:\[\{runtimeGating:\{host:\[[A-Za-z0-9_$.]+\],\s*customFlag:[^}]+\},feature:([A-Za-z0-9_$]+)\.sshRemoteFeature\?\?null\}\]\}' ,
            w,
        )
        if feat_m:
            repl = f'sshRemoteFeature:{{feature:(typeof window!=="undefined"&&window.sshRemote)||{feat_m.group(1)}.sshRemoteFeature||null}}'
            content = content[:feat_idx + feat_m.start()] + repl + content[feat_idx + feat_m.end():]
            did_change = True

    # 2. Label local environment "Local Computer" in yfd selector on Android
    yfd_needle = '.name??"This Computer"'
    if yfd_needle in content:
        content = content.replace(
            yfd_needle,
            '.name??((typeof window!=="undefined"&&window.Android)?"Local Computer":"This Computer")',
            1,
        )
        did_change = True

    # 3. Label New Project entry as "Local Computer" in sidebar/dropdown menus when SSH Host is also enabled
    ffd_idx = content.find('label:"New Project",tooltipText:"Select a folder."')
    if ffd_idx != -1:
        w_start = max(0, ffd_idx - 100)
        w_end = min(len(content), ffd_idx + 220)
        ffd_m = re.search(
            r'([A-Za-z0-9_$]+)=>\(\{label:"New Project",tooltipText:"Select a folder\.",disabled:!1,icon:([A-Za-z0-9_$]+),onClick:\1\.handleStartOsFolderPicker,type:"NEW_PROJECT"\}\)',
            content[w_start:w_end],
        )
        if ffd_m:
            pvar, icon_var = ffd_m.group(1), ffd_m.group(2)
            repl = (
                f'{pvar}=>({{label:(typeof window!=="undefined"&&window.Android&&{pvar}.handleStartSshHostProject)?"Local Computer":"New Project",'
                f'tooltipText:(typeof window!=="undefined"&&window.Android&&{pvar}.handleStartSshHostProject)?"Open a folder on this device.":"Select a folder.",'
                f'disabled:!1,icon:{icon_var},onClick:{pvar}.handleStartOsFolderPicker,type:"NEW_PROJECT"}})'
            )
            content = content[:w_start + ffd_m.start()] + repl + content[w_start + ffd_m.end():]
            did_change = True

    # 4. Expose add-folder opener hook (Guc) so synced SSH workspaces open cleanly as projects
    pos = 0
    while True:
        add_idx = content.find('id==="add-folder"', pos)
        if add_idx == -1:
            break
        w_start = max(0, add_idx - 180)
        w_end = min(len(content), add_idx + 900)
        win = content[w_start:w_end]
        if "duplicateWarning" in win:
            guc_m = re.search(
                r'(var\s+[A-Za-z0-9_$]+=\(\)=>\{[^;]*;)return(\(0,[A-Za-z0-9_$]+\.useCallback\)\(async\(\)=>\{.*?\},\[[^\]]+\]\))(\};(?:function\s+[A-Za-z0-9_$]+\(|var\s+[A-Za-z0-9_$]+=))',
                win,
                re.DOTALL,
            )
            if guc_m:
                repl = (
                    f'{guc_m.group(1)}var __agCb={guc_m.group(2)};'
                    f'if(typeof window!=="undefined")window.__agOpenLocalFolderProject=__agCb;'
                    f'return __agCb{guc_m.group(3)}'
                )
                content = content[:w_start + guc_m.start()] + repl + content[w_start + guc_m.end():]
                did_change = True
                break
        pos = add_idx + 10

    # 5. Show SSH Host alongside Local Computer inside Select Project dropdown (bgd)
    np_idx = content.find('("newProject")')
    sfd_name = None
    if np_idx != -1:
        w = content[max(0, np_idx - 200):min(len(content), np_idx + 80)]
        sfd_m = re.search(
            r'function ([A-Za-z0-9_$]+)\(\)\{var [A-Za-z0-9_$]+=[A-Za-z0-9_$]+\([A-Za-z0-9_$]+\(\)\)!==null,[A-Za-z0-9_$]+=[A-Za-z0-9_$]+\(\);return\(0,[A-Za-z0-9_$]+\.useMemo\)\(\(\)=>[A-Za-z0-9_$]+\?\(\)=>\{[A-Za-z0-9_$]+\([A-Za-z0-9_$]+\("newProject"\)\)\}:void 0,\[[A-Za-z0-9_$]+,[A-Za-z0-9_$]+\]\)\}',
            w,
        )
        if sfd_m:
            sfd_name = sfd_m.group(1)

    ssh_void_idx = content.find("handleStartSshHostProject:void 0")
    if sfd_name and ssh_void_idx != -1:
        bgd_start = content.rfind("function ", max(0, ssh_void_idx - 5000), ssh_void_idx)
        bgd_end = min(len(content), ssh_void_idx + 400)
        if bgd_start != -1:
            bgd_slice = content[bgd_start:bgd_end]
            head_m = re.search(r'^function ([A-Za-z0-9_$]+)\([^)]*\)\{', bgd_slice)
            close_m = re.search(
                r'\([A-Za-z0-9_$]+\(!0\)\);[A-Za-z0-9_$]+\([A-Za-z0-9_$]+\(!1\)\);([A-Za-z0-9_$]+)\(!1\)',
                bgd_slice,
            )
            if head_m and close_m:
                close_fn = close_m.group(1)
                bgd_patched = bgd_slice.replace(
                    head_m.group(0),
                    f'{head_m.group(0)}var __agSshStart={sfd_name}();',
                    1,
                )
                bgd_patched = bgd_patched.replace(
                    "handleStartSshHostProject:void 0",
                    f'handleStartSshHostProject:__agSshStart?()=>{{__agSshStart();{close_fn}(!1)}}:void 0',
                    1,
                )
                bgd_patched = re.sub(
                    r'(\breturn\s+[A-Za-z0-9_$]+\?[A-Za-z0-9_$]+\.filter\([^)]+\):[A-Za-z0-9_$]+\},\[[A-Za-z0-9_$,]+)\]',
                    r'\1,__agSshStart]',
                    bgd_patched,
                    count=1,
                )
                bgd_patched = re.sub(
                    r'([A-Za-z0-9_$]+)\.type!=="MAGIC_WORKSPACE"&&\1\.type!=="SSH_HOST"',
                    r'\1.type!=="MAGIC_WORKSPACE"',
                    bgd_patched,
                    count=1,
                )
                content = content[:bgd_start] + bgd_patched + content[bgd_end:]
                did_change = True

    if did_change:
        print("[web-patch] Enabled SSH Host + Local Computer across project choosers in main.js")
    else:
        print("[web-patch] SSH project chooser anchors not matched in main.js", file=sys.stderr)
    return content, did_change


def _find_matching_paren(text, open_idx):
    """Return index of matching ')' for text[open_idx] == '(', handling strings cleanly."""
    depth = 0
    in_str = None
    escaped = False
    n = len(text)
    i = open_idx
    while i < n:
        ch = text[i]
        if in_str is not None:
            if escaped:
                escaped = False
            elif ch == "\\":
                escaped = True
            elif ch == in_str:
                in_str = None
        else:
            if ch in ("'", '"', "`"):
                in_str = ch
            elif ch == "(":
                depth += 1
            elif ch == ")":
                depth -= 1
                if depth == 0:
                    return i
        i += 1
    return -1


def patch_effort_slider(content):
    if "__agEffortSliderComp" in content:
        print("[web-patch] Effort slider already patched in main.js")
        return content, False

    hdr_idx = content.find('"model-selector-effort-header"')
    if hdr_idx == -1:
        print("[web-patch] model-selector-effort-header not found in main.js", file=sys.stderr)
        return content, False

    w_start = max(0, hdr_idx - 220)
    w_end = min(len(content), hdr_idx + 1800)
    win = content[w_start:w_end]

    eq_m = re.search(
        r'([A-Za-z0-9_$]+)\.createElement\(([A-Za-z0-9_$]+),\{side:"right",align:"start",className:"min-w-40"\},',
        win,
    )
    if not eq_m:
        print("[web-patch] Effort submenu container pattern not matched in main.js", file=sys.stderr)
        return content, False

    react_id = eq_m.group(1)
    eq_call_open = w_start + eq_m.start() + len(react_id) + len(".createElement")
    eq_close = _find_matching_paren(content, eq_call_open)
    if eq_close == -1:
        print("[web-patch] Failed to balance effort submenu parens in main.js", file=sys.stderr)
        return content, False

    children_start = w_start + eq_m.end()
    orig_children = content[children_start:eq_close]

    tt_m = re.search(
        r'\b' + re.escape(react_id) + r'\.createElement\(([A-Za-z0-9_$]+),\{id:([A-Za-z0-9_$]+),place:"top",',
        orig_children,
    )
    hq_m = re.search(
        r'\b' + re.escape(react_id) + r'\.createElement\([A-Za-z0-9_$]+,\{value:([A-Za-z0-9_$]+),onValueChange:([A-Za-z0-9_$]+)=>\s*\{\(\2=([A-Za-z0-9_$]+)\.byEffort\.get\(\2\)\)&&([A-Za-z0-9_$]+)\(\2\)\}\},([A-Za-z0-9_$]+)\.map\(\2=>'
        + re.escape(react_id) + r'\.createElement\([A-Za-z0-9_$]+,\{key:\2,value:\2\},'
        + re.escape(react_id) + r'\.createElement\("span",\{"data-testid":"model-selector-effort-option","data-effort":\2\},([A-Za-z0-9_$]+)\(\2,([A-Za-z0-9_$]+),\3\.byEffort\.get\(\2\)\?\?([A-Za-z0-9_$]+)\)\)\)\)\)',
        orig_children,
    )
    ctx_opt_m = re.search(r'([A-Za-z0-9_$]+&&[A-Za-z0-9_$]+&&[A-Za-z0-9_$]+\([A-Za-z0-9_$]+\.map\([^)]+\)\))\?', orig_children)

    if not (tt_m and hq_m):
        print("[web-patch] Effort slider child hooks not matched in main.js", file=sys.stderr)
        return content, False

    tooltip_comp, info_id = tt_m.group(1), tt_m.group(2)
    cur_eff, iter_var, v_var, sel_fn, efforts_arr, fmt_fn, idx_var, fallback_opt = (
        hq_m.group(1), hq_m.group(2), hq_m.group(3), hq_m.group(4),
        hq_m.group(5), hq_m.group(6), hq_m.group(7), hq_m.group(8),
    )
    ctx_guard = f"!({ctx_opt_m.group(1)})" if ctx_opt_m else "!0"

    slider_expr = (
        f'(typeof window!=="undefined"&&window.__agEffortSliderComp&&{ctx_guard})?'
        f'{react_id}.createElement(window.__agEffortSliderComp,{{React:{react_id},efforts:{efforts_arr},'
        f'currentEffort:{cur_eff},labels:{efforts_arr}.map({iter_var}=>{fmt_fn}({iter_var},{idx_var},{v_var}.byEffort.get({iter_var})??{fallback_opt})),'
        f'infoId:{info_id},TooltipComp:{tooltip_comp},'
        f'onSelectEffort:{iter_var}=>{{var __agOpt={v_var}.byEffort.get({iter_var});__agOpt&&{sel_fn}(__agOpt)}}}}):'
        f'{react_id}.createElement({react_id}.Fragment,null,{orig_children})'
    )

    eq_open_call = content[w_start + eq_m.start():children_start]
    new_eq_open = eq_open_call.replace(
        'className:"min-w-40"',
        'className:(typeof window!=="undefined"&&window.__agEffortSliderComp?"min-w-[244px]":"min-w-40")',
        1,
    )
    content = content[:w_start + eq_m.start()] + new_eq_open + slider_expr + content[eq_close:]
    print("[web-patch] Injected Effort Slider into model selector submenu in main.js")
    return content, True


def patch_composer_ask_anything_and_context(content):
    did_change = False

    # 1. Simplify placeholder helper Kmd -> "Ask anything"
    kmd_idx = content.find('||"Ask anything, @ to mention"')
    if kmd_idx != -1:
        kmd_start = content.rfind("function ", max(0, kmd_idx - 200), kmd_idx)
        kmd_end = min(len(content), kmd_idx + 120)
        if kmd_start != -1:
            kmd_win = content[kmd_start:kmd_end]
            kmd_m = re.match(
                r'function ([A-Za-z0-9_$]+)\(\{isSubagent:([A-Za-z0-9_$]+),activeAgentScript:([A-Za-z0-9_$]+),supportsWorkflows:([A-Za-z0-9_$]+)\}\)\{return \2\?"Message subagent, @ to mention"\+\(\4\?", / for actions":""\):\3\?\.inputPlaceholder\|\|"Ask anything, @ to mention"\+\(\4\?", / for actions":""\)\}',
                kmd_win,
            )
            if kmd_m:
                repl = (
                    f'function {kmd_m.group(1)}({{isSubagent:{kmd_m.group(2)},activeAgentScript:{kmd_m.group(3)}}}){{'
                    f'return {kmd_m.group(2)}?"Message subagent":{kmd_m.group(3)}?.inputPlaceholder||"Ask anything"}}'
                )
                content = content[:kmd_start] + repl + content[kmd_start + len(kmd_m.group(0)):]
                did_change = True
                print("[web-patch] Simplified composer placeholder to Ask anything in main.js")

    if "__agContextRingComp" in content and "__agContextHeatMapComp" in content:
        print("[web-patch] Composer context ring & heat map already patched in main.js")
        return content, did_change

    # 2. Wire context ring + inline heat map into Pmd (AgentInputBox)
    atb_idx = content.find('outerId:"antigravity.agentSidePanelInputBox"')
    if atb_idx == -1:
        print("[web-patch] AgentInputBox card anchor not found in main.js", file=sys.stderr)
        return content, did_change

    pmd_search_start = max(0, atb_idx - 16000)
    pmd_head_m = None
    for m in re.finditer(r'([A-Za-z0-9_$]+)=\(0,([A-Za-z0-9_$]+)\.forwardRef\)\(\(\{([^)]{200,2000})\},[A-Za-z0-9_$]+\)=>', content[pmd_search_start:atb_idx]):
        if "contextUsageIndicator" in m.group(3) and "cascadeId" in m.group(3):
            pmd_head_m = m

    if not pmd_head_m:
        print("[web-patch] AgentInputBox signature not matched in main.js", file=sys.stderr)
        return content, did_change

    react_id = pmd_head_m.group(2)
    params = pmd_head_m.group(3)
    cid_m = re.search(r'\bcascadeId:([A-Za-z0-9_$]+)', params)
    run_m = re.search(r'\bisRunning:([A-Za-z0-9_$]+)', params)
    if not (cid_m and run_m):
        print("[web-patch] AgentInputBox cascadeId/isRunning params not found", file=sys.stderr)
        return content, did_change

    cid_var, run_var = cid_m.group(1), run_m.group(1)
    pmd_body_start = pmd_search_start + pmd_head_m.end()
    pmd_slice = content[pmd_body_start:atb_idx]

    hb_m = re.search(
        r'(\[[A-Za-z0-9_$]+,[A-Za-z0-9_$]+\]=\(0,' + re.escape(react_id) + r'\.useState\)\(\[\]\),)',
        pmd_slice,
    )
    if not hb_m:
        print("[web-patch] AgentInputBox state hook insertion point not found", file=sys.stderr)
        return content, did_change

    state_ins_pos = pmd_body_start + hb_m.end()
    state_hook_code = f'[__agCtxOpen,__agSetCtxOpen]=(0,{react_id}.useState)(!1),'
    content = content[:state_ins_pos] + state_hook_code + content[state_ins_pos:]

    # Re-locate Atb and editor wrapper after insertion
    atb_idx = content.find('outerId:"antigravity.agentSidePanelInputBox"', state_ins_pos)
    ozb_win_end = min(len(content), atb_idx + 2800)
    ozb_m = re.search(
        re.escape(react_id) + r'\.createElement\("div",\{className:"w-full rounded-lg transition-all duration-10"\},\s*' + re.escape(react_id) + r'\.createElement\([A-Za-z0-9_$]+,\s*\{\s*placeholder:',
        content[atb_idx:ozb_win_end],
    )
    if not ozb_m:
        print("[web-patch] Composer editor wrapper not matched in main.js", file=sys.stderr)
        return content, did_change

    div_abs = atb_idx + ozb_m.start()
    div_paren_open = div_abs + len(react_id) + len(".createElement")
    div_paren_close = _find_matching_paren(content, div_paren_open)
    if div_paren_close == -1:
        print("[web-patch] Failed to balance composer editor wrapper parens", file=sys.stderr)
        return content, did_change

    orig_div = content[div_abs:div_paren_close + 1]
    inner_div = orig_div.replace('className:"w-full rounded-lg transition-all duration-10"', 'className:"flex-1 min-w-0 rounded-lg transition-all duration-10"', 1)
    wrapped = (
        f'{react_id}.createElement({react_id}.Fragment,null,'
        f'typeof window!=="undefined"&&window.__agContextHeatMapComp&&{react_id}.createElement(window.__agContextHeatMapComp,{{React:{react_id},cascadeId:{cid_var},isRunning:{run_var},expanded:__agCtxOpen,onClose:()=>__agSetCtxOpen(!1)}}),'
        f'{react_id}.createElement("div",{{className:"ag-ctx-input-row"}},'
        f'{inner_div},'
        f'typeof window!=="undefined"&&window.__agContextRingComp&&{react_id}.createElement(window.__agContextRingComp,{{React:{react_id},cascadeId:{cid_var},isRunning:{run_var},expanded:__agCtxOpen,onToggle:()=>__agSetCtxOpen(__agV=>!__agV)}})'
        f'))'
    )
    content = content[:div_abs] + wrapped + content[div_paren_close + 1:]
    did_change = True
    print("[web-patch] Injected Ask anything context ring & inline heat map into main.js")
    return content, did_change


if __name__ == "__main__":
    path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), "main.js")
    if not patch_main(path):
        sys.exit(1)
