package com.kyc.core.config;

import com.kyc.core.utils.CommonUtils;
import jakarta.servlet.http.HttpServletRequest;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 *
 * @author 20248
 */
public class CheckBrowser {

    private String Name;
    private String Version;
    private String Platform;

    public String getName() {
        return Name;
    }

    public void setName(String Name) {
        this.Name = Name;
    }

    public String getVersion() {
        return Version;
    }

    public void setVersion(String Version) {
        this.Version = Version;
    }

    public String getPlatform() {
        return Platform;
    }

    public void setPlatform(String Platform) {
        this.Platform = Platform;
    }

    public static CheckBrowser getBrowserInfo(HttpServletRequest request) {
        CheckBrowser info = new CheckBrowser();
        BrowserDetector bd = new BrowserDetector(request);
        bd.detectBrowser();
        bd.detetctPlatform();
        info.setName(bd.name);
        info.setVersion(bd.version);
        info.setPlatform(bd.platform);

        return info;
    }

    private static class BrowserDetector {

        private String user_agent;
        private String name;
        private String version;
        private String platform;
        private Map<String, String> basic_browser;
        private Map<String, String> basicplatform;
        Map.Entry<Object, Object> entry;

        public BrowserDetector(HttpServletRequest request) {
            basic_browser = new HashMap<>();
            basic_browser.put("Trident/7.0", "Internet Explorer 11");
            basic_browser.put("Beamrise", "Beamrise");
            basic_browser.put("Opera", "Opera");
            basic_browser.put("OPR", "Opera");
            basic_browser.put("Shiira", "Shiira");
            basic_browser.put("Chimera", "Chimera");
            basic_browser.put("Phoenix", "Phoenix");
            basic_browser.put("Firebird", "Firebird");
            basic_browser.put("Camino", "Camino");
            basic_browser.put("Netscape", "Netscape");
            basic_browser.put("OmniWeb", "OmniWeb");
            basic_browser.put("Konqueror", "Konqueror");
            basic_browser.put("icab", "iCab");
            basic_browser.put("'Lynx", "Lynx");
            basic_browser.put("Links", "Links");
            basic_browser.put("hotjava", "HotJava");
            basic_browser.put("amaya", "Amaya");
            basic_browser.put("IBrowse", "IBrowse");
            basic_browser.put("iTunes", "iTunes");
            basic_browser.put("Silk", "Silk");
            basic_browser.put("Dillo", "Dillo");
            basic_browser.put("Maxthon", "Maxthon");
            basic_browser.put("Arora", "Arora");
            basic_browser.put("Galeon", "Galeon");
            basic_browser.put("Iceape", "Iceape");
            basic_browser.put("Iceweasel", "Iceweasel");
            basic_browser.put("Midori", "Midori");
            basic_browser.put("QupZilla", "QupZilla");
            basic_browser.put("Namoroka", "Namoroka");
            basic_browser.put("NetSurf", "NetSurf");
            basic_browser.put("BOLT", "BOLT");
            basic_browser.put("EudoraWeb", "EudoraWeb");
            basic_browser.put("shadowfox", "ShadowFox");
            basic_browser.put("Swiftfox", "Swiftfox");
            basic_browser.put("Uzbl", "Uzbl");
            basic_browser.put("UCBrowser", "UCBrowser");
            basic_browser.put("Kindle", "Kindle");
            basic_browser.put("wOSBrowser", "wOSBrowser");
            basic_browser.put("Epiphany", "Epiphany");
            basic_browser.put("SeaMonkey", "SeaMonkey");
            basic_browser.put("Avant Browser", "Avant Browser");
            basic_browser.put("Firefox", "Firefox");
            basic_browser.put("Edg", "Microsoft Edge");
            basic_browser.put("Chrome", "Google Chrome");
            basic_browser.put("MSIE", "Internet Explorer");
            basic_browser.put("Internet Explorer", "Internet Explorer");
            basic_browser.put("Safari", "Safari");
            basic_browser.put("ZoominfoBot", "Zoom Info Bot");
            basic_browser.put("YahooMailProxy;", "Yahoo Mail Proxy");
            basic_browser.put("yacybot", "yacybot");
            basic_browser.put("WordPress/", "WordPress");
            basic_browser.put("WordPress.com", "WhatsApp");
            basic_browser.put("WhatsApp/", "WhatsApp");
            basic_browser.put("Wget/", "Wget");
            basic_browser.put("WebexTeams", "Webex");
            basic_browser.put("VsuSearchSpider/", "VsuSearchSpider");
            basic_browser.put("UptimeRobot/", "UptimeRobot");
            basic_browser.put("Twitterbot/", "Twitter");
            basic_browser.put("Twingly Recon-Klondike/", "Twingly");
            basic_browser.put("Trello", "Trello");
            basic_browser.put("TelegramBot", "Telegram");
            basic_browser.put("Sogou web spider/", "Sogou");
            basic_browser.put("Slackbot-LinkExpanding", "Slack");
            basic_browser.put("SimplePie/", "SimplePie");
            basic_browser.put("SEMrushBot", "SEMrushBot");
            basic_browser.put("Screaming Frog SEO Spider/", "Screaming Frog");
            basic_browser.put("Scrapy/", "Scrapy");
            basic_browser.put("Request-Promise", "Request Promise");
            basic_browser.put("Re-re Studio", "Re-re Studio");
            basic_browser.put("Qwantify/", "Qwantify");
            basic_browser.put("qiUCTD", "qiUCTD");
            basic_browser.put("Python/", "Python");
            basic_browser.put("Python-urllib/", "Python");
            basic_browser.put("python-requests/", "Python");
            basic_browser.put("Photon/", "Photon");
            basic_browser.put("panscient.com", "panscient.com");
            basic_browser.put("PageThing", "PageThing");
            basic_browser.put("Outlook", "Outlook");
            basic_browser.put("okhttp", "okhttp");
            basic_browser.put("Nokia", "Nokia");
            basic_browser.put("NetSystemsResearch", "NetSystemsResearch");
            basic_browser.put("my-browser/", "my-browser");
            basic_browser.put("MixnodeCache", "MixnodeCache");
            basic_browser.put("mio_httpc", "mio_httpc");
            basic_browser.put("Microsoft SkyDriveSync", "Microsoft SkyDriveSync");
            basic_browser.put("Microsoft SettingsSync", "Microsoft Office");
            basic_browser.put("Microsoft Office", "Microsoft Office");
            basic_browser.put("Mediapartners-Google", "Mediapartners-Google");
            basic_browser.put("lua-resty-http", "lua-resty-http");
            basic_browser.put("ltx71", "ltx71");
            basic_browser.put("Java/", "Java");
            basic_browser.put("httpx - Open", "httpx");
            basic_browser.put("https://gdnplus.com", "Global Digital Network");
            basic_browser.put("GuzzleHttp/", "Guzzle HTTP");
            basic_browser.put("Grammarly/", "Grammarly");
            basic_browser.put("sindresorhus", "NodeJS GOT");
            basic_browser.put("Googlebot-Image/", "Google Images");
            basic_browser.put("Google-Ads-Creatives-Assistant", "Google Ads");
            basic_browser.put("Go-http-client/", "Go HTTP Client");
            basic_browser.put("facebookexternalhit/", "Facebook");
            basic_browser.put("expanseinc.com", "expanseinc.com");
            basic_browser.put("DF Bot", "DF Bot");
            basic_browser.put("Dalvik/", "Dalvik");
            basic_browser.put("CyotekWebCopy", "CyotekWebCopy");
            basic_browser.put("curl/", "CURL");
            basic_browser.put("CCBot/", "CCBot");
            basic_browser.put("Boost.Beast", "Boost.Beast");
            basic_browser.put("Bidtellect", "Bidtellect");
            basic_browser.put("Baiduspider+", "Baiduspider+");
            basic_browser.put("axios", "axios");
            basic_browser.put("AwarioSmartBot/", "AwarioSmartBot");
            basic_browser.put("Apple-iPad", "Apple iPad");
            basic_browser.put("AppEngine-Google", "Google AppEngine");
            basic_browser.put("Apache-HttpClient/", "HTTPClient");
            basic_browser.put("Anthill", "Anthill");
            basic_browser.put("AndroidDownloadManager", "Download Manager");
            basic_browser.put("AdsBot-Google", "Google Ads");
            basic_browser.put("Mozilla", "Mozilla");
            basic_browser.put("PetalBot;", "PetalBot Crawler");

            basicplatform = new HashMap<>();
            basicplatform.put("windows", "Windows");
            basicplatform.put("iPad", "iPad");
            basicplatform.put("iPod", "iPod");
            basicplatform.put("iPhone", "iPhone");
            basicplatform.put("mac", "Apple");
            basicplatform.put("Darwin", "Apple");
            basicplatform.put("android", "Android");
            basicplatform.put("Android", "Android");
            basicplatform.put("linux", "Linux");
            basicplatform.put("Nokia", "Nokia");
            basicplatform.put("BlackBerry", "BlackBerry");
            basicplatform.put("FreeBSD", "FreeBSD");
            basicplatform.put("OpenBSD", "OpenBSD");
            basicplatform.put("NetBSD", "NetBSD");
            basicplatform.put("UNIX", "UNIX");
            basicplatform.put("DragonFly", "DragonFlyBSD");
            basicplatform.put("OpenSolaris", "OpenSolaris");
            basicplatform.put("SunOS", "SunOS");
            basicplatform.put("OS/2", "OS/2");
            basicplatform.put("BeOS", "BeOS");
            basicplatform.put("win", "Windows");
            basicplatform.put("Dillo", "Linux");
            basicplatform.put("PalmOS", "PalmOS");
            basicplatform.put("RebelMouse", "RebelMouse");
            basicplatform.put("ZoominfoBot", "Program");
            basicplatform.put("YahooMailProxy", "Program");
            basicplatform.put("yacybot", "Program");
            basicplatform.put("WordPress/", "Program");
            basicplatform.put("WordPress.com", "Program");
            basicplatform.put("WhatsApp/", "Program");
            basicplatform.put("Wget/", "Program");
            basicplatform.put("WebexTeams", "Program");
            basicplatform.put("VsuSearchSpider/", "Program");
            basicplatform.put("UptimeRobot/", "Program");
            basicplatform.put("Twitterbot/", "Program");
            basicplatform.put("Twingly Recon-Klondike/", "Program");
            basicplatform.put("Trello", "Program");
            basicplatform.put("TelegramBot", "Program");
            basicplatform.put("Sogou web spider/", "Program");
            basicplatform.put("Slackbot-LinkExpanding", "Program");
            basicplatform.put("SimplePie/", "Program");
            basicplatform.put("SEMrushBot", "Program");
            basicplatform.put("Screaming Frog SEO Spider/", "Program");
            basicplatform.put("Scrapy/", "Program");
            basicplatform.put("Request-Promise", "Program");
            basicplatform.put("Re-re Studio", "Program");
            basicplatform.put("Qwantify/", "Program");
            basicplatform.put("qiUCTD", "Program");
            basicplatform.put("Python/", "Program");
            basicplatform.put("Python-urllib/", "Program");
            basicplatform.put("python-requests/", "Program");
            basicplatform.put("Photon/", "Program");
            basicplatform.put("panscient.com", "Program");
            basicplatform.put("PageThing", "Program");
            basicplatform.put("Outlook", "Program");
            basicplatform.put("okhttp", "Program");
            basicplatform.put("Nokia", "Nokia");
            basicplatform.put("NetSystemsResearch", "Program");
            basicplatform.put("my-browser/", "Program");
            basicplatform.put("MixnodeCache", "Program");
            basicplatform.put("mio_httpc", "Program");
            basicplatform.put("Microsoft SkyDriveSync", "Program");
            basicplatform.put("Microsoft SettingsSync", "Program");
            basicplatform.put("Microsoft Office", "Program");
            basicplatform.put("Mediapartners-Google", "Program");
            basicplatform.put("lua-resty-http", "Program");
            basicplatform.put("ltx71", "Program");
            basicplatform.put("Java/", "Program");
            basicplatform.put("httpx - Open", "Program");
            basicplatform.put("https://gdnplus.com", "Program");
            basicplatform.put("GuzzleHttp/", "Program");
            basicplatform.put("Grammarly/", "Program");
            basicplatform.put("sindresorhus", "Program");
            basicplatform.put("Googlebot-Image/", "Program");
            basicplatform.put("Google-Ads-Creatives-Assistant", "Program");
            basicplatform.put("Go-http-client/", "Program");
            basicplatform.put("facebookexternalhit/", "Program");
            basicplatform.put("expanseinc.com", "Program");
            basicplatform.put("DF Bot", "Program");
            basicplatform.put("Dalvik/", "Android");
            basicplatform.put("CyotekWebCopy", "Program");
            basicplatform.put("curl/", "Program");
            basicplatform.put("CCBot/", "Program");
            basicplatform.put("Boost.Beast", "Program");
            basicplatform.put("Bidtellect", "Program");
            basicplatform.put("Baiduspider+", "Program");
            basicplatform.put("axios", "Program");
            basicplatform.put("AwarioSmartBot/", "Program");
            basicplatform.put("Apple-iPad", "iOS");
            basicplatform.put("AppEngine-Google", "Program");
            basicplatform.put("Apache-HttpClient/", "Program");
            basicplatform.put("Anthill", "Program");
            basicplatform.put("AndroidDownloadManager", "Program");
            basicplatform.put("AdsBot-Google", "Program");
            basicplatform.put("PetalBot", "Program");
            user_agent = request.getHeader("User-Agent");
        }

