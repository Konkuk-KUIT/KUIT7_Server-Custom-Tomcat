package http.request;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpHeader {
    private final Map<String, String> headers = new HashMap<>();

    public HttpHeader(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null && !line.isEmpty()) {
            String[] tokens = line.split(":", 2); // 첫 번째 ':' 기준으로만 분리
            headers.put(tokens[0].trim(), tokens[1].trim());
        }
    }

    public String getHeader(String key) {
        return headers.get(key);
    }

    public int getContentLength() {
        String contentLength = headers.get("Content-Length");
        return contentLength != null ? Integer.parseInt(contentLength) : 0;
    }

    public boolean isLogined() {
        String cookie = headers.get("Cookie");
        return cookie != null && cookie.contains("logined=true");
    }
}
