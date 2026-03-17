import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.net.URLEncodedUtils;

import java.nio.charset.StandardCharsets;
import java.util.*;

public class Request {
    private final String method;
    private final String path;
    private final Map<String, String> headers;
    private final String body;
    private final String queryString;
    private final Map<String, List<String>> queryParams;

    public List<String> getQueryParams() {
        return new ArrayList<>(queryParams.keySet());
    }

    public List<String> getQueryParam(String param) {
        List<String> params = queryParams.get(param);

        if (params != null) {
            return params;
        }else return Collections.emptyList();
    }

    public String getQueryString() {
        return queryString;
    }
//    public List<String> getQueryParam()

    public Request(String method, String fullpath, Map<String, String> headers, String body) {
        this.method = method;

        this.headers = headers;
        this.body = body;

        int qIndex = fullpath.indexOf("?");
        if (qIndex != -1) {
            this.path = fullpath.substring(0, qIndex);
            this.queryString = fullpath.substring(qIndex + 1);
            this.queryParams = parseQueryString(queryString);
        } else {
            this.path = fullpath;
            this.queryString = null;
            this.queryParams = Collections.emptyMap();
        }


    }

    private Map<String, List<String>> parseQueryString(String queryString) {
        Map<String, List<String>> params = new HashMap<>();
        List<NameValuePair> parse = URLEncodedUtils.parse(queryString, StandardCharsets.UTF_8);
        for (NameValuePair pair : parse) {
            params.computeIfAbsent(pair.getName(), k -> new ArrayList<>()).add(pair.getValue());
        }
        return params;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }
}
