package http.request;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpHeaders {
    private final Map<String, String> headers = new HashMap<>();

    public HttpHeaders(BufferedReader br) throws IOException {
        String line;
        while (!(line = br.readLine()).equals("")) {
            String[] parts = line.split(": ", 2);
            if (parts.length == 2) {
                headers.put(parts[0], parts[1]);
            }
        }
    }

    public String getHeader(String key) {
        return headers.getOrDefault(key, "");
    }

    public int getContentLength() {
        String val = headers.get("Content-Length");
        return val != null ? Integer.parseInt(val) : 0;
    }
}