package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;

public class ForwardController implements Controller {

    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        String url = request.getUrl();
        if (url.equals("/")) url = "/index.html";
        response.forward(url);
    }
}