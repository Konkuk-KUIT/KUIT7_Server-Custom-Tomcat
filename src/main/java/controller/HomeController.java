package controller;

import http.RoutePath;
import http.request.HttpRequest;
import http.response.HttpResponse;

public class HomeController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        response.forward(RoutePath.INDEX.value());
    }
}
