package http.message;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

public class HttpResponseTest {

  private OutputStream outputStreamToFile(String path) throws IOException {
    return Files.newOutputStream(Paths.get(path));
  }

  @Test
  public void testHttpResponseRedirect() throws IOException {
    String testDirectory = "src/test/resources/";
    String redirectPath = testDirectory + "http_response_redirect.txt";

    HttpResponse httpResponse = new HttpResponse(outputStreamToFile(redirectPath));
    httpResponse.redirect("/index.html");

    String content = new String(Files.readAllBytes(Paths.get(redirectPath)));
    assertTrue(content.contains("HTTP/1.1 302 Found"));
    assertTrue(content.contains("Location: /index.html"));
  }

  @Test
  public void testHttpResponseForwardHtml() throws IOException {
    String testDirectory = "src/test/resources/";
    String forwardPath = testDirectory + "http_response_forward.txt";

    HttpResponse httpResponse = new HttpResponse(outputStreamToFile(forwardPath));
    httpResponse.forward("/index.html");

    String content = new String(Files.readAllBytes(Paths.get(forwardPath)));
    assertTrue(content.contains("HTTP/1.1 200 OK"));
    assertTrue(content.contains("Content-Type: text/html;charset=utf-8"));
    assertTrue(content.contains("Content-Length:"));
  }
}
