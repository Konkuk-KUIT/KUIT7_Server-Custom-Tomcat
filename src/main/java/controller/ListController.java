package controller;

import http.HttpHeader;
import http.RoutePath;
import http.request.HttpRequest;
import http.response.HttpResponse;

public class ListController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        String cookie = request.getHeader(HttpHeader.COOKIE);
        if (cookie != null && cookie.contains("logined=true")) {
            response.forward(RoutePath.USER_LIST_PAGE.value());
            return;
        }

        response.redirect(RoutePath.LOGIN_PAGE.value());
    }
}
