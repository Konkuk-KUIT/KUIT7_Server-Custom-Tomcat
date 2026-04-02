package http;

import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Optional;

public class HttpResponse {

    private HttpStatusLine httpStatusLine;
    private HttpHeaders httpHeaders;
    private HttpBody httpBody;

    private final DataOutputStream out;

    public HttpResponse(OutputStream out) {
        this.out = new DataOutputStream(out);
    }

    public void forward(String path) throws IOException {
        Url url = Url.of(path);
        if(url == null)
            throw new NullPointerException("url is null");
        File file = new File("./webapp" + url.getHtml());
        byte[] body = Files.readAllBytes(file.toPath());
        try {
            HttpStatusLine.addStatusLine(out, HttpStatus.OK);
            HttpHeaders.addHeader(out, HttpHeader.CONTENT_TYPE, url.getContentType());
            HttpHeaders.addHeader(out, HttpHeader.CONTENT_LENGTH, String.valueOf(body.length));
            out.writeBytes("\r\n");
            HttpBody.addBody(out, body);
            out.flush();
        } catch(IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public void redirect(String path) throws IOException {
        try {
            HttpStatusLine.addStatusLine(out, HttpStatus.FOUND);
            HttpHeaders.addHeader(out, HttpHeader.LOCATION, path);
            out.writeBytes("\r\n");
            out.flush();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public void redirect(String path, boolean login) throws IOException {
        try {
            HttpStatusLine.addStatusLine(out, HttpStatus.FOUND);
            if(login)
                HttpHeaders.addHeader(out, HttpHeader.SET_COOKIE, "logined=true; Path=/; SameSite=Lax");
            HttpHeaders.addHeader(out, HttpHeader.LOCATION, path);
            HttpHeaders.addHeader(out, HttpHeader.CONTENT_LENGTH, "0");
            out.writeBytes("\r\n");
            out.flush();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
