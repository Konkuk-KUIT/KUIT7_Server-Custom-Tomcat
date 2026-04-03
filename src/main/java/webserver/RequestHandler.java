package webserver;

import Controller.Controller;
import Controller.CreateUserController;
import Controller.ListUserController;
import Controller.LoginController;
import db.MemoryUserRepository;
import http.util.HttpRequest;
import http.util.HttpResponse;
import model.User;

import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;


public class RequestHandler implements Runnable{
    Socket connection;
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());
    private static final Map<String, Controller> controllerMap = new HashMap<>();
    static {
        // 서버 시작 시 딱 한 번 지도를 그려둡니다.
        controllerMap.put("/user/signup", new CreateUserController());
        controllerMap.put("/user/login", new LoginController());
        controllerMap.put("/user/userList", new ListUserController());
    }

    public RequestHandler(Socket connection) {
        this.connection = connection;
    }


    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! Connected IP : " + connection.getInetAddress() + ", Port : " + connection.getPort());
        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            DataOutputStream dos = new DataOutputStream(out);

            HttpRequest request = HttpRequest.from(br);
            if (request == null) return;
            HttpResponse response = new HttpResponse(out);

            String path = request.getPath();
            log.log(Level.INFO, "Request Path : " + path);

            Controller controller = controllerMap.get(path);


            if (controller != null) {
                // 3. 담당자가 있으면 일을 시킵니다.
                controller.service(request, response);
            } else {
                // 4. 담당자가 없으면(일반 파일) 직접 처리합니다.
                response.forward(getDefaultPath(path));
            }

            response.process();


        } catch (IOException e) {
            log.log(Level.SEVERE,e.getMessage());
        }
    }

    private void responseBody(DataOutputStream dos, byte[] body) {
        try {
            dos.write(body, 0, body.length);
            dos.flush();
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private String getDefaultPath(String path) {
        if (path.equals("/")) return "/index.html";
        return path;
    }

    private boolean isLogined(String cookieHeader) {
        return cookieHeader != null && cookieHeader.contains("logined=true");
    }

}