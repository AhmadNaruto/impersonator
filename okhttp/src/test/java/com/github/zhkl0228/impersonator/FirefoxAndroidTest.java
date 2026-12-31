package com.github.zhkl0228.impersonator;

/**
 * Calibrated expectations for Firefox Android (GeckoView 162).
 */
public class FirefoxAndroidTest extends SSLProviderTest {

    private static final String CIPHERS =
            "4865-4867-4866-49195-49199-52393-52392-49196-49200-49171-49172-156-157-47-53";

    private static final String USER_AGENT =
            "Mozilla/5.0 (Android 13; Mobile; rv:162.0) Gecko/162.0 Firefox/162.0";

    private static final String AKAMAI = "1:4096;2:0;4:32768;5:16384|12517377|0|m,p,a,s";

    private static final String SIGNATURE_ALGS = "1027-1283-1539-2052-2053-2054-1025-1281-1537-515-513";

    private static final String GROUPS = "4588-29-23-24-25";

    private static final String EXTENSIONS_SORTED = "0-10-11-13-16-18-23-27-28-34-35-43-45-5-51-65037-65281";

    private static final String EXTENSIONS_ORDERED = "0-23-65281-10-11-35-16-5-34-18-51-43-13-45-28-27-65037";

    public void testPeetPrint() throws Exception {
        doTestPeetPrint("t13d1517h2_8daaf6152771_3cbfd9057e0d",
                "772-771|2-1.1|" + GROUPS + "|" + SIGNATURE_ALGS + "|1|1-2-3|" + CIPHERS
                        + "|" + EXTENSIONS_SORTED,
                AKAMAI,
                "771," + CIPHERS + "," + EXTENSIONS_ORDERED + "," + GROUPS + ",0");
    }

    public void testBrowserLeaks() throws Exception {
        doTestBrowserLeaks("771," + CIPHERS + "," + EXTENSIONS_SORTED + "," + GROUPS + ",0",
                "771," + CIPHERS + "," + EXTENSIONS_ORDERED + "," + GROUPS + ",0",
                USER_AGENT, AKAMAI);
    }

    @Override
    protected ImpersonatorApi createImpersonatorApi() {
        return ImpersonatorFactory.firefoxAndroid();
    }
}
