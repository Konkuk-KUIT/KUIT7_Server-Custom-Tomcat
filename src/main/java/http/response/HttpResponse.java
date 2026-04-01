package http.response;

import http.HttpHeader;
import http.HttpStatus;

import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class HttpResponse {
    private static final String WEBAPP_ROOT = "./webapp";
    private final DataOutputStream dos;

    public HttpResponse(DataOutputStream dos) {
        this.dos = dos;
    }

    public void forward(String requestPath) {
        String path = requestPath;
        if ("/".equals(path)) {
            path = "/index.html";
        }

        try {
            Path webRoot = Paths.get(WEBAPP_ROOT).toAbsolutePath().normalize();
            Path targetPath = webRoot.resolve(path.substring(1)).normalize();

            if (!targetPath.startsWith(webRoot) || !Files.exists(targetPath) || Files.isDirectory(targetPath)) {
                notFound();
                return;
            }

            byte[] body = Files.readAllBytes(targetPath);
            writeStatusLine(HttpStatus.OK);
            writeHeader(HttpHeader.CONTENT_TYPE.value(), contentTypeOf(path));
            writeHeader(HttpHeader.CONTENT_LENGTH.value(), String.valueOf(body.length));
            endHeader();
            writeBody(body);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void redirect(String path) {
        redirect(path, null);
    }

    public void redirect(String path, String cookie) {
        try {
            writeStatusLine(HttpStatus.FOUND);
            writeHeader(HttpHeader.LOCATION.value(), path);
            if (cookie != null && !cookie.isEmpty()) {
                writeHeader(HttpHeader.SET_COOKIE.value(), cookie);
            }
            endHeader();
            dos.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void notFound() {
        try {
            byte[] body = "Not Found".getBytes();
            writeStatusLine(HttpStatus.NOT_FOUND);
            writeHeader(HttpHeader.CONTENT_TYPE.value(), "text/plain;charset=utf-8");
            writeHeader(HttpHeader.CONTENT_LENGTH.value(), String.valueOf(body.length));
            endHeader();
            writeBody(body);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void writeStatusLine(HttpStatus status) throws IOException {
        dos.writeBytes("HTTP/1.1 " + status.code() + " " + status.message() + "\r\n");
    }

    private void writeHeader(String key, String value) throws IOException {
        dos.writeBytes(key + ": " + value + "\r\n");
    }

    private void endHeader() throws IOException {
        dos.writeBytes("\r\n");
    }

    private void writeBody(byte[] body) throws IOException {
        dos.write(body, 0, body.length);
        dos.flush();
    }

    private String contentTypeOf(String requestPath) {
        if (requestPath.endsWith(".css")) {
            return "text/css;charset=utf-8";
        }
        if (requestPath.endsWith(".js")) {
            return "application/javascript;charset=utf-8";
        }
        return "text/html;charset=utf-8";
    }
}
