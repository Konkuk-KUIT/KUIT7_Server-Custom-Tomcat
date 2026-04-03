package http.util;

import ENUM.ContentType;
import ENUM.HttpStatus;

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
    private final DataOutputStream dos;
    private final Map<String, String> headers = new HashMap<>();
    private HttpStatus status = HttpStatus.OK; // 기본값 200
    private byte[] body = new byte[0];

    public HttpResponse(OutputStream out) {
        this.dos = new DataOutputStream(out);
    }

    public void addHeader(String key, String value) {
        headers.put(key, value);
    }


    public void forward(String path) {
        try {
            this.body = Files.readAllBytes(new File("./webapp" + path).toPath());
            addHeader("Content-Type", ContentType.fromPath(path) + ";charset=utf-8");
            addHeader("Content-Length", String.valueOf(body.length));
            this.status = HttpStatus.OK;
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }


    public void sendRedirect(String url) {
        this.status = HttpStatus.FOUND;
        addHeader("Location", url);
    }


    public void process() {
        try {
            dos.writeBytes("HTTP/1.1 " + status.getCode() + " " + status.getMessage() + " \r\n");
            for (String key : headers.keySet()) {
                dos.writeBytes(key + ": " + headers.get(key) + " \r\n");
            }
            dos.writeBytes("\r\n");

            if (body.length > 0) {
                dos.write(body, 0, body.length);
            }
            dos.flush();
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }
}
