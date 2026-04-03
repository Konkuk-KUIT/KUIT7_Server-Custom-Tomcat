package http.request;

import http.util.IOUtils;
import http.util.HttpHeader;
import http.util.HttpMethod;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private final String method;
    private final String url;
    private final String version;
    private final Map<String, String> headers;
    private final String body;

    private HttpRequest(String method, String url, String version, Map<String, String> headers, String body) {
        this.method = method;
        this.url = url;
        this.version = version;
        this.headers = headers;
        this.body = body;
    }

    public static HttpRequest from(BufferedReader br) throws IOException {
        String requestLine = br.readLine();

        if (requestLine == null || requestLine.isEmpty()) {
            return new HttpRequest("", "", "", new HashMap<>(), "");
        }

        String[] tokens = requestLine.split(" ");
        String method = tokens[0];
        String url = tokens[1];
        String version = tokens[2];

        Map<String, String> headers = new HashMap<>();
        int contentLength = 0;

        while (true) {
            String line = br.readLine();
            if (line == null || line.isEmpty()) {
                break;
            }

            String[] headerTokens = line.split(": ", 2);
            if (headerTokens.length == 2) {
                headers.put(headerTokens[0], headerTokens[1]);

                if (HttpHeader.CONTENT_LENGTH.value().equals(headerTokens[0])) {
                    contentLength = Integer.parseInt(headerTokens[1]);
                }
            }
        }

        String body = "";
        if (HttpMethod.POST.name().equals(method) && contentLength > 0) {
            body = IOUtils.readData(br, contentLength);
        }

        return new HttpRequest(method, url, version, headers, body);
    }

    public String getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    public String getVersion() {
        return version;
    }

    public String getBody() {
        return body;
    }

    public String getHeader(String headerName) {
        return headers.get(headerName);
    }
}