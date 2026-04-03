package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.UrlPath;

public class HomeController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        response.forward(UrlPath.INDEX.path());
    }
}