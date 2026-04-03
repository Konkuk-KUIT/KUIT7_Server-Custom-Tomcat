package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;

public class ListController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        String cookie = request.getHeader("Cookie");
        boolean logined = cookie != null && cookie.contains("logined=true");
        if (logined) {
            response.forward("/user/list.html");
        } else {
            response.redirect("/user/login.html");
        }
    }
}
