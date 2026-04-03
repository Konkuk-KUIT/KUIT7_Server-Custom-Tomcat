package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;

public class ListController implements Controller {

    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        String loginCookie = request.getHeader().getCookieValue("logined");
        if ("true".equals(loginCookie)) {
            response.forward("/user/list.html");
        } else {
            response.redirect("/user/login.html");
        }
    }
}