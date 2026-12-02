package com.agy.ui.splash;

import android.webkit.WebView;

/**
 * The authentic Antigravity loading dots (three 3px dots, 2px gap, vertical
 * bounce, 1.6s ease-in-out, delays 0/120/240ms). Colors are pre-resolved for
 * the current mode; no prefers-color-scheme media query (WebView would resolve
 * that from the system scheme and override an in-app choice).
 */
public final class SplashLoadingHtml {

    private SplashLoadingHtml() {
    }

    public static String getLoadingHtml(String foregroundColor, String backgroundColor) {
        if ("#120d1a".equalsIgnoreCase(backgroundColor)) {
            return getHalloweenLoadingHtml(foregroundColor, backgroundColor);
        }
        return "<!DOCTYPE html>\n"
                + "<html>\n"
                + "<head>\n"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n"
                + "<style>\n"
                + "  :root {\n"
                + "    --bg: " + backgroundColor + ";\n"
                + "    --fg: " + foregroundColor + ";\n"
                + "  }\n"
                + "  html, body {\n"
                + "    margin: 0;\n"
                + "    padding: 0;\n"
                + "    height: 100%;\n"
                + "    width: 100%;\n"
                + "    background: var(--bg);\n"
                + "    color: var(--fg);\n"
                + "    display: flex;\n"
                + "    align-items: center;\n"
                + "    justify-content: center;\n"
                + "    overflow: hidden;\n"
                + "    -webkit-user-select: none;\n"
                + "  }\n"
                + "  @keyframes dot-bounce {\n"
                + "    0%, 100% { transform: translateY(0); }\n"
                + "    15% { transform: translateY(-2px); }\n"
                + "    30% { transform: translateY(0); }\n"
                + "  }\n"
                + "  .animate-dot-bounce {\n"
                + "    display: inline-block;\n"
                + "    width: 3px;\n"
                + "    height: 3px;\n"
                + "    border-radius: 50%;\n"
                + "    background-color: currentColor;\n"
                + "    animation: dot-bounce 1.6s ease-in-out infinite;\n"
                + "  }\n"
                + "</style>\n"
                + "</head>\n"
                + "<body>\n"
                + "  <span style=\"display:inline-flex;align-items:center;gap:2px;height:16px;padding:0 4px;opacity:0.5;\" aria-label=\"Loading\">\n"
                + "    <span class=\"animate-dot-bounce\" style=\"animation-delay:0ms;\"></span>\n"
                + "    <span class=\"animate-dot-bounce\" style=\"animation-delay:120ms;\"></span>\n"
                + "    <span class=\"animate-dot-bounce\" style=\"animation-delay:240ms;\"></span>\n"
                + "  </span>\n"
                + "</body>\n"
                + "</html>\n";
    }

    public static void load(WebView splashView, String foregroundColor, String backgroundColor) {
        if (splashView == null) {
            return;
        }
        splashView.loadDataWithBaseURL(null, getLoadingHtml(foregroundColor, backgroundColor),
                "text/html", "utf-8", null);
    }

    private static String getHalloweenLoadingHtml(String foregroundColor, String backgroundColor) {
        return "<!DOCTYPE html>\n"
                + "<html>\n"
                + "<head>\n"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n"
                + "<style>\n"
                + "  :root { --bg: " + backgroundColor + "; --fg: " + foregroundColor + "; }\n"
                + "  html, body {\n"
                + "    margin: 0; padding: 0; height: 100%; width: 100%;\n"
                + "    background: radial-gradient(circle at 50% 44%, rgba(255,117,24,0.16), transparent 58%), var(--bg);\n"
                + "    color: var(--fg); display: flex; flex-direction: column;\n"
                + "    align-items: center; justify-content: center; gap: 14px; overflow: hidden;\n"
                + "    -webkit-user-select: none;\n"
                + "  }\n"
                + "  @keyframes lantern-glow {\n"
                + "    0%, 100% { transform: scale(1); filter: drop-shadow(0 0 10px rgba(255,117,24,0.45)); }\n"
                + "    50% { transform: scale(1.04); filter: drop-shadow(0 0 18px rgba(250,204,21,0.7)); }\n"
                + "  }\n"
                + "  @keyframes dot-bounce {\n"
                + "    0%, 100% { transform: translateY(0); }\n"
                + "    15% { transform: translateY(-3px); }\n"
                + "    30% { transform: translateY(0); }\n"
                + "  }\n"
                + "  .lantern { animation: lantern-glow 2.2s ease-in-out infinite; }\n"
                + "  .dot { display:inline-block; width:5px; height:5px; border-radius:50%; animation: dot-bounce 1.6s ease-in-out infinite; }\n"
                + "</style>\n"
                + "</head>\n"
                + "<body>\n"
                + "  <svg class=\"lantern\" width=\"54\" height=\"54\" viewBox=\"0 0 64 64\" fill=\"none\" aria-label=\"Loading\">\n"
                + "    <path d=\"M30 8 C30 5 35 4 36 8 L35 15 L29 15 Z\" fill=\"#4ade80\"/>\n"
                + "    <ellipse cx=\"32\" cy=\"36\" rx=\"24\" ry=\"20\" fill=\"#ff7518\"/>\n"
                + "    <ellipse cx=\"32\" cy=\"36\" rx=\"15\" ry=\"20\" fill=\"#ff8c38\" fill-opacity=\"0.45\"/>\n"
                + "    <path d=\"M18 30 L26 25 L26 33 Z\" fill=\"#fef08a\"/>\n"
                + "    <path d=\"M46 30 L38 25 L38 33 Z\" fill=\"#fef08a\"/>\n"
                + "    <path d=\"M30 37 L34 37 L32 33 Z\" fill=\"#fef08a\"/>\n"
                + "    <path d=\"M17 42 Q22 48 26 44 L29 48 L32 44 L35 48 L38 44 Q42 48 47 42 Q41 52 32 52 Q23 52 17 42 Z\" fill=\"#fef08a\"/>\n"
                + "  </svg>\n"
                + "  <span style=\"display:inline-flex;align-items:center;gap:6px;height:14px;\">\n"
                + "    <span class=\"dot\" style=\"background:#ff7518;animation-delay:0ms;\"></span>\n"
                + "    <span class=\"dot\" style=\"background:#facc15;animation-delay:140ms;\"></span>\n"
                + "    <span class=\"dot\" style=\"background:#c084fc;animation-delay:280ms;\"></span>\n"
                + "  </span>\n"
                + "</body>\n"
                + "</html>\n";
    }
}
