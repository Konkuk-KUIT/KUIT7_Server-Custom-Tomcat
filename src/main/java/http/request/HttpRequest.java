package http.request;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private String method;
    private String url;
    private String version;
    private Map<String, String> headers = new HashMap<>();
    private String body;

    private HttpRequest() {}

    public static HttpRequest from(BufferedReader br) throws IOException {
        HttpRequest req = new HttpRequest();
        // Start line
        String startLine = br.readLine();
        if (startLine == null || startLine.isEmpty()) {
            throw new IOException("Empty request");
        }
        String[] tokens = startLine.split(" ");
        req.method = tokens[0];
        req.url = tokens[1];
        req.version = tokens.length > 2 ? tokens[2] : "HTTP/1.1";

        // Headers
        String line;
        while ((line = br.readLine()) != null && !line.isEmpty()) {
            int idx = line.indexOf(": ");
            if (idx > 0) {
                String key = line.substring(0, idx);
                String value = line.substring(idx + 2);
                req.headers.put(key, value);
            }
        }
        // Body
        String contentLength = req.headers.get("Content-Length");
        if (contentLength != null) {
            int len = Integer.parseInt(contentLength);
            char[] buf = new char[len];
            int read = br.read(buf, 0, len);
            req.body = new String(buf, 0, read);
        }
        return req;
    }

    public String getMethod() { return method; }
    public String getUrl() { return url; }
    public String getVersion() { return version; }
    public Map<String, String> getHeaders() { return headers; }
    public String getBody() { return body; }
    public String getHeader(String key) { return headers.get(key); }
}
