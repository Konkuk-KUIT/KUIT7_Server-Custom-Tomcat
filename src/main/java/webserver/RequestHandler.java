package webserver;

import http.request.HttpRequest;
import http.response.HttpResponse;

import java.io.*;
import java.net.Socket;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestHandler implements Runnable {

    Socket connection;
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());

    public RequestHandler(Socket connection) {
        this.connection = connection;
    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! IP: " + connection.getInetAddress()
                + ", Port: " + connection.getPort());

        try (InputStream in  = connection.getInputStream();
             OutputStream out = connection.getOutputStream()) {

            BufferedReader   br  = new BufferedReader(new InputStreamReader(in));
            DataOutputStream dos = new DataOutputStream(out);

            HttpRequest  httpRequest  = HttpRequest.from(br);   // 파싱 책임 위임
            HttpResponse httpResponse = new HttpResponse(dos);  // 응답 책임 위임

            new RequestMapper(httpRequest, httpResponse).proceed(); // 라우팅 + 실행 위임

        } catch (Exception e) {
            log.log(Level.SEVERE, e.getMessage());
            System.out.println(Arrays.toString(e.getStackTrace()));
        }
    }
}