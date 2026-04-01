package refactor;

import http.response.HttpResponse;
import org.junit.jupiter.api.Test;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class HttpResponseTest {

    @Test
    public void forwardWritesOkResponseToStream() throws IOException {
        Path out = Files.createTempFile("http-response-forward", ".txt");
        try (OutputStream os = Files.newOutputStream(out)) {
            HttpResponse response = new HttpResponse(new DataOutputStream(os));
            response.forward("/index.html");
        }

        String written = Files.readString(out, StandardCharsets.UTF_8);
        assertTrue(written.contains("HTTP/1.1 200 OK"));
        assertTrue(written.contains("Content-Type: text/html;charset=utf-8"));
        assertTrue(written.contains("<!doctype html>"));
    }

    @Test
    public void redirectWrites302AndLocationHeader() throws IOException {
        Path out = Files.createTempFile("http-response-redirect", ".txt");
        try (OutputStream os = Files.newOutputStream(out)) {
            HttpResponse response = new HttpResponse(new DataOutputStream(os));
            response.redirect("/index.html", "logined=true");
        }

        String written = Files.readString(out, StandardCharsets.UTF_8);
        assertTrue(written.contains("HTTP/1.1 302 Found"));
        assertTrue(written.contains("Location: /index.html"));
        assertTrue(written.contains("Set-Cookie: logined=true"));
    }
}
