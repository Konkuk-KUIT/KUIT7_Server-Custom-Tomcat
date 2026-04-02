package http;

import java.io.BufferedReader;
import java.io.IOException;

public class HttpRequest {
    private HttpStartLine httpStartLine;
    private HttpHeaders httpHeaders;
    private HttpBody httpBody;

    private HttpRequest(HttpStartLine httpStartLine, HttpHeaders headers, HttpBody body) {
        this.httpStartLine = httpStartLine;
        this.httpHeaders = headers;
        this.httpBody = body;
    }

    public static HttpRequest from(BufferedReader br) throws IOException {
        String line = br.readLine();
        HttpStartLine startLine = HttpStartLine.from(line);
        HttpHeaders headers = HttpHeaders.from(br);
        int length = headers.getContentLength();
        HttpBody body = HttpBody.from(br, length);

        return new HttpRequest(startLine, headers, body);
    }

    public String getContent() {
        return httpBody.getContent();
    }

    public String getMethod() {
        return httpStartLine.getMethod();
    }

    public String getUrl() {
        return httpStartLine.getUrl();
    }

    public HttpHeaders getHeaders() {
        return httpHeaders;
    }
}
