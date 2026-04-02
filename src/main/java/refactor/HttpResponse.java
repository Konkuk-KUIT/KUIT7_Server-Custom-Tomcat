package refactor;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class HttpResponse {

    private OutputStream out;
    private Map<String, String> headers = new HashMap<>();
    private byte[] body;
    private String statusLine;

    public HttpResponse(OutputStream out) {
        this.out = out;
    }

    public void forward(String path) throws IOException {
        statusLine = "HTTP/1.1 200 OK\r\n";

        Path filePath = Path.of("webapp" + path);
        body = Files.readAllBytes(filePath);

        ContentType contentType = ContentType.fromPath(path);

        headers.put("Content-Type", contentType.getValue());
        headers.put("Content-Length", String.valueOf(body.length));

        send();
    }
    public void redirect(String path) throws IOException {
        statusLine = "HTTP/1.1 302 Found\r\n";

        headers.put("Location", path);

        send();
    }
    public void redirectWithCookie(String path, String cookie) throws IOException {
        statusLine = "HTTP/1.1 302 Found\r\n";

        headers.put("Set-Cookie", cookie);
        headers.put("Location", path);
        System.out.println("쿠키 생성됨");

        send();
    }

    private void send() throws IOException {
        // status line
        out.write(statusLine.getBytes());

        // headers
        for (Map.Entry<String, String> header : headers.entrySet()) {
            String line = header.getKey() + ": " + header.getValue() + "\r\n";
            out.write(line.getBytes());
        }
        out.write("\r\n".getBytes());

        // body
        if (body != null) {
            out.write(body);
        }

        out.flush();
    }
}
