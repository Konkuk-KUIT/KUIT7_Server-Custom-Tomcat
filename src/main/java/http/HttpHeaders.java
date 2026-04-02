package http;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpHeaders {

    private final Map<HttpHeader, String> enumHeaders = new HashMap<>();
    private final Map<String, String> stringHeaders = new HashMap<>();
    private int contentLength;

    private HttpHeaders(Map<String, String> headers) {
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            HttpHeader enumKey = HttpHeader.of(entry.getKey());
            if(enumKey != null) {
                if(enumKey.equals(HttpHeader.CONTENT_LENGTH))
                    contentLength = Integer.parseInt(entry.getValue());
                enumHeaders.put(enumKey, entry.getValue());
                continue;
            }
            stringHeaders.put(entry.getKey(), entry.getValue());
        }
    }

    public static HttpHeaders from(BufferedReader br) throws IOException {
        Map<String, String> headers = new HashMap<>();
        String line;
        while ((line = br.readLine()) != null) {
            if (line.isEmpty()) break;
            String[] tokens = line.split(":");
            if(tokens.length >= 2) {
                headers.put(tokens[0].trim(), tokens[1].trim());
            }
        }
        return new HttpHeaders(headers);
    }

    public int getContentLength() {
        return contentLength;
    }

    public boolean checkLogin() {
        for(HttpHeader h : enumHeaders.keySet()) {
            if(h.equals(HttpHeader.COOKIE) && enumHeaders.get(h).contains("logined=true"))
                return true;
        }
        return false;
    }

    public static void addHeader(DataOutputStream dos, HttpHeader header, String value) throws IOException {
        dos.writeBytes(header.getKey() + ": " + value + "\r\n");
    }
}
