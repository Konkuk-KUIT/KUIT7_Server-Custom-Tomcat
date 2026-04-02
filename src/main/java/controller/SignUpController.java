package controller;

import db.MemoryUserRepository;
import http.enums.HttpMethod;
import http.enums.UserQueryKey;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;

import java.util.Map;

public class SignUpController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        // GET이면 queryString, POST이면 body에서 파라미터 추출
        String queryString = request.getMethod() == HttpMethod.GET
                ? request.getQueryString()
                : request.getBody();

        Map<String, String> params = HttpRequestUtils.parseQueryParameter(queryString);
        User user = new User(
                params.get(UserQueryKey.USER_ID.getKey()),
                params.get(UserQueryKey.PASSWORD.getKey()),
                params.get(UserQueryKey.NAME.getKey()),
                params.get(UserQueryKey.EMAIL.getKey())
        );
        MemoryUserRepository.getInstance().addUser(user);
        response.redirect("/index.html");
    }
}