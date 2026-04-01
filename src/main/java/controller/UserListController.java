package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;

import java.util.logging.Level;
import java.util.logging.Logger;

public class UserListController implements Controller {
    private static final Logger log = Logger.getLogger(UserListController.class.getName());

    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        if (!request.isLogined()) {
            log.log(Level.INFO, "접근 권한 없음. 로그인 페이지로 이동합니다.");
            response.redirect("/user/login.html");
            return;
        }
        response.forward("/user/list.html");
    }
}