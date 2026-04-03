package http.request;

import http.HttpMethod;
import http.util.HttpRequestUtils;

import java.util.HashMap;
import java.util.Map;

public class HttpRequestLine {
    private HttpMethod method;
    private String path;
    private String httpVersion;
    private Map<String, String> parameters = new HashMap<>();

    public HttpRequestLine(HttpMethod method, String path, String httpVersion) {
        this.method = method;
        this.path = path;
        this.httpVersion = httpVersion;

        int queryStart = path.indexOf("?");
        if (queryStart != -1) {
            parameters = HttpRequestUtils.parseQueryParameter(path.substring(queryStart + 1));
        }
    }

    public String getPath() { return path; }
    public HttpMethod getMethod() { return method; }
    public String getParameter(String name) {
        return parameters.get(name);
    }


    public String getHttpVersion() {
        return httpVersion;
    }
}
