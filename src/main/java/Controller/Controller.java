package Controller;

import http.util.HttpRequest;
import http.util.HttpResponse;

public interface Controller {
    void service(HttpRequest request, HttpResponse response);
}
