package http.request;

import http.enums.HttpMethod;
import http.util.IOUtils;

import java.io.BufferedReader;
import java.io.IOException;

public class HttpRequest {
    private final HttpStartLine startLine;
    private final HttpHeaders headers;
    private final String body;

    private HttpRequest(HttpStartLine startLine, HttpHeaders headers, String body) {
        this.startLine = startLine;
        this.headers = headers;
        this.body = body;
    }

    // 정적 팩토리 메서드: BufferedReader를 받아 파싱 후 반환
    public static HttpRequest from(BufferedReader br) throws IOException {
        HttpStartLine startLine = new HttpStartLine(br.readLine());
        HttpHeaders headers = new HttpHeaders(br);
        String body = IOUtils.readData(br, headers.getContentLength());
        return new HttpRequest(startLine, headers, body);
    }

    public HttpMethod getMethod() { return startLine.getMethod(); }
    public String getUrl() { return startLine.getPath(); }
    public String getQueryString() { return startLine.getQueryString(); }
    public String getHeader(String key) { return headers.getHeader(key); }
    public int getContentLength() { return headers.getContentLength(); }
    public String getBody() { return body; }
}