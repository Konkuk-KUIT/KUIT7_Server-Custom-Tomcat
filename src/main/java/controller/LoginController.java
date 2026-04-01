package controller;

import db.MemoryUserRepository;
import http.util.HttpRequestUtils;
import model.User;
import http.HttpRequest;
import http.HttpResponse;

import java.util.Map;

public class LoginController implements Controller{

    @Override
    public void execute(HttpRequest httpRequest, HttpResponse httpResponse) {

        MemoryUserRepository repository = MemoryUserRepository.getInstance();
        String body = httpRequest.getBody();

        Map<String, String> userMap = HttpRequestUtils.parseQueryParameter(body);
        String id = userMap.get("userId");
        String password = userMap.get("password");

        User user = repository.findUserById(id);
        String userPassword = user.getPassword();

        //user의 password가 일치하는지 검사
        if (user != null && password.equals(userPassword)){
            httpResponse.loginSuccess();
        }
        else{
            httpResponse.loginFailed();
        }
    }
}
