package controller;

import refactor.HttpRequest;
import refactor.HttpResponse;

public class ListController implements Controller{
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        String cookie = request.getHeader("Cookie");

        if (cookie == null || !cookie.contains("logined=true")) {
            response.redirect("/user/login.html");
            return;
        }
        response.forward("/user/list.html");

    }
}
