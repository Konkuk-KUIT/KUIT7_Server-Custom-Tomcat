package controller;

import db.Repository;
import http.RoutePath;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;
import model.UserQueryKey;

import java.util.Map;

public class LoginController implements Controller {
    private final Repository repository;

    public LoginController(Repository repository) {
        this.repository = repository;
    }

    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        Map<String, String> params = HttpRequestUtils.parseQueryParameter(request.getBody());
        String userId = params.get(UserQueryKey.USER_ID.value());
        String password = params.get(UserQueryKey.PASSWORD.value());

        User user = repository.findUserById(userId);
        if (user != null && user.getPassword().equals(password)) {
            response.redirect(RoutePath.INDEX.value(), "logined=true");
            return;
        }

        response.redirect(RoutePath.LOGIN_FAILED.value());
    }
}
