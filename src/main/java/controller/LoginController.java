package controller;

import db.MemoryUserRepository;
import enums.UserField;
import http.request.HttpRequest;
import http.response.HttpResponse;
import model.User;

import java.util.Map;

public class LoginController implements Controller {

    private final MemoryUserRepository repository = MemoryUserRepository.getInstance();

    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        Map<String, String> params = request.getParams();
        String userId   = params.get(UserField.USER_ID.getKey());
        String password = params.get(UserField.PASSWORD.getKey());

        User user = repository.findUserById(userId);
        if (user != null && user.getPassword().equals(password)) {
            response.redirectWithCookie("/index.html", "logined=true");
        } else {
            response.redirectWithCookie("/user/login_failed.html", "logined=false");
        }
    }
}