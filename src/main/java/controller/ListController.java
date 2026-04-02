package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;

public class ListController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        String cookie = request.getHeader("Cookie");
        if (cookie.contains("logined=true")) {
            response.forward("/user/list.html");
        } else {
            response.redirect("/user/login.html");
        }
    }
}