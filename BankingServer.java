import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class BankingServer {

    private static Account account = new Account(1000.00, "Verified");
    private static String accountNumber = "ACC-001234";
    private static String clientName = "John Doe";

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // API Endpoints
        server.createContext("/api/account", new AccountHandler());
        server.createContext("/api/deposit", new DepositHandler());
        server.createContext("/api/withdraw", new WithdrawHandler());
        server.createContext("/api/transfer", new TransferHandler());
        server.createContext("/api/status", new StatusHandler());

        // Serve static files (index.html)
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("Banking Server started on http://localhost:" + port);
        System.out.println("Open your browser and navigate to http://localhost:" + port);
    }

    // Helper method to parse query parameters
    private static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty()) return params;

        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair.length == 2) {
                params.put(pair[0], pair[1]);
            }
        }
        return params;
    }

    // Helper method to parse JSON body (simple implementation)
    private static Map<String, String> parseJsonBody(InputStream is) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            body.append(line);
        }

        Map<String, String> result = new HashMap<>();
        String json = body.toString().trim();

        // Simple JSON parsing (handles {"key": "value", "key2": value})
        if (json.startsWith("{") && json.endsWith("}")) {
            json = json.substring(1, json.length() - 1);
            String[] pairs = json.split(",");
            for (String pair : pairs) {
                String[] keyValue = pair.split(":");
                if (keyValue.length == 2) {
                    String key = keyValue[0].trim().replace("\"", "");
                    String value = keyValue[1].trim().replace("\"", "");
                    result.put(key, value);
                }
            }
        }
        return result;
    }

    // Helper method to send JSON response
    private static void sendJsonResponse(HttpExchange exchange, int statusCode, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

        byte[] response = json.getBytes("UTF-8");
        exchange.sendResponseHeaders(statusCode, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }

    // Handler for OPTIONS preflight requests
    private static void handleCors(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(204, -1);
    }

    // Account information handler
    static class AccountHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                handleCors(exchange);
                return;
            }

            String json = String.format(
                "{\"balance\": %.2f, \"status\": \"%s\", \"accountNumber\": \"%s\", \"clientName\": \"%s\"}",
                account.getBalance(),
                account.getStatus(),
                accountNumber,
                clientName
            );
            sendJsonResponse(exchange, 200, json);
        }
    }

    // Deposit handler
    static class DepositHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                handleCors(exchange);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, "{\"success\": false, \"message\": \"Method not allowed\"}");
                return;
            }

            try {
                Map<String, String> body = parseJsonBody(exchange.getRequestBody());
                double amount = Double.parseDouble(body.get("amount"));

                boolean success = account.deposit(amount);

                String json;
                if (success) {
                    json = String.format(
                        "{\"success\": true, \"message\": \"Deposited $%.2f successfully\", \"newBalance\": %.2f, \"status\": \"%s\"}",
                        amount, account.getBalance(), account.getStatus()
                    );
                } else {
                    String reason = "Deposit failed";
                    if (account.getStatus().equals("Closed")) {
                        reason = "Cannot deposit to closed account";
                    } else if (amount <= 0) {
                        reason = "Amount must be positive";
                    }
                    json = String.format(
                        "{\"success\": false, \"message\": \"%s\", \"balance\": %.2f, \"status\": \"%s\"}",
                        reason, account.getBalance(), account.getStatus()
                    );
                }
                sendJsonResponse(exchange, 200, json);

            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"success\": false, \"message\": \"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }

    // Withdraw handler
    static class WithdrawHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                handleCors(exchange);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, "{\"success\": false, \"message\": \"Method not allowed\"}");
                return;
            }

            try {
                Map<String, String> body = parseJsonBody(exchange.getRequestBody());
                double amount = Double.parseDouble(body.get("amount"));

                boolean success = account.withdraw(amount);

                String json;
                if (success) {
                    json = String.format(
                        "{\"success\": true, \"message\": \"Withdrew $%.2f successfully\", \"newBalance\": %.2f, \"status\": \"%s\"}",
                        amount, account.getBalance(), account.getStatus()
                    );
                } else {
                    String reason = "Withdrawal failed";
                    if (account.getStatus().equals("Closed")) {
                        reason = "Cannot withdraw from closed account";
                    } else if (account.getStatus().equals("Suspended")) {
                        reason = "Cannot withdraw from suspended account";
                    } else if (amount > account.getBalance()) {
                        reason = "Insufficient funds";
                    } else if (amount <= 0) {
                        reason = "Amount must be positive";
                    }
                    json = String.format(
                        "{\"success\": false, \"message\": \"%s\", \"balance\": %.2f, \"status\": \"%s\"}",
                        reason, account.getBalance(), account.getStatus()
                    );
                }
                sendJsonResponse(exchange, 200, json);

            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"success\": false, \"message\": \"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }

    // Transfer handler
    static class TransferHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                handleCors(exchange);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, "{\"success\": false, \"message\": \"Method not allowed\"}");
                return;
            }

            try {
                Map<String, String> body = parseJsonBody(exchange.getRequestBody());
                double amount = Double.parseDouble(body.get("amount"));
                String recipient = body.get("recipient");

                if (recipient == null || recipient.isEmpty()) {
                    sendJsonResponse(exchange, 400, "{\"success\": false, \"message\": \"Recipient account required\"}");
                    return;
                }

                // Transfer is essentially a withdrawal (we don't have multiple accounts)
                boolean success = account.withdraw(amount);

                String json;
                if (success) {
                    json = String.format(
                        "{\"success\": true, \"message\": \"Transferred $%.2f to %s successfully\", \"newBalance\": %.2f, \"status\": \"%s\", \"recipient\": \"%s\"}",
                        amount, recipient, account.getBalance(), account.getStatus(), recipient
                    );
                } else {
                    String reason = "Transfer failed";
                    if (account.getStatus().equals("Closed")) {
                        reason = "Cannot transfer from closed account";
                    } else if (account.getStatus().equals("Suspended")) {
                        reason = "Cannot transfer from suspended account";
                    } else if (amount > account.getBalance()) {
                        reason = "Insufficient funds for transfer";
                    } else if (amount <= 0) {
                        reason = "Transfer amount must be positive";
                    }
                    json = String.format(
                        "{\"success\": false, \"message\": \"%s\", \"balance\": %.2f, \"status\": \"%s\"}",
                        reason, account.getBalance(), account.getStatus()
                    );
                }
                sendJsonResponse(exchange, 200, json);

            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"success\": false, \"message\": \"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }

    // Status change handler
    static class StatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                handleCors(exchange);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 405, "{\"success\": false, \"message\": \"Method not allowed\"}");
                return;
            }

            try {
                Map<String, String> body = parseJsonBody(exchange.getRequestBody());
                String newStatus = body.get("status");

                if (newStatus == null || newStatus.isEmpty()) {
                    sendJsonResponse(exchange, 400, "{\"success\": false, \"message\": \"Status required\"}");
                    return;
                }

                // Validate status
                if (!newStatus.equals("Verified") && !newStatus.equals("Suspended") &&
                    !newStatus.equals("Closed") && !newStatus.equals("Unverified")) {
                    sendJsonResponse(exchange, 400, "{\"success\": false, \"message\": \"Invalid status\"}");
                    return;
                }

                account.setStatus(newStatus);

                String json = String.format(
                    "{\"success\": true, \"message\": \"Status changed to %s\", \"status\": \"%s\", \"balance\": %.2f}",
                    newStatus, account.getStatus(), account.getBalance()
                );
                sendJsonResponse(exchange, 200, json);

            } catch (Exception e) {
                sendJsonResponse(exchange, 400, "{\"success\": false, \"message\": \"Invalid request: " + e.getMessage() + "\"}");
            }
        }
    }

    // Static file handler for serving index.html
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();

            if (path.equals("/") || path.equals("/index.html")) {
                try {
                    byte[] content = Files.readAllBytes(Paths.get("index.html"));
                    exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                    exchange.sendResponseHeaders(200, content.length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(content);
                    os.close();
                } catch (IOException e) {
                    String error = "File not found";
                    exchange.sendResponseHeaders(404, error.length());
                    exchange.getResponseBody().write(error.getBytes());
                    exchange.getResponseBody().close();
                }
            } else {
                String error = "Not found";
                exchange.sendResponseHeaders(404, error.length());
                exchange.getResponseBody().write(error.getBytes());
                exchange.getResponseBody().close();
            }
        }
    }
}

