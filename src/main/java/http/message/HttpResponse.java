package http.message;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import http.constant.HttpHeader;
import http.constant.HttpStatusCode;

public class HttpResponse {
  private OutputStream outputStream;

  public HttpResponse(OutputStream outputStream) {
    this.outputStream = outputStream;
  }

  public void forward(String path) throws IOException {
    byte[] fileBody = Files.readAllBytes(Paths.get("./webapp" + path));
    String contentType = "text/html;charset=utf-8";
    if (path.endsWith(".css")) {
      contentType = "text/css";
    }

    DataOutputStream dos = new DataOutputStream(outputStream);
    dos.writeBytes(HttpStatusCode.OK.getStatusLine() + "\r\n");
    dos.writeBytes(HttpHeader.CONTENT_TYPE.getValue() + ": " + contentType + "\r\n");
    dos.writeBytes(HttpHeader.CONTENT_LENGTH.getValue() + ": " + fileBody.length + "\r\n");
    dos.writeBytes("\r\n");
    dos.write(fileBody, 0, fileBody.length);
    dos.flush();
  }

  public void redirect(String path) throws IOException {
    DataOutputStream dos = new DataOutputStream(outputStream);
    dos.writeBytes(HttpStatusCode.FOUND.getStatusLine() + "\r\n");
    dos.writeBytes(HttpHeader.LOCATION.getValue() + ": " + path + "\r\n");
    dos.writeBytes("\r\n");
    dos.flush();
  }

  public OutputStream getOutputStream() {
    return outputStream;
  }
}
