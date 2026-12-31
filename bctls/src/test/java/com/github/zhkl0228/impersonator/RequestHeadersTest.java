package com.github.zhkl0228.impersonator;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Verifies {@code fillRequestHeaders} behavior for {@link FirefoxAndroid}.
 */
public class RequestHeadersTest extends TestCase {

    private static ImpersonatorApi[] profiles() {
        return new ImpersonatorApi[]{
                ImpersonatorFactory.firefoxAndroid(),
        };
    }

    private static Map<String, String> fill(ImpersonatorApi api, Map<String, String> caller) {
        Map<String, String> headers = new LinkedHashMap<>(caller);
        headers.put("User-Agent", ((Impersonator) api).getUserAgent());
        ((Impersonator) api).fillRequestHeaders(headers);
        return headers;
    }

    private static List<String> names(Map<String, String> headers) {
        return new ArrayList<>(headers.keySet());
    }

    private static String value(Map<String, String> headers, String name) {
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private static int count(Map<String, String> headers, String name) {
        int found = 0;
        for (String key : headers.keySet()) {
            if (key.equalsIgnoreCase(name)) {
                found++;
            }
        }
        return found;
    }

    public void testDefaultsAndOrderUnchangedWhenCallerSetsNothing() {
        Map<String, String> firefox = fill(ImpersonatorFactory.firefoxAndroid(), new LinkedHashMap<>());
        assertEquals(Arrays.asList("User-Agent", "Accept", "Accept-Language", "Accept-Encoding",
                        "Upgrade-Insecure-Requests", "Sec-Fetch-Dest", "Sec-Fetch-Mode",
                        "Sec-Fetch-Site", "Sec-Fetch-User", "Priority", "TE"),
                names(firefox));
        assertEquals("navigate", firefox.get("Sec-Fetch-Mode"));
        assertEquals("document", firefox.get("Sec-Fetch-Dest"));
        assertEquals("?1", firefox.get("Sec-Fetch-User"));
        assertNull(value(firefox, "Sec-Ch-Ua"));
    }

    public void testCallerRequestContextHeadersWin() {
        for (ImpersonatorApi api : profiles()) {
            Map<String, String> caller = new LinkedHashMap<>();
            caller.put("Accept", "application/json");
            caller.put("Sec-Fetch-Mode", "cors");
            caller.put("Sec-Fetch-Dest", "empty");
            caller.put("Sec-Fetch-Site", "same-origin");
            Map<String, String> headers = fill(api, caller);

            assertEquals("application/json", value(headers, "Accept"));
            assertEquals("cors", value(headers, "Sec-Fetch-Mode"));
            assertEquals("empty", value(headers, "Sec-Fetch-Dest"));
            assertEquals("same-origin", value(headers, "Sec-Fetch-Site"));
            assertNull("no Sec-Fetch-User on a fetch: " + headers,
                    value(headers, "Sec-Fetch-User"));
            assertNull("no Upgrade-Insecure-Requests on a fetch: " + headers,
                    value(headers, "Upgrade-Insecure-Requests"));
        }
    }

    public void testLowercaseCallerHeadersAreNotDuplicated() {
        for (ImpersonatorApi api : profiles()) {
            Map<String, String> caller = new LinkedHashMap<>();
            caller.put("accept", "application/json");
            caller.put("sec-fetch-mode", "cors");
            caller.put("sec-fetch-dest", "empty");
            caller.put("accept-encoding", "gzip");
            Map<String, String> headers = fill(api, caller);

            assertEquals(1, count(headers, "Accept"));
            assertEquals(1, count(headers, "Sec-Fetch-Mode"));
            assertEquals(1, count(headers, "Sec-Fetch-Dest"));
            assertEquals(1, count(headers, "Accept-Encoding"));
            assertEquals("application/json", value(headers, "Accept"));
            assertEquals("cors", value(headers, "Sec-Fetch-Mode"));
            assertEquals("gzip", value(headers, "Accept-Encoding"));
            assertNull(value(headers, "Sec-Fetch-User"));
        }
    }

    public void testExplicitNavigationStillGetsNavigationDefaults() {
        for (ImpersonatorApi api : profiles()) {
            Map<String, String> caller = new LinkedHashMap<>();
            caller.put("Sec-Fetch-Mode", "navigate");
            Map<String, String> headers = fill(api, caller);

            assertEquals("?1", value(headers, "Sec-Fetch-User"));
            assertEquals("1", value(headers, "Upgrade-Insecure-Requests"));
        }
    }
}
