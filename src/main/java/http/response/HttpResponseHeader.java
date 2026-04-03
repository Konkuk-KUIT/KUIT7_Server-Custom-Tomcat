package http.response;

import enums.HttpHeader;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponseHeader {

    private final Map<String, String> headers = new LinkedHashMap<>();

    public void set(HttpHeader key, String value) {
        headers.put(key.getValue(), value);
    }

    public void writeTo(DataOutputStream dos) throws IOException {
        for (Map.Entry<String, String> e : headers.entrySet()) {
            dos.writeBytes(e.getKey() + ": " + e.getValue() + "\r\n");
        }
        dos.writeBytes("\r\n");
    }
}