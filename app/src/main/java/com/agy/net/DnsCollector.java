package com.agy.net;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.ProxyInfo;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Collects validated active-network DNS servers, search domains, Private DNS status,
 * transport capabilities, and HTTP proxy configuration from {@link ConnectivityManager}.
 */
public final class DnsCollector {

    private static final String TAG = "DnsCollector";
    private static final String DEFAULT_NO_PROXY = "127.0.0.1,localhost,::1,.local";

    public static final class NetworkSnapshot {
        public final String transport;
        public final boolean connected;
        public final boolean validated;
        public final boolean metered;
        public final boolean captivePortal;
        public final boolean privateDnsActive;
        public final String privateDnsServer;
        public final List<String> dnsServers;
        public final boolean usingFallbackDns;
        public final String domains;
        public final String proxyHost;
        public final int proxyPort;
        public final String[] proxyExclusions;
        public final String pacUrl;

        NetworkSnapshot(
                String transport,
                boolean connected,
                boolean validated,
                boolean metered,
                boolean captivePortal,
                boolean privateDnsActive,
                String privateDnsServer,
                List<String> dnsServers,
                boolean usingFallbackDns,
                String domains,
                String proxyHost,
                int proxyPort,
                String[] proxyExclusions,
                String pacUrl) {
            this.transport = transport;
            this.connected = connected;
            this.validated = validated;
            this.metered = metered;
            this.captivePortal = captivePortal;
            this.privateDnsActive = privateDnsActive;
            this.privateDnsServer = privateDnsServer;
            this.dnsServers = Collections.unmodifiableList(dnsServers);
            this.usingFallbackDns = usingFallbackDns;
            this.domains = domains;
            this.proxyHost = proxyHost;
            this.proxyPort = proxyPort;
            this.proxyExclusions = proxyExclusions != null ? proxyExclusions : new String[0];
            this.pacUrl = pacUrl;
        }

        public String httpProxyUrl() {
            if (proxyHost == null || proxyHost.isEmpty() || proxyPort <= 0 || proxyPort > 65535) {
                return "";
            }
            String formattedHost = (proxyHost.indexOf(':') >= 0 && !proxyHost.startsWith("["))
                    ? "[" + proxyHost + "]"
                    : proxyHost;
            return "http://" + formattedHost + ":" + proxyPort;
        }

        public String effectiveNoProxy() {
            Set<String> items = new LinkedHashSet<>();
            for (String base : DEFAULT_NO_PROXY.split(",")) {
                items.add(base);
            }
            if (proxyExclusions != null) {
                for (String raw : proxyExclusions) {
                    String clean = sanitizeToken(raw);
                    if (!clean.isEmpty()) {
                        items.add(clean);
                    }
                }
            }
            StringBuilder sb = new StringBuilder();
            for (String item : items) {
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(item);
            }
            return sb.toString();
        }

        /** Deterministic fingerprint of resolver + proxy config fields that require file sync. */
        public String configSignature() {
            StringBuilder sb = new StringBuilder();
            sb.append("dns=");
            for (int i = 0; i < dnsServers.size(); i++) {
                if (i > 0) sb.append(',');
                sb.append(dnsServers.get(i));
            }
            sb.append("|fb=").append(usingFallbackDns);
            sb.append("|dom=").append(domains);
            sb.append("|pdns=").append(privateDnsActive).append(':').append(privateDnsServer);
            sb.append("|proxy=").append(httpProxyUrl());
            sb.append("|noproxy=").append(effectiveNoProxy());
            sb.append("|pac=").append(pacUrl);
            return sb.toString();
        }
    }

    private DnsCollector() {
    }

    public static List<String> collectDnsServers(Context context) {
        return collectSnapshot(context).dnsServers;
    }

    public static NetworkSnapshot collectSnapshot(Context context) {
        List<String> ipv4 = new ArrayList<>();
        List<String> ipv6 = new ArrayList<>();
        String transport = "offline";
        boolean connected = false;
        boolean validated = false;
        boolean metered = false;
        boolean captivePortal = false;
        boolean privateDnsActive = false;
        String privateDnsServer = "";
        String domains = "";
        String proxyHost = "";
        int proxyPort = -1;
        String[] proxyExclusions = new String[0];
        String pacUrl = "";

        try {
            ConnectivityManager cm =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                Network active = cm.getActiveNetwork();
                LinkProperties activeLink = active != null ? cm.getLinkProperties(active) : null;
                NetworkCapabilities activeCaps = active != null ? cm.getNetworkCapabilities(active) : null;

                if (active != null && activeCaps != null) {
                    connected = activeCaps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
                    validated = activeCaps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
                    metered = !activeCaps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
                    captivePortal = activeCaps.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL);
                    transport = classifyTransport(activeCaps, connected);
                }

                if (activeLink != null) {
                    addDns(ipv4, ipv6, activeLink);
                    domains = sanitizeSearchDomains(activeLink.getDomains());
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        privateDnsActive = activeLink.isPrivateDnsActive();
                        String server = activeLink.getPrivateDnsServerName();
                        privateDnsServer = server != null ? sanitizeToken(server) : "";
                    }
                    ProxyInfo linkProxy = activeLink.getHttpProxy();
                    if (linkProxy != null) {
                        proxyHost = sanitizeToken(linkProxy.getHost());
                        proxyPort = linkProxy.getPort();
                        proxyExclusions = linkProxy.getExclusionList();
                        Uri pac = linkProxy.getPacFileUrl();
                        if (pac != null && !Uri.EMPTY.equals(pac)) {
                            pacUrl = sanitizeToken(pac.toString());
                        }
                    }
                }

