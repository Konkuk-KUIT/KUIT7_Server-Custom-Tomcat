package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;

public class HomeController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        response.forward("/index.html");
    }
}
