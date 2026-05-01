import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.sql.*;

public class ProductAPI {

    // POST /products - add product
    public static void addProduct(HttpExchange exchange) throws Exception {
        String body = new String(exchange.getRequestBody().readAllBytes());
        // body format: name=Laptop&quantity=10&price=999.99
        String[] params = body.split("&");
        String name = params[0].split("=")[1];
        int quantity = Integer.parseInt(params[1].split("=")[1]);
        double price = Double.parseDouble(params[2].split("=")[1]);

        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(
            "INSERT INTO products (name, quantity, price) VALUES (?, ?, ?)"
        );
        stmt.setString(1, name);
        stmt.setInt(2, quantity);
        stmt.setDouble(3, price);
        stmt.executeUpdate();
        conn.close();

        sendResponse(exchange, 201, "Product added successfully");
    }

    // GET /products - list all products
    public static void getProducts(HttpExchange exchange) throws Exception {
        Connection conn = DBConnection.getConnection();
        ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM products");

        StringBuilder json = new StringBuilder("[");
        while (rs.next()) {
            json.append("{")
                .append("\"id\":").append(rs.getInt("id")).append(",")
                .append("\"name\":\"").append(rs.getString("name")).append("\",")
                .append("\"quantity\":").append(rs.getInt("quantity")).append(",")
                .append("\"price\":").append(rs.getDouble("price"))
                .append("},");
        }
        if (json.charAt(json.length() - 1) == ',') json.deleteCharAt(json.length() - 1);
        json.append("]");
        conn.close();

        sendResponse(exchange, 200, json.toString());
    }

    static void sendResponse(HttpExchange exchange, int status, String response) throws Exception {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, response.length());
        exchange.getResponseBody().write(response.getBytes());
        exchange.getResponseBody().close();
    }
}