        private void detectBrowser() {
            try {
                Set set = basic_browser.entrySet();
                Iterator iteration = set.iterator();
                boolean isMatched = false;
                while (iteration.hasNext()) {
                    Map.Entry entry = (Map.Entry<String, String>) iteration.next();
                    Pattern pattern = Pattern.compile(entry.getKey().toString(), Pattern.CASE_INSENSITIVE);
                    Matcher matcher = pattern.matcher(user_agent);
                    List<String> match = new ArrayList<>();
                    List<String> matches = new ArrayList<>();
                    while (matcher.find()) {
                        match.add(entry.getValue().toString());
                    }
                    isMatched = match.size() > 0;
                    if (isMatched) {
                        name = entry.getValue().toString();
                        String[] known = {"Version", entry.getKey().toString(), "other"};
                        String patternversion = "(?<browser>" + String.join("|", known) + ")[/ ]+(?<version>[0-9.|a-zA-Z.]*)";
                        pattern = Pattern.compile(patternversion);
                        matcher = pattern.matcher(user_agent);

                        if (matcher.find()) {
                            matches.add(matcher.group(1) + ";" + matcher.group(2));
                        }
                        int i = matches.size();
                        if (1 != 1) {
                            if (user_agent.indexOf("Version") < user_agent.indexOf(entry.getKey().toString())) {
                                version = matches.get(0).split(";")[1];
                            } else {
                                version = matches.get(1).split(";")[1];
                            }
                        } else {
                            version = matches.get(0).split(";")[1];
                        }
                    }

                }
            } catch (Exception ex) {
                CommonUtils.errorStackTrace("CheckBrowser", ex);
            }
        }

        private void detetctPlatform() {
            Set set = basicplatform.entrySet();
            Iterator iteration = set.iterator();
            while (iteration.hasNext()) {
                Map.Entry entry = (Map.Entry<String, String>) iteration.next();
                Pattern pattern = Pattern.compile(entry.getKey().toString(), Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(user_agent);
                if (matcher.find()) {
                    platform = entry.getValue().toString();
                }
            }
        }

    }
}
