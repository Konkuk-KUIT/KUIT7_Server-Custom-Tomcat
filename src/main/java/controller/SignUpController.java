package controller;

import db.MemoryUserRepository;
import http.util.HttpRequest;
import http.util.HttpResponse;
import model.User;

public class SignUpController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        User user = new User(
                request.getBody("userId"),
                request.getBody("password"),
                request.getBody("name"),
                request.getBody("email")
        );
        MemoryUserRepository.getInstance().addUser(user);
        response.sendRedirect("/index.html");
    }
}
