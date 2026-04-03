package http.message;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import http.util.IOUtils;

public class HttpRequest {
  private String method;
  private String path;
  private String version;
  private Map<String, String> httpHeaders;
  private String body;

  private HttpRequest(String method, String path, String version, Map<String, String> httpHeaders, String body) {
    this.method = method;
    this.path = path;
    this.version = version;
    this.httpHeaders = httpHeaders;
    this.body = body;
  }

  public static HttpRequest from(BufferedReader br) throws IOException {
    // Start Line 파싱
    String requestLine = br.readLine();
    String[] requestParts = requestLine.split(" ");
    String method = requestParts[0];
    String path = requestParts[1];
    String version = requestParts[2];

    // Headers 파싱
    Map<String, String> httpHeaders = new HashMap<>();
    int contentLength = 0;
    while (true) {
      String line = br.readLine();
      if (line.equals("")) {
        break;
      }
      String[] headerParts = line.split(": ", 2);
      if (headerParts.length == 2) {
        String headerName = headerParts[0];
        String headerValue = headerParts[1];
        httpHeaders.put(headerName, headerValue);

        if (headerName.equals("Content-Length")) {
          contentLength = Integer.parseInt(headerValue);
        }
      }
    }

    // Body 파싱
    String body = "";
    if (contentLength > 0) {
      body = IOUtils.readData(br, contentLength);
    }

    return new HttpRequest(method, path, version, httpHeaders, body);
  }

  public String getMethod() {
    return method;
  }

  public String getPath() {
    return path;
  }

  public String getVersion() {
    return version;
  }

  public Map<String, String> getHttpHeaders() {
    return httpHeaders;
  }

  public String getBody() {
    return body;
  }
}
