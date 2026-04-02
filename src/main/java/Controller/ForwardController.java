package Controller;

import http.HttpRequest;
import http.HttpResponse;

import java.io.IOException;

public class ForwardController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws IOException {
        String path = request.getUrl();
        System.out.println(path);
        response.forward(path);
    }
}
