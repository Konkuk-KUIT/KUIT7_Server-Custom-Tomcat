package http.response;

import enums.HttpHeader;
import enums.HttpStatus;

import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class HttpResponse {

    private final DataOutputStream dos;

    public HttpResponse(DataOutputStream dos) {
        this.dos = dos;
    }

    public void forward(String filePath) throws IOException {
        byte[] body = Files.readAllBytes(Paths.get("./webapp" + filePath));
        String contentType = resolveContentType(filePath);

        HttpResponseHeader header = new HttpResponseHeader();
        header.set(HttpHeader.CONTENT_TYPE,   contentType);
        header.set(HttpHeader.CONTENT_LENGTH,  String.valueOf(body.length));

        writeStatusLine(HttpStatus.OK);
        header.writeTo(dos);
        dos.write(body);
        dos.flush();
    }

    public void redirect(String location) throws IOException {
        HttpResponseHeader header = new HttpResponseHeader();
        header.set(HttpHeader.LOCATION, location);

        writeStatusLine(HttpStatus.FOUND);
        header.writeTo(dos);
        dos.flush();
    }

    public void redirectWithCookie(String location, String cookieValue) throws IOException {
        HttpResponseHeader header = new HttpResponseHeader();
        header.set(HttpHeader.LOCATION,   location);
        header.set(HttpHeader.SET_COOKIE, cookieValue);

        writeStatusLine(HttpStatus.FOUND);
        header.writeTo(dos);
        dos.flush();
    }

    private void writeStatusLine(HttpStatus status) throws IOException {
        dos.writeBytes(status.toResponseLine() + "\r\n");
    }

    private String resolveContentType(String url) {
        if (url.endsWith(".css"))  return "text/css";
        if (url.endsWith(".js"))   return "application/javascript";
        if (url.endsWith(".ico"))  return "image/x-icon";
        if (url.endsWith(".png"))  return "image/png";
        return "text/html;charset=utf-8";
    }
}