                // Fallback to system default proxy if LinkProperties had none
                if ((proxyHost == null || proxyHost.isEmpty()) && pacUrl.isEmpty()) {
                    ProxyInfo defProxy = cm.getDefaultProxy();
                    if (defProxy != null) {
                        proxyHost = sanitizeToken(defProxy.getHost());
                        proxyPort = defProxy.getPort();
                        proxyExclusions = defProxy.getExclusionList();
                        Uri pac = defProxy.getPacFileUrl();
                        if (pac != null && !Uri.EMPTY.equals(pac)) {
                            pacUrl = sanitizeToken(pac.toString());
                        }
                    }
                }

                // Only inspect secondary networks if the active default network had zero DNS entries.
                // Never mix inactive interface DNS with an already populated active network.
                if (ipv4.isEmpty() && ipv6.isEmpty()) {
                    for (Network network : cm.getAllNetworks()) {
                        if (network == null || network.equals(active)) {
                            continue;
                        }
                        NetworkCapabilities caps = cm.getNetworkCapabilities(network);
                        if (caps == null
                                || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                                || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
                            continue;
                        }
                        addDns(ipv4, ipv6, cm.getLinkProperties(network));
                        if (!ipv4.isEmpty() || !ipv6.isEmpty()) {
                            break;
                        }
                    }
                }
            }
        } catch (SecurityException e) {
            Log.w(TAG, "ACCESS_NETWORK_STATE missing; using fallback DNS", e);
        } catch (Exception e) {
            Log.w(TAG, "DNS/network discovery failed", e);
        }

        List<String> servers = new ArrayList<>(ipv4.size() + ipv6.size() + 3);
        servers.addAll(ipv4);
        servers.addAll(ipv6);
        boolean usingFallback = servers.isEmpty();
        if (usingFallback) {
            servers.add("1.1.1.1");
            servers.add("8.8.8.8");
            servers.add("9.9.9.9");
        }

        return new NetworkSnapshot(
                transport,
                connected,
                validated,
                metered,
                captivePortal,
                privateDnsActive,
                privateDnsServer,
                servers,
                usingFallback,
                domains,
                proxyHost == null ? "" : proxyHost,
                proxyPort,
                proxyExclusions,
                pacUrl);
    }

    private static String classifyTransport(NetworkCapabilities caps, boolean connected) {
        if (!connected) {
            return "offline";
        }
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
            return "vpn";
        }
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            return "wifi";
        }
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            return "ethernet";
        }
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            return "cellular";
        }
        return "other";
    }

    private static void addDns(List<String> ipv4, List<String> ipv6, LinkProperties link) {
        if (link == null) {
            return;
        }
        for (InetAddress addr : link.getDnsServers()) {
            if (addr == null || addr.isAnyLocalAddress() || addr.isLoopbackAddress() || addr.isLinkLocalAddress()) {
                continue;
            }
            String ip = addr.getHostAddress();
            if (ip == null || ip.isEmpty()) {
                continue;
            }
            int pct = ip.indexOf('%');
            if (pct >= 0) {
                ip = ip.substring(0, pct);
            }
            if (ip.isEmpty()) {
                continue;
            }
            if (addr instanceof Inet4Address) {
                if (!ipv4.contains(ip)) {
                    ipv4.add(ip);
                }
            } else if (addr instanceof Inet6Address) {
                if (!ipv6.contains(ip)) {
                    ipv6.add(ip);
                }
            }
        }
    }

    static String sanitizeSearchDomains(String rawDomains) {
        if (rawDomains == null || rawDomains.trim().isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String part : rawDomains.trim().split("[,\\s]+")) {
            String tok = sanitizeToken(part);
            if (!tok.isEmpty() && sb.length() + tok.length() < 240) {
                if (sb.length() > 0) {
                    sb.append(' ');
                }
                sb.append(tok);
            }
        }
        return sb.toString();
    }

    static String sanitizeToken(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(trimmed.length());
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '.' || c == '-' || c == '_' || c == ':'
                    || c == '*' || c == '/' || c == '[' || c == ']';
            if (ok) {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
