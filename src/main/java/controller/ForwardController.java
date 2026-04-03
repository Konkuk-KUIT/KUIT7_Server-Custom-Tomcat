package controller;

import http.util.HttpRequest;
import http.util.HttpResponse;

public class ForwardController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        response.forward(request.getPath());
    }
}
