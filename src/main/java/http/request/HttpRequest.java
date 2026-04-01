package http.request;

import http.HttpHeader;
import http.HttpMethod;
import http.util.IOUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private final HttpMethod method;
    private final String path;
    private final String version;
    private final String queryString;
    private final Map<String, String> headers;
    private final String body;

    private HttpRequest(HttpMethod method, String path, String version, String queryString,
                        Map<String, String> headers, String body) {
        this.method = method;
        this.path = path;
        this.version = version;
        this.queryString = queryString;
        this.headers = headers;
        this.body = body;
    }

    public static HttpRequest from(BufferedReader br) throws IOException {
        String requestLine = br.readLine();
        if (requestLine == null || requestLine.isEmpty()) {
            return new HttpRequest(HttpMethod.UNKNOWN, "", "", "", new HashMap<>(), "");
        }

        String[] tokens = requestLine.split(" ");
        String methodValue = tokens.length > 0 ? tokens[0] : "";
        String target = tokens.length > 1 ? tokens[1] : "";
        String version = tokens.length > 2 ? tokens[2] : "";

        String path = target;
        String queryString = "";
        int queryIndex = target.indexOf("?");
        if (queryIndex >= 0) {
            path = target.substring(0, queryIndex);
            queryString = target.substring(queryIndex + 1);
        }

        Map<String, String> headers = new HashMap<>();
        int contentLength = 0;

        while (true) {
            String line = br.readLine();
            if (line == null || line.isEmpty()) {
                break;
            }

            int separatorIndex = line.indexOf(":");
            if (separatorIndex <= 0) {
                continue;
            }

            String headerName = line.substring(0, separatorIndex).trim();
            String headerValue = line.substring(separatorIndex + 1).trim();
            headers.put(headerName, headerValue);

            if (HttpHeader.CONTENT_LENGTH.value().equalsIgnoreCase(headerName)) {
                contentLength = Integer.parseInt(headerValue);
            }
        }

        String body = "";
        if (contentLength > 0) {
            body = IOUtils.readData(br, contentLength);
        }

        return new HttpRequest(HttpMethod.from(methodValue), path, version, queryString, headers, body);
    }

    public HttpMethod getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getVersion() {
        return version;
    }

    public String getQueryString() {
        return queryString;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getHeader(HttpHeader header) {
        return headers.getOrDefault(header.value(), "");
    }

    public String getBody() {
        return body;
    }
}
