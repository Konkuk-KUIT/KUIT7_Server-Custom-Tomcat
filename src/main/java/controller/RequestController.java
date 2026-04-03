package controller;

import http.request.HttpRequest;
import http.response.HttpResponse;

public interface RequestController {
    void execute(HttpRequest request, HttpResponse response) throws Exception;
}
