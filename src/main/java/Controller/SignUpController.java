package Controller;

import db.MemoryUserRepository;
import http.HttpRequest;
import http.HttpResponse;
import http.Url;
import http.util.HttpRequestUtils;
import model.User;
import java.io.IOException;
import java.util.Map;


public class SignUpController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws IOException {

        String content = request.getContent();
        System.out.println("Content: " + content);

        Map<String, String> params = HttpRequestUtils.parseQueryParameter(content);

        MemoryUserRepository
                .getInstance()
                .addUser(new User(
                        params.get("userId"),
                        params.get("password"),
                        params.get("name"),
                        params.get("email")
                ));

        response.redirect(Url.INDEX.getHtml());
    }
}
