package controller;

import db.MemoryUserRepository;
import http.request.HttpRequest;
import http.response.HttpResponse;
import model.User;
import http.enums.HttpHeader;

import java.util.Map;

public class LoginController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        Map<String, String> params = http.util.HttpRequestUtils.parseQueryParameter(request.getBody());
        String userId = params.getOrDefault("userId", "");
        String password = params.getOrDefault("password", "");
        User user = MemoryUserRepository.getInstance().findUserById(userId);
        if (user != null && user.getPassword().equals(password)) {
            response.addHeader(HttpHeader.SET_COOKIE, "logined=true");
            response.redirect("/index.html");
        } else {
            response.redirect("/user/login_failed.html");
        }
    }
}
