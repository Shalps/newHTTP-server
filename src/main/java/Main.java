import java.io.BufferedOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {

        final var server = new Server();
        // код инициализации сервера (из вашего предыдущего ДЗ)

        server.addHandler("GET", "/messages", new HandlerAll() {
            @Override
            public void handle(Request request, BufferedOutputStream responseStream) throws IOException {
                String response = "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/plain; charset=utf-8\r\n" +
                        "Content-Length: 13\r\n" +
                        "\r\n" +
                        "Hello, World!";
                responseStream.write(response.getBytes(StandardCharsets.UTF_8));
                responseStream.flush();
            }
        });
        server.addHandler("POST", "/messages", new HandlerAll() {
            @Override
            public void handle(Request request, BufferedOutputStream responseStream) throws IOException {
                String response = "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/plain; charset=utf-8\r\n" +
                        "Content-Length: 13\r\n" +
                        "\r\n" +
                        "Create";
                responseStream.write(response.getBytes(StandardCharsets.UTF_8));
                responseStream.flush();
            }
        } );

        server.listen(9999);
    }
}

