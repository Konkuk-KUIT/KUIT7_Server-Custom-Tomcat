package Controller;

import http.HttpRequest;
import http.HttpResponse;
import http.Url;

import java.io.IOException;

public class ListController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws IOException {
        if(request.getHeaders().checkLogin()) {
            response.redirect(Url.USER_LIST.getHtml());
            return;
        }
        response.redirect(Url.LOGIN_FORM.getHtml());
    }
}
