package webserver.controller;

import webserver.http.HttpRequest;
import webserver.http.HttpResponse;

import java.io.IOException;

public class UserListController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws IOException {
        String cookie = request.getHeaders().get("Cookie");

        boolean logined = cookie != null && cookie.contains("logined=true");

        if (!logined) {
            response.redirect("/user/login.html");
            return;
        }

        System.out.println("cookie: " + request.getHeaders().get("Cookie"));
        response.forward("/user/list.html");
    }
}
