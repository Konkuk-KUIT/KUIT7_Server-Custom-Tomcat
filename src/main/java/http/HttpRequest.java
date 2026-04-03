package http;

import http.util.IOUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {

    private String method;
    private String url;
    private String version;
    private Map<String, String> headers = new HashMap<>();
    private String body;

    private HttpRequest() {}

    public static HttpRequest from(BufferedReader br) throws IOException {
        HttpRequest request = new HttpRequest();

        //Start Line
        String startLine = br.readLine();
        String[] tokens = startLine.split(" ");
        request.method = tokens[0];
        request.url = tokens[1];
        request.version = tokens[2];

        //Header
        String line;
        while (!(line = br.readLine()).equals("")) {
            String[] header = line.split(": ");
            request.headers.put(header[0], header[1]);
        }

        //Body
        if (request.headers.containsKey("Content-Length")) {
            int length = Integer.parseInt(request.headers.get("Content-Length"));
            request.body = IOUtils.readData(br, length);
        }

        return request;
    }

    // getter들
    public String getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }
}