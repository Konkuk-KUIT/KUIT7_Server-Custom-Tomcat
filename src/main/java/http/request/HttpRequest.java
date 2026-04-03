package http.request;

import enums.HttpMethod;
import http.util.HttpRequestUtils;
import http.util.IOUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Map;

public class HttpRequest {

    private final HttpStartLine     startLine;
    private final HttpRequestHeader header;
    private final String            body;

    public static HttpRequest from(BufferedReader br) throws IOException {
        HttpStartLine     startLine = HttpStartLine.from(br.readLine());
        HttpRequestHeader header    = HttpRequestHeader.from(br); // 빈 줄까지 소비
        String            body      = IOUtils.readData(br, header.getContentLength());
        return new HttpRequest(startLine, header, body);
    }

    private HttpRequest(HttpStartLine startLine, HttpRequestHeader header, String body) {
        this.startLine = startLine;
        this.header    = header;
        this.body      = body;
    }

    public HttpMethod       getMethod() { return startLine.getMethod(); }
    public String           getUrl()    { return startLine.getPath(); }
    public HttpRequestHeader getHeader(){ return header; }

    public Map<String, String> getParams() {
        String source = getMethod() == HttpMethod.POST
                ? body
                : startLine.getQueryString();
        return HttpRequestUtils.parseQueryParameter(source);
    }
}