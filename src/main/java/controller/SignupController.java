package controller;

import db.MemoryUserRepository;
import http.util.HttpRequestUtils;
import model.User;
import refactor.HttpRequest;
import refactor.HttpResponse;

import java.util.Map;

public class SignupController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {

        if (!"POST".equals(request.getMethod())) {
            response.redirect("/user/signup.html");
            return;
        }

        Map<String, String> params = HttpRequestUtils.parseQueryParameter(request.getBody());

        User user = new User(
                params.get("userId"),
                params.get("password"),
                params.get("name"),
                params.get("email")
        );

        MemoryUserRepository.getInstance().addUser(user);

        response.redirect("/index.html");
    }
}
