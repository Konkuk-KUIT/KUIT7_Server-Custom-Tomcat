package refactor;

import http.util.HttpRequestUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {

    private HttpStartLine startLine;
    private Map<String, String> headers = new HashMap<>();
    private String body;
    private Map<String, String> parameters = new HashMap<>();

    private HttpRequest(){}

        public static HttpRequest from(BufferedReader br) throws IOException{
            HttpRequest request = new HttpRequest();

            String startLine = br.readLine();
            request.startLine = HttpStartLine.from(startLine);


            String line;
            while(!(line = br.readLine()).isEmpty()){
                int idx = line.indexOf(":");
                String key = line.substring(0, idx);
                String value = line.substring(idx + 2);
                request.headers.put(key, value);
            }
            if(request.headers.containsKey("Content-Length")){
                int length = Integer.parseInt(request.headers.get("Content-Length"));

                char[] bodyChars = new char[length];
                br.read(bodyChars, 0, length);
                request.body = new String(bodyChars);

                request.parameters = HttpRequestUtils.parseQueryParameter(request.body);

            }
        return request;
    }
    public String getPath(){
        return startLine.getPath();
    }
    public String getMethod(){
        return startLine.getMethod();
    }
    public String getHeader(String key){
        return headers.get(key);
    }
    public String getBody(){
        return body;
    }
    public String getParameter(String key) {
        return parameters.get(key);
    }
}
