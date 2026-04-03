package webserver.controller;

import http.message.HttpRequest;
import http.message.HttpResponse;
import java.io.IOException;

public class ForwardController implements Controller {
  @Override
  public void execute(HttpRequest httpRequest, HttpResponse httpResponse) throws IOException {
    httpResponse.forward(httpRequest.getUrl());
  }
}
