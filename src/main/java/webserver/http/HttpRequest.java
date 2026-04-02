package webserver.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {

    private String method;
    private String path;
    private String version;
    private String queryString; // path에서 ? 뒤에 오는 부분(get방식)

    private Map<String,String> headers = new HashMap<>();
    private String body;

    // HttpRequest 객체를 생성하는 정적 팩토리 메서드
    public static HttpRequest from(BufferedReader br) throws IOException {
        HttpRequest request = new HttpRequest();

        // 1. Start Line
        String startLine = br.readLine();
        if (startLine == null || startLine.isEmpty()) {
            return null;
        }

        String[] parts = startLine.split(" ");
        request.method = parts[0];
        String fullPath = parts[1];
        request.version = parts[2];

        // path와 queryString 분리
        if (fullPath.contains("?")) {
            String[] pathParts = fullPath.split("\\?", 2);
            request.path = pathParts[0];
            request.queryString = pathParts[1];
        } else {
            request.path = fullPath;
        }

        // 2. Header
        String line;
        while (!(line = br.readLine()).equals("")) {
            String[] headerParts = line.split(": ", 2);
            request.headers.put(headerParts[0], headerParts[1]);
        }

        // 3. body
        if (request.headers.containsKey("Content-Length")) {
            int length = Integer.parseInt(request.headers.get("Content-Length"));
            char[] bodyChars = new char[length];
            br.read(bodyChars, 0, length);
            request.body = new String(bodyChars);
        }

        return request;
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

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getQueryString() {
        return queryString;
    }

    public String getBody() {
        return body;
    }
}
