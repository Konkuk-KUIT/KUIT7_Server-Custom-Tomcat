package webserver;

import db.MemoryUserRepository;
import db.Repository;
import http.util.HttpRequestUtils;
import http.util.IOUtils;
import model.User;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestHandler implements Runnable {

    Socket connection;
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());

    private final Repository repository = MemoryUserRepository.getInstance();

    public RequestHandler(Socket connection) {
        this.connection = connection;
    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! IP: " + connection.getInetAddress()
                + ", Port: " + connection.getPort());

        try (InputStream in = connection.getInputStream();
             OutputStream out = connection.getOutputStream()) {

            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            DataOutputStream dos = new DataOutputStream(out);

            String requestLine = br.readLine();
            if (requestLine == null) return;

            String method = requestLine.split(" ")[0];
            String url    = requestLine.split(" ")[1];

            int contentLength = 0;
            String cookieHeader = "";
            String line;
            while (!(line = br.readLine()).equals("")) {
                if (line.startsWith("Content-Length")) {
                    contentLength = Integer.parseInt(line.split(": ")[1].trim());
                }
                if (line.startsWith("Cookie")) {
                    cookieHeader = line.split(": ", 2)[1];
                }
            }

            if (method.equals("GET") && url.startsWith("/user/signup")) {
                handleGetSignup(url, dos);
                return;
            }

            if (method.equals("POST") && url.equals("/user/signup")) {
                handlePostSignup(br, dos, contentLength);
                return;
            }

            if (method.equals("POST") && url.equals("/user/login")) {
                handleLogin(br, dos, contentLength);
                return;
            }

            if (url.equals("/user/userList")) {
                handleUserList(dos, cookieHeader);
                return;
            }

            if (url.equals("/")) url = "/index.html";
            serveStaticFile(url, dos);

        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void handleGetSignup(String url, DataOutputStream dos) throws IOException {
        String queryString = url.contains("?") ? url.split("\\?", 2)[1] : "";
        Map<String, String> params = HttpRequestUtils.parseQueryParameter(queryString);
        saveUser(params);
        response302Header(dos, "/index.html");
    }

    private void handlePostSignup(BufferedReader br, DataOutputStream dos, int contentLength)
            throws IOException {
        String body = IOUtils.readData(br, contentLength);
        Map<String, String> params = HttpRequestUtils.parseQueryParameter(body);
        saveUser(params);
        response302Header(dos, "/index.html");
    }

    private void saveUser(Map<String, String> params) {
        User user = new User(
                params.get("userId"),
                params.get("password"),
                params.get("name"),
                params.get("email")
        );
        repository.addUser(user);
        log.info("User saved: " + user.getUserId());
    }

    private void handleLogin(BufferedReader br, DataOutputStream dos, int contentLength)
            throws IOException {
        String body = IOUtils.readData(br, contentLength);
        Map<String, String> params = HttpRequestUtils.parseQueryParameter(body);

        User user = repository.findUserById(params.get("userId"));
        if (user != null && user.getPassword().equals(params.get("password"))) {
            response302WithCookie(dos, "/index.html", "logined=true");
        } else {
            response302WithCookie(dos, "/user/login_failed.html", "logined=false");
        }
    }

    private void handleUserList(DataOutputStream dos, String cookieHeader) throws IOException {
        Map<String, String> cookies = HttpRequestUtils.parseQueryParameter(
                cookieHeader.replace("; ", "&")
        );
        if ("true".equals(cookies.get("logined"))) {
            serveStaticFile("/user/list.html", dos);
        } else {
            response302Header(dos, "/user/login.html");
        }
    }

    private void serveStaticFile(String url, DataOutputStream dos) throws IOException {
        File file = new File("./webapp" + url);
        if (file.exists()) {
            byte[] body = Files.readAllBytes(file.toPath());
            response200Header(dos, body.length, getContentType(url));
            responseBody(dos, body);
        } else {
            byte[] body = "404 Not Found".getBytes();
            response404Header(dos);
            responseBody(dos, body);
        }
    }

    private String getContentType(String url) {
        if (url.endsWith(".css"))  return "text/css";
        if (url.endsWith(".js"))   return "application/javascript";
        if (url.endsWith(".ico"))  return "image/x-icon";
        if (url.endsWith(".png"))  return "image/png";
        return "text/html;charset=utf-8";
    }

    //Response 헬퍼 메서드

    private void response200Header(DataOutputStream dos, int length, String contentType) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            dos.writeBytes("Content-Type: " + contentType + "\r\n");
            dos.writeBytes("Content-Length: " + length + "\r\n");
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

    private void response302WithCookie(DataOutputStream dos, String location, String cookie) {
        try {
            dos.writeBytes("HTTP/1.1 302 Found \r\n");
            dos.writeBytes("Location: " + location + "\r\n");
            dos.writeBytes("Set-Cookie: " + cookie + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response404Header(DataOutputStream dos) {
        try {
            dos.writeBytes("HTTP/1.1 404 Not Found \r\n");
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