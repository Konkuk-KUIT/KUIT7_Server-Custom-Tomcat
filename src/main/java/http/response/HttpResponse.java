package http.response;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

import http.enums.HttpStatus;
import http.enums.HttpHeader;

public class HttpResponse {
    private final DataOutputStream dos;
    private final Map<String, String> headers = new HashMap<>();
    private int statusCode = 200;
    private String statusMessage = "OK";

    public HttpResponse(DataOutputStream dos) {
        this.dos = dos;
    }

    public void setStatus(HttpStatus status) {
        this.statusCode = status.getCode();
        this.statusMessage = status.getMessage();
    }

    public void addHeader(HttpHeader header, String value) {
        headers.put(header.getKey(), value);
    }

    public void forward(String path) throws IOException {
        File file = new File("webapp" + path);
        if (!file.exists()) {
            setStatus(HttpStatus.NOT_FOUND);
            byte[] body = "<h1>404 Not Found</h1>".getBytes();
            addHeader(HttpHeader.CONTENT_TYPE, "text/html;charset=utf-8");
            addHeader(HttpHeader.CONTENT_LENGTH, String.valueOf(body.length));
            writeHeaders();
            dos.write(body);
            dos.flush();
            return;
        }
        byte[] body = Files.readAllBytes(file.toPath());
        String contentType = getContentType(path);
        addHeader(HttpHeader.CONTENT_TYPE, contentType + ";charset=utf-8");
        addHeader(HttpHeader.CONTENT_LENGTH, String.valueOf(body.length));
        writeHeaders();
        dos.write(body);
        dos.flush();
    }

    public void redirect(String location) throws IOException {
        setStatus(HttpStatus.FOUND);
        addHeader(HttpHeader.LOCATION, location);
        writeHeaders();
    }

    private void writeHeaders() throws IOException {
        dos.writeBytes("HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n");
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            dos.writeBytes(entry.getKey() + ": " + entry.getValue() + "\r\n");
        }
        dos.writeBytes("\r\n");
    }

    private String getContentType(String url) {
        if (url.endsWith(".css")) return "text/css";
        if (url.endsWith(".js")) return "application/javascript";
        if (url.endsWith(".png")) return "image/png";
        if (url.endsWith(".jpg") || url.endsWith(".jpeg")) return "image/jpeg";
        if (url.endsWith(".html")) return "text/html";
        return "application/octet-stream";
    }
}
