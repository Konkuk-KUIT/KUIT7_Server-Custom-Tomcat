package http;

import http.util.IOUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStream;

public class HttpBody {

    private final String content;

    private HttpBody(String content) {
        this.content = content;
    }

    public static HttpBody from(BufferedReader br, int length) throws IOException {
        if(length > 0) {
            String content = IOUtils.readData(br, length);
            return new HttpBody(content);
        }
        return new HttpBody("");
    }

    public String getContent() {
        return content;
    }

    public static void addBody(OutputStream out, byte[] body) throws IOException {
        out.write(body, 0, body.length);
    }
}
