package controller;

import db.MemoryUserRepository;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;
import http.util.HttpMethod;
import http.util.UrlPath;
import http.util.UserQueryKey;

import java.util.Map;

public class SignUpController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception {
        String data;

        if (HttpMethod.GET.name().equals(request.getMethod())) {
            String url = request.getUrl();
            data = url.substring(url.indexOf("?") + 1);
        } else {
            data = request.getBody();
        }

        Map<String, String> params = HttpRequestUtils.parseQueryParameter(data);

        User user = new User(
                params.get(UserQueryKey.USER_ID.key()),
                params.get(UserQueryKey.PASSWORD.key()),
                params.get(UserQueryKey.NAME.key()),
                params.get(UserQueryKey.EMAIL.key())
        );

        MemoryUserRepository.getInstance().addUser(user);
        response.redirect(UrlPath.INDEX.path());
    }
}