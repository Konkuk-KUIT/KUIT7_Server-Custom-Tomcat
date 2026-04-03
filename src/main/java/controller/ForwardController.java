package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;

public class ForwardController implements RequestController {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        response.forward(request.getPath());
    }
}
