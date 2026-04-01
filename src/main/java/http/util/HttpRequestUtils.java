package http.util;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class HttpRequestUtils {
    public static Map<String, String> parseQueryParameter(String queryString) {
        try {
            if (queryString == null || queryString.isEmpty()) {
                return new HashMap<>();
            }

            String[] queryStrings = queryString.split("&");

            return Arrays.stream(queryStrings)
                    .map(q -> q.split("=", 2))
                    .filter(queries -> queries.length == 2)
                    .collect(Collectors.toMap(
                            queries -> decode(queries[0]),
                            queries -> decode(queries[1]),
                            (left, right) -> right
                    ));
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}