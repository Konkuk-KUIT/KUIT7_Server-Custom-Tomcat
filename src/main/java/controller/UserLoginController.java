package controller;

import db.MemoryUserRepository;
import enums.HttpHeader;
import enums.UserQueryKey;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserLoginController implements Controller {
    private static final Logger log = Logger.getLogger(UserLoginController.class.getName());

    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        Map<String, String> params = HttpRequestUtils.parseQueryParameter(request.getBody());
        String userId = params.get(UserQueryKey.USER_ID.getKey());
        String password = params.get(UserQueryKey.PASSWORD.getKey());

        User user = MemoryUserRepository.getInstance().findUserById(userId);

        if (user != null && user.getPassword().equals(password)) {
            log.log(Level.INFO, "로그인 성공! : " + userId);
            response.addHeader(HttpHeader.SET_COOKIE.getValue(), "logined=true");
            response.redirect("/index.html");
        } else {
            log.log(Level.INFO, "로그인 실패! : " + userId);
            response.redirect("/user/login_failed.html");
        }
    }
}