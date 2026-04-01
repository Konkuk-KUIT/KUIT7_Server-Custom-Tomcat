package controller;

import http.HttpRequest;
import http.HttpResponse;

public class ListController implements Controller{
    @Override
    public void execute(HttpRequest httpRequest, HttpResponse httpResponse) {

        boolean login= httpRequest.getLogined();

        if (login){
            System.out.println("로그인 성공!");
            httpResponse.redirect("/user/list.html");
        }
        else{
            System.out.println("로그인 실패!");
            httpResponse.redirect("/user/login.html");
        }
    }
}
