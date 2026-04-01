package controller;

import http.HttpRequest;
import http.HttpResponse;

public class ForwardController implements Controller{
    @Override
    public void execute(HttpRequest httpRequest, HttpResponse httpResponse) {

        String uri = httpRequest.getPath();

        try {
            httpResponse.forward(uri);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
