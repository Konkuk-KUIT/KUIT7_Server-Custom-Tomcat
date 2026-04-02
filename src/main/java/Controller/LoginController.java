package Controller;

import db.MemoryUserRepository;
import http.HttpRequest;
import http.HttpResponse;
import http.Url;
import http.util.HttpRequestUtils;
import model.User;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;

public class LoginController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws IOException {

        String content = request.getContent();

        Map<String, String> params = HttpRequestUtils.parseQueryParameter(content);

        String loginId = params.get("userId");
        String password = params.get("password");

        System.out.println(loginId + ":" + password);

        Collection<User> userList = MemoryUserRepository.getInstance().findAll();

        for(User user : userList) {
            if(loginId.equals(user.getUserId()) && password.equals(user.getPassword())) {
                response.redirect(Url.INDEX.getHtml(), true);
                return;
            }
        }
        response.redirect(Url.LOGIN_FAILED.getHtml());
    }
}
