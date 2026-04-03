package http.request;

import enums.HttpMethod;

public class HttpStartLine {

    private final HttpMethod method;
    private final String path;
    private final String queryString;
    private final String version;

    public static HttpStartLine from(String line) {
        String[] parts   = line.split(" ");
        HttpMethod method = HttpMethod.valueOf(parts[0].toUpperCase());
        String fullPath  = parts[1];
        String version   = parts[2];

        String path, queryString;
        if (fullPath.contains("?")) {
            String[] pq = fullPath.split("\\?", 2);
            path        = pq[0];
            queryString = pq[1];
        } else {
            path        = fullPath;
            queryString = "";
        }
        return new HttpStartLine(method, path, queryString, version);
    }

    private HttpStartLine(HttpMethod method, String path, String queryString, String version) {
        this.method      = method;
        this.path        = path;
        this.queryString = queryString;
        this.version     = version;
    }

    public HttpMethod getMethod()      { return method; }
    public String     getPath()        { return path; }
    public String     getQueryString() { return queryString; }
    public String     getVersion()     { return version; }
}