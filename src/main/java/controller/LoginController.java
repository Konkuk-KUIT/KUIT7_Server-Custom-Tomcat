package controller;

import db.MemoryUserRepository;
import http.util.HttpRequest;
import http.util.HttpResponse;
import model.User;

public class LoginController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        User user = MemoryUserRepository.getInstance().findUserById(request.getBody("userId"));
        if (user != null && user.getPassword().equals(request.getBody("password"))) {
            response.addHeader("Set-Cookie", "logined=true; Path=/");
            response.sendRedirect("/index.html");
        } else {
            response.sendRedirect("/user/login_failed.html");
        }
    }
}
