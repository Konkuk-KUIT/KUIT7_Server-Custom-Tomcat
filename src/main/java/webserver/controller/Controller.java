package webserver.controller;

import http.message.HttpRequest;
import http.message.HttpResponse;
import java.io.IOException;

public interface Controller {
  void execute(HttpRequest httpRequest, HttpResponse httpResponse) throws IOException;
}
