package http;

import http.util.IOUtils;

import java.io.BufferedReader;
import java.io.IOException;

public class HttpRequest {

    private HttpFirstLine firstLine;
    private HttpHeader header;
    private String body;

    private HttpRequest(HttpFirstLine firstLine, HttpHeader header, String body) {
        this.firstLine = firstLine;
        this.header = header;
        this.body = body;
    }


    public static HttpRequest from(BufferedReader br) throws IOException {

        // 첫 줄 읽기
        String startLine = br.readLine();
        HttpFirstLine httpFirstLine = new HttpFirstLine(startLine);

        String method = httpFirstLine.getMethod();
        String path = httpFirstLine.getPath();

        // header 읽고
        HttpHeader httpHeader = new HttpHeader(br);
        int contentLength = httpHeader.getContentLength();

        //body 읽고 파싱
        IOUtils ioUtils = new IOUtils();
        String body = ioUtils.readData(br, contentLength);

        return new HttpRequest(httpFirstLine , httpHeader , body);

    }

    public String getMethod() {
        return this.firstLine.getMethod();
    }

    public String getPath() {
        return this.firstLine.getPath();
    }

    public String getBody() {
        return this.body;
    }

    public boolean getLogined(){
        return header.loginIsTrue();
    }

}
