package controller;

import db.MemoryUserRepository;
import http.enums.UserQueryKey;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;

import java.util.Map;

public class LoginController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        Map<String, String> params = HttpRequestUtils.parseQueryParameter(request.getBody());
        User found = MemoryUserRepository.getInstance()
                .findUserById(params.get(UserQueryKey.USER_ID.getKey()));

        if (found != null && found.getPassword().equals(params.get(UserQueryKey.PASSWORD.getKey()))) {
            response.redirectWithCookie("/index.html", "logined=true");
        } else {
            response.redirectWithCookie("/user/login_failed.html", "logined=false");
        }
    }
}