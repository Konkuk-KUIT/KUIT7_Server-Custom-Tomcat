package http.message;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import http.constant.HttpMethod;
import http.util.IOUtils;

public class HttpRequest {
  private HttpMethod method;
  private String path;
  private String version;
  private Map<String, String> httpHeaders;
  private String body;

  private HttpRequest(HttpMethod method, String path, String version, Map<String, String> httpHeaders, String body) {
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
    HttpMethod method = HttpMethod.valueOf(requestParts[0]);
    String path = requestParts[1];
    String version = requestParts[2];

    // 경로와 쿼리스트링 분리
    String[] pathParts = path.split("\\?");
    path = pathParts[0];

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

  public HttpMethod getMethod() {
    return method;
  }

  public String getUrl() {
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
