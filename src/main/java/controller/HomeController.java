package controller;

import refactor.HttpRequest;
import refactor.HttpResponse;

public class HomeController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws Exception{
        response.forward("/index.html");
    }
}
