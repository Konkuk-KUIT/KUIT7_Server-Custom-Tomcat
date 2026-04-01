package controller;

import db.MemoryUserRepository;
import enums.UserQueryKey;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserCreateController implements Controller {
    private static final Logger log = Logger.getLogger(UserCreateController.class.getName());

    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        Map<String, String> params = HttpRequestUtils.parseQueryParameter(request.getBody());
        User user = new User(
                params.get(UserQueryKey.USER_ID.getKey()),
                params.get(UserQueryKey.PASSWORD.getKey()),
                params.get(UserQueryKey.NAME.getKey()),
                params.get(UserQueryKey.EMAIL.getKey())
        );

        MemoryUserRepository.getInstance().addUser(user);
        log.log(Level.INFO, "회원가입 성공! User 정보 : " + user.toString());

        response.redirect("/index.html");
    }
}