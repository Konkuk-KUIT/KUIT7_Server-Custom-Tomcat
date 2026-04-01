package webserver;

import controller.Controller;
import controller.RequestMapping;
import db.MemoryUserRepository;
import enums.HttpHeader;
import enums.HttpMethod;
import enums.HttpStatus;
import enums.UserQueryKey;
import http.request.HttpRequest;
import http.response.HttpResponse;
import http.util.HttpRequestUtils;
import model.User;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestHandler implements Runnable{
    Socket connection;
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());

    public RequestHandler(Socket connection) {
        this.connection = connection;
    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! Connected IP : " + connection.getInetAddress() + ", Port : " + connection.getPort());
        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()){
            BufferedReader br = new BufferedReader(new InputStreamReader(in));

            HttpRequest request = HttpRequest.from(br);
            HttpResponse response = new HttpResponse(out);

            String url = request.getUrl();
            log.log(Level.INFO, "Request Line : " + request.getMethod() + " " + url);

            Controller controller = RequestMapping.getController(url);

            if (controller != null) {
                controller.execute(request, response);
            } else {
                response.forward(url);
            }

        } catch (IllegalArgumentException e) {
            log.log(Level.WARNING, "잘못된 HTTP 요청: " + e.getMessage());
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }
}