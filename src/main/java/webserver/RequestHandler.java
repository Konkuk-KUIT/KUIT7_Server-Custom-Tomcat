package webserver;

import db.MemoryUserRepository;
import http.util.HttpRequestUtils;
import model.User;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestHandler implements Runnable {
    Socket connection;
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());
    private static final String WEBAPP_PATH = "./webapp";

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
            DataOutputStream dos = new DataOutputStream(out);

            String requestLine = br.readLine();
            if (requestLine == null || requestLine.isEmpty()) return;

            String[] tokens = requestLine.split(" ");
            String method = tokens[0];
            String fullUrl = tokens[1]; // 쿼리스트링 포함된 URL

            // path와 queryString 분리
            String url = fullUrl.contains("?") ? fullUrl.split("\\?")[0] : fullUrl;
            String queryString = fullUrl.contains("?") ? fullUrl.split("\\?")[1] : "";

            String line;
            while (!(line = br.readLine()).equals("")) { }

            // GET /user/signup → 쿼리스트링으로 회원가입
            if (method.equals("GET") && url.equals("/user/signup")) {
                Map<String, String> params = HttpRequestUtils.parseQueryParameter(queryString);
                User user = new User(
                        params.get("userId"),
                        params.get("password"),
                        params.get("name"),
                        params.get("email")
                );
                MemoryUserRepository.getInstance().addUser(user);
                log.log(Level.INFO, "회원가입 완료: " + user.getUserId());
                response302Header(dos, "/index.html");
                return;
            }

            if (url.equals("/") || url.equals("/index.html")) {
                byte[] body = Files.readAllBytes(Paths.get(WEBAPP_PATH + "/index.html"));
                response200Header(dos, body.length, "text/html");
                responseBody(dos, body);
            } else if (url.endsWith(".html")) {
                byte[] body = Files.readAllBytes(Paths.get(WEBAPP_PATH + url));
                response200Header(dos, body.length, "text/html");
                responseBody(dos, body);
            }

        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response200Header(DataOutputStream dos, int lengthOfBodyContent, String contentType) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            dos.writeBytes("Content-Type: " + contentType + ";charset=utf-8\r\n");
            dos.writeBytes("Content-Length: " + lengthOfBodyContent + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response302Header(DataOutputStream dos, String location) {
        try {
            dos.writeBytes("HTTP/1.1 302 Found \r\n");
            dos.writeBytes("Location: " + location + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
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
}