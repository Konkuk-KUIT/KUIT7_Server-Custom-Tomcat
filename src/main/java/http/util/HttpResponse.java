package http.util;

import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HttpResponse {
    private static final Logger log = Logger.getLogger(HttpResponse.class.getName());
    private DataOutputStream dos;
    private Map<String, String> headers = new HashMap<>();

    public HttpResponse(OutputStream out) {
        this.dos = new DataOutputStream(out);
    }

    // 헤더 추가 편의 메서드 (예: 쿠키 설정)
    public void addHeader(String key, String value) {
        headers.put(key, value);
    }

    // 1. Forward: 정적 리소스를 읽어서 200 OK 응답
    public void forward(String url) {
        try {
            File file = new File("webapp" + url);
            if (file.exists() && !file.isDirectory()) {
                byte[] body = Files.readAllBytes(file.toPath());

                // Content-Type 결정
                if (url.endsWith(".css")) addHeader("Content-Type", "text/css;charset=utf-8");
                else if (url.endsWith(".js")) addHeader("Content-Type", "application/javascript;charset=utf-8");
                else addHeader("Content-Type", "text/html;charset=utf-8");

                response200Header(body.length);
                responseBody(body);
            }
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    // 2. Redirect: 302 Found 응답
    public void sendRedirect(String url) {
        try {
            dos.writeBytes("HTTP/1.1 302 Found \r\n");
            dos.writeBytes("Location: " + url + "\r\n");
            processHeaders();
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response200Header(int length) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            processHeaders();
            dos.writeBytes("Content-Length: " + length + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void responseBody(byte[] body) {
        try {
            dos.write(body, 0, body.length);
            dos.flush();
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void processHeaders() throws IOException {
        for (String key : headers.keySet()) {
            dos.writeBytes(key + ": " + headers.get(key) + "\r\n");
        }
    }
}