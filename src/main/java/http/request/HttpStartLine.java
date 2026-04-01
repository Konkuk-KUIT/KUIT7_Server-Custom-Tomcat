package http.request;

import enums.HttpMethod;

public class HttpStartLine {
    private final HttpMethod method;
    private final String url;
    private final String version;

    public HttpStartLine(String requestLine) {
        String[] tokens = requestLine.split(" ");
        this.method = HttpMethod.valueOf(tokens[0]);
        this.url = tokens[1];
        this.version = tokens[2];
    }

    public HttpMethod getMethod() { return method; }
    public String getUrl() { return url; }
    public String getVersion() { return version; }
}
