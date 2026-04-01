package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;

public class NotFoundController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) {
        response.notFound();
    }
}
