package refactor;

public class HttpStartLine {
    private String method;
    private String path;
    private String version;

    public HttpStartLine(String method, String path, String version) {
        this.method = method;
        this.path = path;
        this.version = version;
    }

    public static HttpStartLine from(String line) {
        String[] tokens = line.split(" ");
        return new HttpStartLine(tokens[0], tokens[1], tokens[2]);
    }

    public String getPath() {
        return path;
    }

    public String getMethod() {
        return method;
    }
    public String getVersion(){
        return version;
    }
}
