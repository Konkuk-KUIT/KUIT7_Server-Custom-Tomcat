package http.util;

import ENUM.HttpMethod;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private final HttpMethod method;
    private final String path;
    private final Map<String, String> params;
    private final Map<String, String> headers;


    private HttpRequest(HttpMethod method, String path, Map<String, String> headers, Map<String, String> params) {
        this.method = method;
        this.path = path;
        this.headers = headers;
        this.params = params;
    }


    public static HttpRequest from(BufferedReader br) throws IOException {

        HttpMethod method = null;
        String path = "";
        Map<String, String> headers = new HashMap<>();
        Map<String, String> params = new HashMap<>();


        String line = br.readLine();
        if (line == null) return null;

        String[] tokens = line.split(" ");
        method = HttpMethod.from(tokens[0]);
        String fullPath = tokens[1];


        line = br.readLine();
        while (line != null && !line.isEmpty()) {
            String[] headerTokens = line.split(": ");
            if (headerTokens.length >= 2) {
                headers.put(headerTokens[0], headerTokens[1]);
            }
            line = br.readLine();
        }


        if (fullPath.contains("?")) {
            int index = fullPath.indexOf("?");
            path = fullPath.substring(0, index);
            String queryString = fullPath.substring(index + 1);
            params = HttpRequestUtils.parseQueryParameter(queryString);
        } else {
            path = fullPath;
        }


        if (method == HttpMethod.POST) {
            String contentLengthHeader = headers.get("Content-Length");
            if (contentLengthHeader != null) {
                int contentLength = Integer.parseInt(contentLengthHeader);
                String body = IOUtils.readData(br, contentLength);
                params = HttpRequestUtils.parseQueryParameter(body);
            }
        }


        return new HttpRequest(method, path, headers, params);
    }

    public String getPath() {
        return path;
    }

    public HttpMethod getMethod() {
        return method;
    }

    public String getParameter(String userId) {
        return params.get(userId);
    }

    public Object getHeader(String cookie) {
        return headers.get(cookie);
    }
}
