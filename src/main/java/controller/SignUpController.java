package controller;

import db.MemoryUserRepository;
import enums.UserField;
import http.request.HttpRequest;
import http.response.HttpResponse;
import model.User;

import java.util.Map;

public class SignUpController implements Controller {

    private final MemoryUserRepository repository = MemoryUserRepository.getInstance();

    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        Map<String, String> params = request.getParams();
        User user = new User(
                params.get(UserField.USER_ID.getKey()),
                params.get(UserField.PASSWORD.getKey()),
                params.get(UserField.NAME.getKey()),
                params.get(UserField.EMAIL.getKey())
        );
        repository.addUser(user);
        response.redirect("/index.html");
    }
}