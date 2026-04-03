package http.request;

import enums.HttpHeader;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequestHeader {

    private final Map<String, String> headers = new HashMap<>();

    public static HttpRequestHeader from(BufferedReader br) throws IOException {
        HttpRequestHeader header = new HttpRequestHeader();
        String line;
        while (!(line = br.readLine()).equals("")) {
            String[] kv = line.split(": ", 2);
            if (kv.length == 2) {
                header.headers.put(kv[0].trim(), kv[1].trim());
            }
        }
        return header;
    }

    private HttpRequestHeader() {}

    public String get(HttpHeader key) {
        return headers.getOrDefault(key.getValue(), "");
    }

    public int getContentLength() {
        String val = get(HttpHeader.CONTENT_LENGTH);
        return val.isBlank() ? 0 : Integer.parseInt(val);
    }

    public String getCookieValue(String cookieKey) {
        String cookieHeader = get(HttpHeader.COOKIE);
        if (cookieHeader.isBlank()) return "";
        for (String pair : cookieHeader.split("; ")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && kv[0].trim().equals(cookieKey)) {
                return kv[1].trim();
            }
        }
        return "";
    }
}