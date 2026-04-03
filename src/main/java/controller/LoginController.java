package controller;

import db.MemoryUserRepository;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;
import http.util.UrlPath;
import http.util.UserQueryKey;

import java.util.Map;

public class LoginController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        Map<String, String> params = HttpRequestUtils.parseQueryParameter(request.getBody());

        String userId = params.get(UserQueryKey.USER_ID.key());
        String password = params.get(UserQueryKey.PASSWORD.key());

        User user = MemoryUserRepository.getInstance().findUserById(userId);

        if (user != null && user.getPassword().equals(password)) {
            response.redirectWithCookie(UrlPath.INDEX.path(), "logined=true");
        } else {
            response.redirect(UrlPath.LOGIN_FAILED.path());
        }
    }
}