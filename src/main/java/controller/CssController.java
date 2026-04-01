package controller;

import http.HttpRequest;
import http.HttpResponse;

import java.io.IOException;

public class CssController implements Controller{
    @Override
    public void execute(HttpRequest httpRequest, HttpResponse httpResponse) {
        String URI = httpRequest.getPath();
        try {
            httpResponse.forward(URI);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
