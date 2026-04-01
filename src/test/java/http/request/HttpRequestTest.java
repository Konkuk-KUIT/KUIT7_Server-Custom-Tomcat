package refactor;

import http.HttpHeader;
import http.HttpMethod;
import http.request.HttpRequest;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class HttpRequestTest {

    @Test
    public void parseGetRequestFromResource() throws IOException {
        HttpRequest request = HttpRequest.from(bufferedReaderFromResource("/http/request/get-index-request.txt"));

        assertEquals(HttpMethod.GET, request.getMethod());
        assertEquals("/index.html", request.getPath());
        assertEquals("HTTP/1.1", request.getVersion());
        assertEquals("localhost:8080", request.getHeader(HttpHeader.HOST));
        assertEquals("", request.getBody());
    }

    @Test
    public void parsePostRequestWithBodyFromResource() throws IOException {
        HttpRequest request = HttpRequest.from(bufferedReaderFromResource("/http/request/post-signup-request.txt"));

        assertEquals(HttpMethod.POST, request.getMethod());
        assertEquals("/user/signup", request.getPath());
        assertEquals("HTTP/1.1", request.getVersion());
        assertEquals("59", request.getHeader(HttpHeader.CONTENT_LENGTH));
        assertEquals("userId=jw&password=password&name=jungwoo&email=jw%40kuit.kr", request.getBody());
    }

    private BufferedReader bufferedReaderFromResource(String path) {
        InputStream in = getClass().getResourceAsStream(path);
        if (in == null) {
            throw new IllegalArgumentException("Resource not found: " + path);
        }
        return new BufferedReader(new InputStreamReader(in));
    }
}
