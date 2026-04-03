package http.response;

import http.util.HttpHeader;
import http.util.HttpStatus;

import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class HttpResponse {
    private final DataOutputStream dos;

    public HttpResponse(DataOutputStream dos) {
        this.dos = dos;
    }

    public void forward(String url) throws IOException {
        byte[] body = Files.readAllBytes(Paths.get("./webapp" + url));

        dos.writeBytes("HTTP/1.1 " + HttpStatus.OK.code() + " " + HttpStatus.OK.message() + "\r\n");
        dos.writeBytes(HttpHeader.CONTENT_TYPE.value() + ": " + getContentType(url) + "\r\n");
        dos.writeBytes(HttpHeader.CONTENT_LENGTH.value() + ": " + body.length + "\r\n");
        dos.writeBytes("\r\n");
        dos.write(body);
        dos.flush();
    }

    public void redirect(String path) throws IOException {
        dos.writeBytes("HTTP/1.1 " + HttpStatus.FOUND.code() + " " + HttpStatus.FOUND.message() + "\r\n");
        dos.writeBytes(HttpHeader.LOCATION.value() + ": " + path + "\r\n");
        dos.writeBytes("\r\n");
        dos.flush();
    }

    public void redirectWithCookie(String path, String cookie) throws IOException {
        dos.writeBytes("HTTP/1.1 " + HttpStatus.FOUND.code() + " " + HttpStatus.FOUND.message() + "\r\n");
        dos.writeBytes(HttpHeader.SET_COOKIE.value() + ": " + cookie + "\r\n");
        dos.writeBytes(HttpHeader.LOCATION.value() + ": " + path + "\r\n");
        dos.writeBytes("\r\n");
        dos.flush();
    }

    private String getContentType(String url) {
        if (url.endsWith(".css")) {
            return "text/css";
        }
        return "text/html;charset=utf-8";
    }
}
