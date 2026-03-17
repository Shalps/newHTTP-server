import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        final var server = new Server();


        server.addHandler("GET", "/messages", new HandlerAll() {
            @Override
            public void handle(Request request, BufferedOutputStream responseStream) throws IOException {
                server.sendResponse(responseStream,200,"OK","text/plain","OK".getBytes());
//                http://localhost:9999/messages?first=10&first=20
                System.out.println(request.getPath());
                System.out.println(request.getQueryString());
                System.out.println(request.getQueryParams());
                System.out.println(request.getQueryParam("first"));
            }
        });
        server.addHandler("POST", "/messages", new HandlerAll() {
            @Override
            public void handle(Request request, BufferedOutputStream responseStream) throws IOException {
                server.sendResponse(responseStream,201,"OK","text/plain","OK".getBytes());
            }
        } );

        server.listen(9999);
    }
}

