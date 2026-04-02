package http;

public class HttpStartLine {
    private final HttpMethod method;
    private final Url url;
    private final HttpVersion version;

    private HttpStartLine(HttpMethod method, Url url, HttpVersion version) {
        this.method = method;
        this.url = url;
        this.version = version;
    }

    public static HttpStartLine from(String line) {
        if(line == null) throw new NullPointerException("line is null");
        String[] tokens = line.split(" ");

        if(tokens.length < 3) throw new IllegalArgumentException("invalid request line format");
        return new HttpStartLine(HttpMethod.of(tokens[0]), Url.of(tokens[1]), new HttpVersion(tokens[2]));
    }

    public String getMethod() {
        return method.toString();
    }

    public String getUrl() {
        return url.getPath();
    }
}
