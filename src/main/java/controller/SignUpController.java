package controller;

import db.Repository;
import http.HttpMethod;
import http.RoutePath;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;
import model.UserQueryKey;

import java.util.Map;

public class SignUpController implements Controller {
    private final Repository repository;

    public SignUpController(Repository repository) {
        this.repository = repository;
    }

    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        String source = request.getMethod() == HttpMethod.GET ? request.getQueryString() : request.getBody();
        Map<String, String> params = HttpRequestUtils.parseQueryParameter(source);

        String userId = params.get(UserQueryKey.USER_ID.value());
        String password = params.get(UserQueryKey.PASSWORD.value());
        String name = params.get(UserQueryKey.NAME.value());
        String email = params.get(UserQueryKey.EMAIL.value());

        if (userId != null && password != null && name != null && email != null) {
            repository.addUser(new User(userId, password, name, email));
        }

        response.redirect(RoutePath.INDEX.value());
    }
}
