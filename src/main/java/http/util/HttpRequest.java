package http.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private String method;
    private String path;

    private Map<String, String> headers = new HashMap<>();
    private Map<String, String> body = new HashMap<>();

    private HttpRequest(BufferedReader br) throws IOException {
        parseStartLine(br);
        parseHeaders(br);
        parseBody(br);
    }

    public static HttpRequest from(BufferedReader br) throws IOException {
        return new HttpRequest(br);
    }

    private void parseStartLine(BufferedReader br) throws IOException {
        String line = br.readLine();
        String[] tokens = line.split(" ");
        this.method = tokens[0];

        String url = tokens[1];
        int idx = url.indexOf("?");
        if (idx != -1) {
            this.path = url.substring(0, idx);
            this.body.putAll(HttpRequestUtils.parseQueryParameter(url.substring(idx + 1)));
        } else {
            this.path = url;
        }
    }

    private void parseHeaders(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null && !line.isEmpty()) {
            String[] headerTokens = line.split(": ");
            headers.put(headerTokens[0], headerTokens[1]);
        }
    }

    private void parseBody(BufferedReader br) throws IOException {
        if (method.equalsIgnoreCase("POST")) {
            String length = headers.get("Content-Length");
            if (length != null) {
                String data = IOUtils.readData(br, Integer.parseInt(length));
                this.body.putAll(HttpRequestUtils.parseQueryParameter(data));
            }
        }
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getHeader(String name) {
        return headers.get(name);
    }

    public String getBody(String name) {
        return body.get(name);
    }
}
