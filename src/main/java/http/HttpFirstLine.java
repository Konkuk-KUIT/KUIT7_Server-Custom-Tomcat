package http;

public class HttpFirstLine {
    private String method;
    private String path;
    private String version;

    public HttpFirstLine(String line) {

        String[] tokens = line.split(" ");
        this.method = tokens[0];
        this.path = tokens[1];
        this.version = tokens[2];

    }

    public String getMethod(){return this.method;}
    public String getPath(){return this.path;}
    public String getVersion(){return this.version;}



}
