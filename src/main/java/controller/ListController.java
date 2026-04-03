package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpHeader;
import http.util.UrlPath;

public class ListController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        String cookieValue = request.getHeader(HttpHeader.COOKIE.value());

        if (cookieValue != null && cookieValue.contains("logined=true")) {
            response.forward(UrlPath.LIST.path());
        } else {
            response.redirect(UrlPath.LOGIN.path());
        }
    }
}