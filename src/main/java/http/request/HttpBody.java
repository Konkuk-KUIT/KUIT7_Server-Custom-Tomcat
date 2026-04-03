package http.request;

import http.util.HttpRequestUtils;

import java.util.Map;

public class HttpBody {
    private String rawBody;
    private Map<String, String> parameters;

    public HttpBody(String body, Map<String, String> parameters) {
        this.rawBody = body;
        this.parameters = parameters;
    }

    public String getParameter(String name) {
        return parameters.get(name);
    }
}
