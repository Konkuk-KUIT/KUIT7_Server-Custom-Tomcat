package http.message;

import static org.junit.jupiter.api.Assertions.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

public class HttpRequestTest {

  private BufferedReader bufferedReaderFromFile(String path) throws IOException {
    return new BufferedReader(new InputStreamReader(Files.newInputStream(Paths.get(path))));
  }

  @Test
  public void testHttpRequestFromPostMessage() throws IOException {
    String testResourcePath = "src/test/resources/http_request_post.txt";
    HttpRequest httpRequest = HttpRequest.from(bufferedReaderFromFile(testResourcePath));

    // StartLine 검증
    assertEquals("POST", httpRequest.getMethod().getValue());
    assertEquals("/user/create", httpRequest.getUrl());
    assertEquals("HTTP/1.1", httpRequest.getVersion());

    // HttpHeaders 검증
    assertEquals("localhost:8080", httpRequest.getHttpHeaders().get("Host"));
    assertEquals("keep-alive", httpRequest.getHttpHeaders().get("Connection"));
    assertEquals("40", httpRequest.getHttpHeaders().get("Content-Length"));
    assertEquals("*/*", httpRequest.getHttpHeaders().get("Accept"));

    // Body 검증
    assertEquals("userId=jw&password=password&name=jungwoo", httpRequest.getBody());
  }
}
