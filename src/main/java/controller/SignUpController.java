package controller;

import db.MemoryUserRepository;
import http.URL;
import http.request.HttpRequest;
import http.response.HttpResponse;
import model.User;

public class SignUpController implements RequestController {


    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        String userId = request.getParameter("userId");
        String password = request.getParameter("password");
        String name = request.getParameter("name");
        String email = request.getParameter("email");

        // TODO 입력 검증 필요

        User user = new User(userId, password, name, email);

        MemoryUserRepository.getInstance().addUser(user);

        response.redirect(URL.HOME.toString());
    }
}
