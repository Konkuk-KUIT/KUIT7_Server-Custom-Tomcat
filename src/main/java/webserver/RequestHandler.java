package webserver;

import db.MemoryUserRepository;
import http.util.HttpRequestUtils;
import http.util.IOUtils;
import model.User;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.Arrays;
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
        try (InputStream in = connection.getInputStream(); OutputStream out = connection.getOutputStream()) {
            BufferedReader br = new BufferedReader(new InputStreamReader(in));

            DataOutputStream dos = new DataOutputStream(out);

            String line = br.readLine();
            if (line == null) return;

            String[] tokens = line.split(" ");
            String method = tokens[0];
            String path = tokens[1];
            log.log(Level.INFO, Arrays.toString(tokens));



            if (path.equals("/")) {
                path = "/index.html";
            } else if (path.startsWith("/user/signup")) {
                int contentLength = 0;
                while (!line.equals("")) {
                    line = br.readLine();
                    if (line.startsWith("Content-Length")) {
                        contentLength = Integer.parseInt(line.split(": ")[1]);
                    }
                }
                Map<String, String> params = null;
                if (contentLength > 0) {
                    String queryString = IOUtils.readData(br, contentLength);
                    params = HttpRequestUtils.parseQueryParameter(queryString);
                    User user = new User(params.get("userId"), params.get("password"), params.get("name"), params.get("email"));
                    MemoryUserRepository.getInstance().addUser(user);
                }

                path = "/index.html";

                log.log(Level.INFO, "회원가입완료", params.get("name"));
            }


            File file = new File("./webapp" + path);
            if (file.exists()) {

                byte[] body = Files.readAllBytes(file.toPath());
                response200Header(dos, body.length);
                responseBody(dos, body);

            } else {
                byte[] body = "404 Not Found".getBytes();
                responseBody(dos, body);
            }


        } catch (IOException e) {
            log.log(Level.SEVERE,e.getMessage());
        }
    }

    private void response200Header(DataOutputStream dos, int lengthOfBodyContent) {
        try {
            dos.writeBytes("HTTP/1.1 200 OK \r\n");
            dos.writeBytes("Content-Type: text/html;charset=utf-8\r\n");
            dos.writeBytes("Content-Length: " + lengthOfBodyContent + "\r\n");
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