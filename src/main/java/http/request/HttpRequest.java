package http.request;

import http.util.IOUtils;

import java.io.BufferedReader;
import java.io.IOException;

public class HttpRequest {
    private final HttpStartLine startLine;
    private final HttpHeader header;
    private final String body;

    private HttpRequest(HttpStartLine startLine, HttpHeader header, String body) {
        this.startLine = startLine;
        this.header = header;
        this.body = body;
    }

    // 정적 팩토리 메서드
    public static HttpRequest from(BufferedReader br) throws IOException {
        String requestLine = br.readLine();
        if (requestLine == null) {
            throw new IllegalArgumentException("잘못된 HTTP 요청입니다.");
        }

        HttpStartLine startLine = new HttpStartLine(requestLine);
        HttpHeader header = new HttpHeader(br);

        int contentLength = header.getContentLength();
        String body = "";
        if (contentLength > 0) {
            body = IOUtils.readData(br, contentLength);
        }

        return new HttpRequest(startLine, header, body);
    }

    public String getMethod() { return startLine.getMethod().name(); }
    public String getUrl() { return startLine.getUrl(); }
    public String getHeader(String key) { return header.getHeader(key); }
    public boolean isLogined() { return header.isLogined(); }
    public String getBody() { return body; }
}
