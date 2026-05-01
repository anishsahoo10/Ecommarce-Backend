import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Product routes
        server.createContext("/products", exchange -> {
            try {
                if (exchange.getRequestMethod().equals("POST")) {
                    ProductAPI.addProduct(exchange);
                } else {
                    ProductAPI.getProducts(exchange);
                }
            } catch (Exception e) { e.printStackTrace(); }
        });

        // Order route
        server.createContext("/orders", exchange -> {
            try {
                OrderAPI.placeOrder(exchange);
            } catch (Exception e) { e.printStackTrace(); }
        });

        server.start();
        System.out.println("Server started on http://localhost:8080");
    }
}
