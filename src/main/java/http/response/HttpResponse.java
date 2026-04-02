package http.response;

import http.enums.ContentType;
import http.enums.HttpStatus;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

public class HttpResponse {
    private static final Logger log = Logger.getLogger(HttpResponse.class.getName());
    private static final String WEBAPP_PATH = "./webapp";
    private final DataOutputStream dos;

    public HttpResponse(OutputStream out) {
        this.dos = new DataOutputStream(out);
    }

    // 파일을 읽어 200 응답으로 반환
    public void forward(String path) {
        try {
            byte[] body = Files.readAllBytes(Paths.get(WEBAPP_PATH + path));
            String contentType = path.endsWith(".css")
                    ? ContentType.TEXT_CSS.getValue()
                    : ContentType.TEXT_HTML.getValue();
            writeStatusLine(HttpStatus.OK);
            writeHeader("Content-Type", contentType + ";charset=utf-8");
            writeHeader("Content-Length", String.valueOf(body.length));
            writeEmptyLine();
            dos.write(body, 0, body.length);
            dos.flush();
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    // 302 리다이렉트
    public void redirect(String location) {
        try {
            writeStatusLine(HttpStatus.FOUND);
            writeHeader("Location", location);
            writeEmptyLine();
            dos.flush();
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    // 302 리다이렉트 + 쿠키 설정
    public void redirectWithCookie(String location, String cookie) {
        try {
            writeStatusLine(HttpStatus.FOUND);
            writeHeader("Set-Cookie", cookie);
            writeHeader("Location", location);
            writeEmptyLine();
            dos.flush();
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void writeStatusLine(HttpStatus status) throws IOException {
        dos.writeBytes("HTTP/1.1 " + status.getCode() + " " + status.getMessage() + " \r\n");
    }

    private void writeHeader(String key, String value) throws IOException {
        dos.writeBytes(key + ": " + value + "\r\n");
    }

    private void writeEmptyLine() throws IOException {
        dos.writeBytes("\r\n");
    }
}