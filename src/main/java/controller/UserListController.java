package controller;

import http.util.HttpRequest;
import http.util.HttpResponse;

public class UserListController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        String cookie = request.getHeader("Cookie");
        if(cookie == null || !cookie.contains("logined=true")) {
            response.sendRedirect("/user/login.html");
            return;
        }
        response.sendRedirect("/user/list.html");
    }
}
