package webserver;

import db.MemoryUserRepository;
import http.util.IOUtils;
import model.User;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestHandler implements Runnable {
    Socket connection;
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());
    private static final String DEFAULT_PATH = "./webapp";

    public RequestHandler(Socket connection) {
        this.connection = connection;
    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! Connected IP : " + connection.getInetAddress() + ", Port : " + connection.getPort());
        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            DataOutputStream dos = new DataOutputStream(out);

            String startLine = br.readLine();

            String[] tokens = startLine.split(" ");
            byte[] body;
            if (tokens[0].equals("GET")) {
                String path = tokens[1];

                if (path.equals("/")) path = "/index.html";

                if (path.endsWith(".css")) {
                    path = "/css/sytle.css";
                    File file = new File(DEFAULT_PATH + path);

                    if (file.exists() && file.isFile())
                        body = Files.readAllBytes(file.toPath());
                    else
                        body = "404 Not Found".getBytes();

                    response200Header(dos, body.length, true);
                    responseBody(dos, body);
                }

                if (path.startsWith("/user/signup")) {
                    String[] pathAndQuery = tokens[1].split("\\?");
                    String[] rawUserInformation = pathAndQuery[1].split("&");

                    Map<String, String> userInformations = new HashMap<>();
                    for (var s : rawUserInformation) {
                        String[] userData = s.split("=");
                        userInformations.put(userData[0], userData[1]);
                    }

                    User user = new User(
                            userInformations.get("userId"),
                            userInformations.get("password"),
                            userInformations.get("name"),
                            userInformations.get("email")
                    );

                    MemoryUserRepository.getInstance().addUser(user);

                    path = "/index.html";
                    File file = new File(DEFAULT_PATH + path);

                    if (file.exists() && file.isFile())
                        body = Files.readAllBytes(file.toPath());
                    else
                        body = "404 Not Found".getBytes();

                    response302Header(dos, path, false);
                    responseBody(dos, body);

                } else if (path.equals("/user/list.html")) {
                    boolean isLoggedIn = false;
                    while ((startLine = br.readLine()) != null && !startLine.isEmpty()) {
                        if (startLine.startsWith("Cookie:")) {
                            String[] rawCookies = startLine.split(";");
                            for (var rawCookie : rawCookies) {
                                String[] cookie = rawCookie.split("=");
                                if (cookie[0].trim().equals("logined")) {
                                    if (cookie[1].trim().equals("true")) {
                                        isLoggedIn = true;
                                    }
                                }
                            }
                        }
                    }
                    if (isLoggedIn) {
                        File file = new File(DEFAULT_PATH + path);

                        if (file.exists() && file.isFile())
                            body = Files.readAllBytes(file.toPath());
                        else
                            body = "404 Not Found".getBytes();

                        response200Header(dos, body.length, false);
                        responseBody(dos, body);
                    } else {
                        path = "/user/login.html";
                        response302Header(dos, path, false);
                    }
                } else {
                    File file = new File(DEFAULT_PATH + path);

                    if (file.exists() && file.isFile())
                        body = Files.readAllBytes(file.toPath());
                    else
                        body = "404 Not Found".getBytes();

                    response200Header(dos, body.length, false);
                    responseBody(dos, body);
                }

                while ((startLine = br.readLine()) != null && !startLine.isEmpty())
                    ;

            }

            if (tokens[0].equals("POST")) {
                String path = tokens[1];

                int length = 0;
                while ((startLine = br.readLine()) != null && !startLine.isEmpty()) {
                    if (startLine.startsWith("Content-Length"))
                        length = Integer.parseInt(startLine.split(": ")[1].trim());
                }
                String line = IOUtils.readData(br, length);
                String[] rawPost = line.split("&");

                if (path.equals("/user/login")) {
                    String inputId = rawPost[0].split("=")[1];
                    String inputPw = rawPost[1].split("=")[1];
                    User user = MemoryUserRepository.getInstance().findUserById(inputId);

                    if (user == null || !user.getPassword().equals(inputPw)) {
                        path = "/user/login_failed.html";
                        File file = new File(DEFAULT_PATH + path);


                        if (file.exists() && file.isFile())
                            body = Files.readAllBytes(file.toPath());
                        else
                            body = "404 Not Found".getBytes();

                        response302Header(dos, "Http://localhost" + path, false);
                        responseBody(dos, body);
                    } else {
                        path = "/index.html";
                        File file = new File(DEFAULT_PATH + path);

                        if (file.exists() && file.isFile())
                            body = Files.readAllBytes(file.toPath());
                        else
                            body = "404 Not Found".getBytes();

                        response302Header(dos, "Http://localhost" + path, true);
                        responseBody(dos, body);
                    }

                } else if (path.equals("/user/signup")) {
                    Map<String, String> userInformations = new HashMap<>();
                    for (var s : rawPost) {
                        String[] userData = s.split("=");
                        userInformations.put(userData[0], userData[1]);
                    }

                    User user = new User(
                            userInformations.get("userId"),
                            userInformations.get("password"),
                            userInformations.get("name"),
                            userInformations.get("email")
                    );

                    MemoryUserRepository.getInstance().addUser(user);

                    path = "/index.html";
                    File file = new File(DEFAULT_PATH + path);

                    if (file.exists() && file.isFile())
                        body = Files.readAllBytes(file.toPath());
                    else
                        body = "404 Not Found".getBytes();

                    response302Header(dos, "Http://localhost" + path, false);
                    responseBody(dos, body);
                }
            }


        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response200Header(DataOutputStream dos, int lengthOfBodyContent, boolean isCss) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            if (isCss) {
                dos.writeBytes("Accept: text/css, */*;q=0.1 \r\n");
                dos.writeBytes("Content-Type: text/css;charset=utf-8\r\n");
            } else {
                dos.writeBytes("Content-Type: text/html;charset=utf-8\r\n");
            }

            dos.writeBytes("Content-Length: " + lengthOfBodyContent + "\r\n");
            dos.writeBytes("\r\n");
        } catch (IOException e) {
            log.log(Level.SEVERE, e.getMessage());
        }
    }

    private void response302Header(DataOutputStream dos, String path, boolean isLogined) {
        try {
            var now = ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME);

            dos.writeBytes("HTTP/1.1 302 Found \r\n");
            dos.writeBytes("Date: " + now + "\r\n");
            dos.writeBytes("Content-Length: 0\r\n");
            dos.writeBytes("Location: " + path + "\r\n");
            if (isLogined) {
                dos.writeBytes("Set-Cookie: logined=true; Path=/ \r\n");
            }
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