import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private final ExecutorService threadPool = Executors.newFixedThreadPool(64);
    private final Map<String, Map<String, HandlerAll>> handlers = new ConcurrentHashMap<>();




    public void listen(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (!Thread.currentThread().isInterrupted()) {
                 try {
                     Socket socket= serverSocket.accept();
                     threadPool.submit(() -> handleClient(socket));
                 } catch (IOException e) {
                     throw new RuntimeException(e);
                 }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }finally {
            threadPool.shutdown();
        }

    }

    private void handleClient(Socket socket) {
        try (socket;
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedOutputStream out = new BufferedOutputStream(socket.getOutputStream())) {
            Request request = parseRequest(in);
            if (request==null){
                sendResponse(out,404,"Bad Request","text/plain","Bad Request".getBytes());
                return;
            }

            HandlerAll handler =handlers.getOrDefault(request.getMethod(),new ConcurrentHashMap<>()).get(request.getPath());

            if (handler!=null){
                handler.handle(request,out);
            }else sendResponse(out,404, "Bad request","text/plain","Bad Request".getBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void addHandler(String method, String path, HandlerAll handler) {
        handlers.computeIfAbsent(method, k -> new ConcurrentHashMap<>()).put(path,handler);
    }

    private Request parseRequest(BufferedReader in) throws IOException {
        String requestLine = in.readLine();
        if (requestLine == null || requestLine.isEmpty()) {
            throw new IOException("Empty request");
        }

        String[] parts = requestLine.split(" ");
        String method = parts[0];
        String path = parts[1];
        Map<String, String> headers = new HashMap<>();
        String line;
        while (!(line = in.readLine()).isEmpty()) {
            int separator = line.indexOf(":");
            String key = line.substring(0, separator).trim();
            String value = line.substring(separator + 1).trim();
            headers.put(key, value);
        }

        String body=null;
        if (headers.containsKey("Content-Length")) {
            int contentLength = Integer.parseInt(headers.get("Content-Length"));
            if (contentLength > 0) {
                char[] bodys = new char[contentLength];
                int read = 0;
                while (read < contentLength) {
                    int r = in.read(bodys, read, contentLength - read);
                    if (r == -1) {
                        break;
                    }
                    read += r;
                }
                body = new String(bodys, 0, read);
            }
        }
        return new Request(method,path,headers, body);
    }

         private void sendResponse(BufferedOutputStream outputStream, int statusCode,String statusText,String contentType,byte[] contentLength) throws IOException {
             String response = "HTTP/1.1" +statusCode+" "+statusText+"\r\n" +
                     "Content-Type: " + contentType + "\r\n" +
                     "Content-Length: " + contentLength.length + "\r\n" +
                     "Connection: close\r\n" +
                     "\r\n";
                    outputStream.write(response.getBytes());
                    outputStream.flush();
         }
}

