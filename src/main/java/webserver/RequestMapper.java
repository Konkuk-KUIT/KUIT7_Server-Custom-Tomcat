package webserver;

import controller.*;
import http.HttpRequest;
import http.HttpResponse;

public class RequestMapper {

    private HttpRequest httpRequest;
    private HttpResponse httpResponse;
    private Controller controller = new ForwardController();

    public RequestMapper(HttpRequest httpRequest, HttpResponse httpResponse){
        this.httpRequest = httpRequest;
        this.httpResponse = httpResponse;
    }


    public void getController(){
        String method = httpRequest.getMethod();
        String URI = httpRequest.getPath();

        if (httpRequest.getMethod().equals("GET") && httpRequest.getPath().endsWith(".html")) {
            controller = new ForwardController();
        }

        if (URI.endsWith(".css")){
            controller = new CssController();
        }

        if (URI.startsWith("/user/signup")){
            controller = new SignUpController();
        }

        if (method.equals("POST") && URI.startsWith("/user/login")){
            controller = new LoginController();
        }

        if (URI.startsWith("/user/userList")){
            controller = new ListController();
        }

    }

    public void proceed(){
        getController();
        controller.execute(httpRequest, httpResponse);
    }


}
