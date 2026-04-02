package http.request;

import http.enums.HttpMethod;

public class HttpStartLine {
    private final HttpMethod method;
    private final String path;
    private final String queryString;
    private final String version;

    public HttpStartLine(String requestLine) {
        String[] tokens = requestLine.split(" ");
        this.method = HttpMethod.valueOf(tokens[0]);
        String fullUrl = tokens[1];
        this.path = fullUrl.contains("?") ? fullUrl.split("\\?")[0] : fullUrl;
        this.queryString = fullUrl.contains("?") ? fullUrl.split("\\?")[1] : "";
        this.version = tokens[2];
    }

    public HttpMethod getMethod() { return method; }
    public String getPath() { return path; }
    public String getQueryString() { return queryString; }
    public String getVersion() { return version; }
}