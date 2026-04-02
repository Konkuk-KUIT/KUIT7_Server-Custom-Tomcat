package webserver;

import controller.Controller;
import refactor.HttpRequest;
import refactor.HttpResponse;
import refactor.RequestMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestHandler implements Runnable {

    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());
    private final Socket connection;

    // Controller 매핑
    private final RequestMapper mapper = new RequestMapper();

    public RequestHandler(Socket connection) {
        this.connection = connection;

    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! Connected IP : "
                + connection.getInetAddress() + ", Port : " + connection.getPort());

        try (InputStream in = connection.getInputStream();
             OutputStream out = connection.getOutputStream()) {

            BufferedReader br = new BufferedReader(new InputStreamReader(in));

            HttpRequest request = HttpRequest.from(br);
            HttpResponse response = new HttpResponse(out);

            // query string 제거
            String path = request.getPath().split("\\?")[0];

            // Controller 찾기
            Controller controller = mapper.getController(path);

            if (controller != null) {
                try {
                    controller.execute(request, response);
                } catch (Exception e) {
                    log.log(Level.SEVERE, e.getMessage());
                }
                return;
            }

            // 정적 리소스 처리
            response.forward(path);

        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }
}
