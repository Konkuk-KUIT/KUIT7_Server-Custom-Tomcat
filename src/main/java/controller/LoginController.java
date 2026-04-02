package controller;

import db.MemoryUserRepository;
import http.util.HttpRequestUtils;
import model.User;
import refactor.HttpRequest;
import refactor.HttpResponse;

import java.util.Map;

public class LoginController implements Controller{
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception{

            Map<String, String> params = HttpRequestUtils.parseQueryParameter(request.getBody());

            String userId = params.get("userId");
            String password = params.get("password");

            User user = MemoryUserRepository.getInstance().findUserById(userId);

            if (user != null && user.getPassword().equals(password)) {
                response.redirectWithCookie("/index.html", "logined=true; Path=/");
            } else {
                response.redirect("/user/login_failed.html");
            }
            return;
        }
    }

