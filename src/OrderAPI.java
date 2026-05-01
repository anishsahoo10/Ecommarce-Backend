import com.sun.net.httpserver.HttpExchange;
import java.sql.*;

public class OrderAPI {

    // POST /orders - place order
    public static void placeOrder(HttpExchange exchange) throws Exception {
        String body = new String(exchange.getRequestBody().readAllBytes());
        // body format: productId=1&quantity=2
        String[] params = body.split("&");
        int productId = Integer.parseInt(params[0].split("=")[1]);
        int quantity = Integer.parseInt(params[1].split("=")[1]);

        Connection conn = DBConnection.getConnection();

        // check stock
        PreparedStatement check = conn.prepareStatement(
            "SELECT quantity FROM products WHERE id = ?"
        );
        check.setInt(1, productId);
        ResultSet rs = check.executeQuery();

        if (rs.next()) {
            int available = rs.getInt("quantity");

            if (available >= quantity) {
                // reduce stock
                PreparedStatement reduce = conn.prepareStatement(
                    "UPDATE products SET quantity = quantity - ? WHERE id = ?"
                );
                reduce.setInt(1, quantity);
                reduce.setInt(2, productId);
                reduce.executeUpdate();

                // save order
                PreparedStatement order = conn.prepareStatement(
                    "INSERT INTO orders (product_id, quantity) VALUES (?, ?)"
                );
                order.setInt(1, productId);
                order.setInt(2, quantity);
                order.executeUpdate();

                conn.close();
                ProductAPI.sendResponse(exchange, 201, "Order placed successfully");
            } else {
                conn.close();
                ProductAPI.sendResponse(exchange, 400, "Out of stock. Available: " + available);
            }
        } else {
            conn.close();
            ProductAPI.sendResponse(exchange, 404, "Product not found");
        }
    }
}
