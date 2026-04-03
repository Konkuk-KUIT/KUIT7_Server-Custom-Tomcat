package http;

import java.util.Map;
import java.util.stream.Collectors;

public class HttpHeaders {
    private Map<String, String> headers;

    public HttpHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public int getContentLength() {
        String contentLength = headers.get("Content-Length");
        if (contentLength != null) {
            return Integer.parseInt(contentLength);
        } else {
            return 0;
        }
    }

    @Override
    public String toString() {
        return headers.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.joining("\r\n"));
    }

    public String getParameter(String key) {
        return headers.get(key);
    }

    public void addHeader(String key, String value) {
        headers.put(key, value);
    }

    public String getContentType() {
        return headers.get("Content-Type");
    }
}
