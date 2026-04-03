package controller;

import db.MemoryUserRepository;
import http.URL;
import http.request.HttpRequest;
import http.response.HttpResponse;
import model.User;

public class LoginController implements RequestController {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        String userId = request.getParameter("userId");
        String password = request.getParameter("password");

        User originUser = MemoryUserRepository.getInstance().findUserById(userId);

        if (originUser != null) {
            if (originUser.getPassword().equals(password)) {
                response.addHeader("Set-Cookie", "logined=true; Path=/");
                response.redirect(URL.HOME.toString());
            }
        } else {
            response.redirect(URL.HOME.toString());
        }
    }
}
