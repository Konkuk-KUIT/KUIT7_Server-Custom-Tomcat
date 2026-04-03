package controller;

import http.URL;
import http.request.HttpRequest;
import http.response.HttpResponse;

public class ListController implements RequestController {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        String loginCookie = request.getParameter("Cookie");

        System.out.println("loginCookie: " + loginCookie);
        if(loginCookie != null && loginCookie.contains("logined=true") ) {
            response.redirect(URL.USER_LIST.toString());
        } else {
            response.redirect(URL.USER_LOGIN.toString());
        }
    }
}
