package http.response;

import http.HttpHeaders;
import http.HttpStatus;

import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

public class HttpResponse {
    private static final String DEFAULT_PATH = "./webapp";
    DataOutputStream dos;

    private HttpHeaders httpHeaders;
    private byte[] body;

    public HttpResponse(DataOutputStream dos) throws IOException {
        this.dos = dos;
        this.httpHeaders = new HttpHeaders(new HashMap<>());
        body = new byte[0];
    }

    public void forward(String path) throws IOException {
        File file = new File(DEFAULT_PATH + path);


        body = (file.exists() && file.isFile())
                ? Files.readAllBytes(file.toPath())
                : "404 Not Found".getBytes();

        if (path.endsWith(".css")) {
            addHeader("Content-Type", "text/css;charset=utf-8");
        } else {
            addHeader("Content-Type", "text/html;charset=utf-8");
        }
        addHeader("Content-Length", String.valueOf(body.length));

        dos.writeBytes(new HttpStatusLine("HTTP/1.1", HttpStatus.OK).toString());

        dos.writeBytes(httpHeaders.toString() + "\r\n\r\n");

        dos.write(body , 0, body.length);
        dos.flush();
    }

    public void redirect(String path) throws IOException {
        dos.writeBytes(new HttpStatusLine("HTTP/1.1", HttpStatus.FOUND).toString());

        var now = ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME);
        addHeader("Date", now);
        addHeader("Location", path);
        addHeader("Content-Length", String.valueOf(body.length));

        dos.writeBytes(httpHeaders.toString() + "\r\n\r\n");
        dos.flush();
    }

    public void addHeader(String key, String value) {
        httpHeaders.addHeader(key, value);
    }

}
