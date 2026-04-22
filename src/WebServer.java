import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.nio.charset.StandardCharsets;

public class WebServer {

    public static void startServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            
            // --- 1. STATIC FILE SERVER (Serves our HTML/CSS from the frontend folder) ---
            server.createContext("/", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    String reqPath = exchange.getRequestURI().getPath();
                    if (reqPath.equals("/")) {
                        reqPath = "/index.html";
                    }
                    
                    Path filePath = Paths.get("frontend" + reqPath);
                    if (Files.exists(filePath)) {
                        byte[] bytes = Files.readAllBytes(filePath);
                        exchange.sendResponseHeaders(200, bytes.length);
                        OutputStream os = exchange.getResponseBody();
                        os.write(bytes);
                        os.close();
                    } else {
                        String response = "404 (Not Found)";
                        exchange.sendResponseHeaders(404, response.length());
                        OutputStream os = exchange.getResponseBody();
                        os.write(response.getBytes());
                        os.close();
                    }
                }
            });

            // --- 2. API ENDPOINTS ---
            server.createContext("/api/login", new LoginHandler());
            server.createContext("/api/register", new RegisterHandler());
            server.createContext("/api/users", new UsersHandler());
            server.createContext("/api/submit_laundry", new SubmitLaundryHandler());
            server.createContext("/api/searchBag", new SearchBagHandler());
            server.createContext("/api/verifyBag", new VerifyBagHandler());
            server.createContext("/api/collectBag", new CollectBagHandler());
            server.createContext("/api/studentBags", new StudentBagsHandler());
            server.createContext("/api/updateUser", new UpdateUserHandler());
            server.createContext("/api/deleteUser", new DeleteUserHandler());
            server.createContext("/api/exit", new ExitApplicationHandler());

            server.setExecutor(null); // creates a default executor
            server.start();
            System.out.println("==================================================");
            System.out.println("✅ Web Server successfully started on port 8080!");
            System.out.println("➡️  Open your browser and navigate to: http://localhost:8080");
            System.out.println("==================================================");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- HELPER METHOD TO PARSE POST DATA (x-www-form-urlencoded) ---
    private static Map<String, String> parseFormData(String formData) {
        Map<String, String> map = new HashMap<>();
        if(formData == null || formData.isEmpty()) return map;
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=");
            if (kv.length == 2) {
                map.put(kv[0], java.net.URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private static String getBodyString(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static void sendJsonResponse(HttpExchange exchange, int code, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        byte[] response = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(code, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }

    // --- API HANDLERS ---
    
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> params = parseFormData(getBodyString(exchange));
                String enrollment = params.get("enrollment");
                String password = params.get("password");
                String expectedRole = params.get("role");

                User u = DatabaseManager.authenticateUser(enrollment, password);
                if (u != null && u.getRole().equals(expectedRole)) {
                    sendJsonResponse(exchange, 200, "{\"status\":\"success\", \"enrollment\":\"" + u.getEnrollmentNumber() + "\"}");
                } else {
                    sendJsonResponse(exchange, 401, "{\"status\":\"error\", \"message\":\"Invalid credentials or role.\"}");
                }
            } else {
                exchange.sendResponseHeaders(405, -1);// 405 Method Not Allowed
            }
        }
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> params = parseFormData(getBodyString(exchange));
                String role = params.get("role");
                if (role == null || role.isEmpty()) role = "Student";

                User u = new User(
                    params.get("enrollment"),
                    params.get("password"),
                    role,
                    params.get("phone")
                );
                
                boolean success = DatabaseManager.addUser(u);
                if (success) sendJsonResponse(exchange, 200, "{\"status\":\"success\"}");
                else sendJsonResponse(exchange, 400, "{\"status\":\"error\"}");
            }
        }
    }

    static class UsersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                List<User> users = DatabaseManager.getAllUsers();
                // Build simple JSON array manually to avoid importing heavy libraries
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < users.size(); i++) {
                    User u = users.get(i);
                    sb.append(String.format("{\"enrollment\": \"%s\", \"role\": \"%s\", \"phone\": \"%s\"}", 
                        u.getEnrollmentNumber(), u.getRole(), u.getPhoneNumber()));
                    if (i < users.size() - 1) sb.append(",");
                }
                sb.append("]");
                sendJsonResponse(exchange, 200, sb.toString());
            }
        }
    }

    static class SubmitLaundryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("POST".equals(exchange.getRequestMethod())) {
                Map<String, String> params = parseFormData(getBodyString(exchange));
                LaundryRecord record = new LaundryRecord();
                record.setEnrollmentNumber(params.get("enrollment"));
                record.setBagNumber(params.get("bag"));
                record.setDropDate(java.time.LocalDate.now().toString());
                record.setPickupDate("Pending");
                record.setStatus("Processing");
                
                record.setShirt(Integer.parseInt(params.getOrDefault("shirts", "0")));
                record.setPant(Integer.parseInt(params.getOrDefault("pants", "0")));
                record.setTshirt(Integer.parseInt(params.getOrDefault("tshirts", "0")));
                record.setTowel(Integer.parseInt(params.getOrDefault("towels", "0")));
                record.setSocks(Integer.parseInt(params.getOrDefault("socks", "0")));
                record.setUndergarments(Integer.parseInt(params.getOrDefault("undergarments", "0")));
                record.calculateTotal();

                DatabaseManager.saveRecord(record);
                sendJsonResponse(exchange, 200, "{\"status\":\"success\"}");
             }
        }
    }

    static class SearchBagHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("GET".equals(exchange.getRequestMethod())) {
                 String query = exchange.getRequestURI().getQuery(); // ?bag=XYZ
                 if (query != null && query.startsWith("bag=")) {
                     String bagNo = query.substring(4);
                     LaundryRecord rec = DatabaseManager.findByBagNumber(bagNo);
                     if (rec != null) {
                         String json = String.format("{\"bagNumber\":\"%s\", \"enrollment\":\"%s\", \"total\":%d, \"status\":\"%s\", \"dropDate\":\"%s\", \"shirt\":%d, \"pant\":%d, \"tshirt\":%d, \"towel\":%d, \"socks\":%d, \"undergarments\":%d}",
                             rec.getBagNumber(), rec.getEnrollmentNumber(), rec.getTotalItems(), rec.getStatus(), rec.getDropDate(),
                             rec.getShirt(), rec.getPant(), rec.getTshirt(), rec.getTowel(), rec.getSocks(), rec.getUndergarments());
                         sendJsonResponse(exchange, 200, json);
                         return;
                     }
                 }
                 sendJsonResponse(exchange, 404, "{\"status\":\"error\", \"message\":\"Not found\"}");
             }
        }
    }

    static class VerifyBagHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("POST".equals(exchange.getRequestMethod())) {
                 Map<String, String> params = parseFormData(getBodyString(exchange));
                 String bagNo = params.get("bag");
                 String pickupDate = params.get("pickup");
                 
                 LaundryRecord rec = DatabaseManager.findByBagNumber(bagNo);
                 if (rec != null) {
                     rec.setStatus("Ready for Pickup");
                     rec.setPickupDate(pickupDate);
                     DatabaseManager.saveRecord(rec);
                     sendJsonResponse(exchange, 200, "{\"status\":\"success\"}");
                 } else {
                     sendJsonResponse(exchange, 404, "{\"status\":\"error\"}");
                 }
             }
        }
    }

    static class CollectBagHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("POST".equals(exchange.getRequestMethod())) {
                 Map<String, String> params = parseFormData(getBodyString(exchange));
                 String bagNo = params.get("bag");
                 
                 LaundryRecord rec = DatabaseManager.findByBagNumber(bagNo);
                 if (rec != null) {
                     rec.setStatus("Collected");
                     DatabaseManager.saveRecord(rec);
                     sendJsonResponse(exchange, 200, "{\"status\":\"success\"}");
                 } else {
                     sendJsonResponse(exchange, 404, "{\"status\":\"error\", \"message\":\"Not found\"}");
                 }
             }
        }
    }

    static class StudentBagsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("GET".equals(exchange.getRequestMethod())) {
                 String query = exchange.getRequestURI().getQuery(); // ?enrollment=XYZ
                 if (query != null && query.startsWith("enrollment=")) {
                     String enrollment = query.substring(11);
                     List<LaundryRecord> bags = DatabaseManager.getBagsForStudent(enrollment);
                     
                     StringBuilder sb = new StringBuilder("[");
                     for (int i = 0; i < bags.size(); i++) {
                         LaundryRecord b = bags.get(i);
                         sb.append(String.format("{\"bagNumber\":\"%s\", \"total\":%d, \"status\":\"%s\", \"dropDate\":\"%s\", \"pickupDate\":\"%s\"}",
                              b.getBagNumber(), b.getTotalItems(), b.getStatus(), b.getDropDate(), b.getPickupDate()));
                         if (i < bags.size() - 1) sb.append(",");
                     }
                     sb.append("]");
                     sendJsonResponse(exchange, 200, sb.toString());
                     return;
                 }
                 sendJsonResponse(exchange, 400, "{\"status\":\"error\"}");
             }
        }
    }

    static class UpdateUserHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("POST".equals(exchange.getRequestMethod())) {
                 Map<String, String> params = parseFormData(getBodyString(exchange));
                 boolean success = DatabaseManager.updateUser(params.get("enrollment"), params.get("role"), params.get("phone"));
                 if (success) sendJsonResponse(exchange, 200, "{\"status\":\"success\"}");
                 else sendJsonResponse(exchange, 400, "{\"status\":\"error\"}");
             }
        }
    }

    static class DeleteUserHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("POST".equals(exchange.getRequestMethod())) {
                 Map<String, String> params = parseFormData(getBodyString(exchange));
                 DatabaseManager.deleteUser(params.get("enrollment"));
                 sendJsonResponse(exchange, 200, "{\"status\":\"success\"}");
             }
        }
    }

    static class ExitApplicationHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             if ("POST".equals(exchange.getRequestMethod())) {
                 sendJsonResponse(exchange, 200, "{\"status\":\"shutting down\"}");
                 System.out.println("Exit requested from Frontend... Shutting down in 1 second.");
                 new Thread(() -> {
                     try { Thread.sleep(1000); } catch(Exception e) {}
                     System.exit(0);
                 }).start();
             }
        }
    }
}
