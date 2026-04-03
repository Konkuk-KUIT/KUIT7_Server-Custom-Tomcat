package http.constant;

public enum HttpMethod {
  GET("GET"),
  POST("POST"),
  PUT("PUT"),
  DELETE("DELETE");

  private final String value;

  HttpMethod(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  public boolean isEqual(String method) {
    return this.value.equals(method);
  }
}
