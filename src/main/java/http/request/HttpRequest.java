package http.request;

import http.HttpHeaders;
import http.HttpMethod;
import http.util.HttpRequestUtils;
import http.util.IOUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private HttpRequestLine httpRequestLine;
    private HttpHeaders httpHeader;
    private HttpBody httpBody;

    private HttpRequest(HttpRequestLine httpRequestLine, HttpHeaders httpHeader, HttpBody httpBody) {
        this.httpRequestLine = httpRequestLine;
        this.httpHeader = httpHeader;
        this.httpBody = httpBody;
    }

    public static HttpRequest from(BufferedReader br) throws IOException {
        HttpRequestLine startLine = parseHttpStartLine(br);
        HttpHeaders headers = parseHttpHeader(br);
        HttpBody body = parseBody(br, headers);

        return new HttpRequest(startLine, headers, body);
    }

    private static HttpRequestLine parseHttpStartLine(BufferedReader br) throws IOException {
        String startLine = br.readLine();
        if (startLine == null) throw new IllegalStateException("Http start line is null");

        String[] tokens = startLine.split(" ");
        String httpMethod = tokens[0];
        String httpPath = tokens[1];
        String httpVersion = tokens[2];

        return new HttpRequestLine(HttpMethod.from(httpMethod), httpPath, httpVersion);
    }

    private static HttpHeaders parseHttpHeader(BufferedReader br) throws IOException {
        Map<String, String> httpHeaders = new HashMap<>();

        String line;
        while ((line = br.readLine()) != null && !line.isEmpty()) {
            String[] tokens = line.split(":", 2);
            String key = tokens[0].trim();
            String value = tokens[1].trim();
            httpHeaders.put(key, value);
        }

        return new HttpHeaders(httpHeaders);
    }

    private static HttpBody parseBody(BufferedReader br, HttpHeaders headers) throws IOException {
        int contentLength = headers.getContentLength();
        String rawBody = IOUtils.readData(br, contentLength);
        Map<String, String> parameters = new HashMap<>();
        String contentType = headers.getContentType();

        if (contentType != null && contentType.equals("application/x-www-form-urlencoded")) {
            parameters = HttpRequestUtils.parseQueryParameter(rawBody);
        }

        return new HttpBody(rawBody, parameters);
    }

    public String getPath() {
        return httpRequestLine.getPath();
    }

    public String getParameter(String name) {
        String value = httpRequestLine.getParameter(name);
        if (value == null) value = httpBody.getParameter(name);
        if (value == null) value = httpHeader.getParameter(name);

        return value;
    }


}
