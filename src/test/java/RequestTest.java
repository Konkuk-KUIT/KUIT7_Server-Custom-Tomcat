import http.HttpRequest;
import http.HttpResponse;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RequestTest {

    private BufferedReader bufferedReaderFromFile(String path) throws IOException {
        return new BufferedReader(new InputStreamReader(Files.newInputStream(Paths.get(path))));
    }

    private OutputStream outputStreamToFile(String path) throws IOException {
        return Files.newOutputStream(Paths.get(path));
    }

    @Test
    public void test1() throws IOException {
        HttpRequest httpRequest = HttpRequest.from(bufferedReaderFromFile("./src/test/resources/request.txt"));
        assertEquals("/user/signup", httpRequest.getUrl());
    }

    @Test
    public void test2() throws IOException {

        HttpResponse httpResponse = new HttpResponse(outputStreamToFile("./src/test/resources/response.html"));

        httpResponse.forward("/index.html");
    }
}
