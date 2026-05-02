package ui;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import model.Album;
import model.Photo;
import model.PhotoLibrary;
import persistence.JsonReader;
import persistence.JsonWriter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

public class WebServer {
    private static final String JSON_STORE = "./data/photoLibrary.json";
    private static final int PORT = 8080;
    private static final String WEB_DIR = "./web";

    private PhotoLibrary library;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;
    private HttpServer server;

    public WebServer() {
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);
        try {
            library = jsonReader.read();
            System.out.println("Loaded library from " + JSON_STORE);
        } catch (IOException e) {
            System.out.println("No saved library found or read failed. Starting fresh.");
            library = new PhotoLibrary();
        }
    }

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress(PORT), 0);

            // API Endpoints
            server.createContext("/api/library", new LibraryHandler());
            server.createContext("/api/command", new CommandHandler());

            // Static file serving
            server.createContext("/", new StaticFileHandler());

            server.setExecutor(null); // Default executor
            server.start();
            System.out.println("Server started. Open http://localhost:" + PORT + " in your browser!");
            
            try {
                if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                    java.awt.Desktop.getDesktop().browse(new URI("http://localhost:" + PORT));
                }
            } catch (Exception ex) {
                System.out.println("Please open the browser manually.");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveLibrary() {
        try {
            jsonWriter.open();
            jsonWriter.write(library);
            jsonWriter.close();
            System.out.println("Saved library to " + JSON_STORE);
        } catch (IOException e) {
            System.err.println("Failed to save library: " + e.getMessage());
        }
    }

    private void sendJsonResponse(HttpExchange exchange, int statusCode, JSONObject responseBody) throws IOException {
        String jsonString = responseBody.toString();
        byte[] bytes = jsonString.getBytes("UTF-8");
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        // Allows CORS if they want to run it via VSCode Live Server eventually instead
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), "UTF-8");
        }
    }

    // Handles reading the full library state
    class LibraryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                JSONObject response = new JSONObject();
                JSONArray albumsArray = new JSONArray();

                for (Album album : library.getAlbums()) {
                    JSONObject albumJson = new JSONObject();
                    albumJson.put("name", album.getName());

                    JSONArray photosArray = new JSONArray();
                    for (Photo photo : album.getPhotos()) {
                        JSONObject photoJson = new JSONObject();
                        photoJson.put("title", photo.getTitle());
                        photoJson.put("url", photo.getPhotoUrl());
                        photoJson.put("caption", photo.getCaption());
                        photoJson.put("tags", new JSONArray(photo.getTags()));
                        photosArray.put(photoJson);
                    }
                    albumJson.put("photos", photosArray);
                    albumsArray.put(albumJson);
                }

                response.put("albums", albumsArray);
                sendJsonResponse(exchange, 200, response);
            } else if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(204, -1);
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    // Handles creating albums, adding photos, updating photos, etc.
    class CommandHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            try {
                String body = readRequestBody(exchange);
                JSONObject request = new JSONObject(body);
                String action = request.optString("action");
                JSONObject data = request.optJSONObject("data");

                if (action.isEmpty() || data == null) {
                    sendError(exchange, 400, "Missing action or data");
                    return;
                }

                if ("CREATE_ALBUM".equals(action)) {
                    String name = data.getString("name");
                    library.createAlbum(name);
                    saveLibrary();
                    sendSuccess(exchange, "Album created");

                } else if ("ADD_PHOTO".equals(action)) {
                    String albumName = data.getString("albumName");
                    String title = data.getString("title");
                    String url = data.getString("url");
                    Album album = library.getAlbumByName(albumName);
                    if (album != null) {
                        album.addPhoto(new Photo(url, title));
                        saveLibrary();
                        sendSuccess(exchange, "Photo added");
                    } else {
                        sendError(exchange, 404, "Album not found");
                    }

                } else if ("SET_CAPTION".equals(action)) {
                    String albumName = data.getString("albumName");
                    String title = data.getString("title");
                    String caption = data.getString("caption");
                    Photo p = findPhoto(albumName, title);
                    if (p != null) {
                        p.setCaption(caption);
                        saveLibrary();
                        sendSuccess(exchange, "Caption updated");
                    } else {
                        sendError(exchange, 404, "Photo not found");
                    }

                } else if ("ADD_TAG".equals(action)) {
                    String albumName = data.getString("albumName");
                    String title = data.getString("title");
                    String tag = data.getString("tag");
                    Photo p = findPhoto(albumName, title);
                    if (p != null) {
                        p.addTag(tag);
                        saveLibrary();
                        sendSuccess(exchange, "Tag added");
                    } else {
                        sendError(exchange, 404, "Photo not found");
                    }

                } else if ("REMOVE_PHOTO".equals(action)) {
                    String albumName = data.getString("albumName");
                    String title = data.getString("title");
                    Album album = library.getAlbumByName(albumName);
                    if (album != null) {
                        Photo found = null;
                        for (Photo p : album.getPhotos()) {
                            if (p.getTitle().equals(title)) {
                                found = p;
                                break;
                            }
                        }
                        if (found != null) {
                            album.removePhoto(found);
                            saveLibrary();
                            sendSuccess(exchange, "Photo removed");
                        } else {
                            sendError(exchange, 404, "Photo not found");
                        }
                    } else {
                        sendError(exchange, 404, "Album not found");
                    }
                } else {
                    sendError(exchange, 400, "Unknown action");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendError(exchange, 500, "Internal Server Error: " + e.getMessage());
            }
        }

        private Photo findPhoto(String albumName, String photoTitle) {
            Album album = library.getAlbumByName(albumName);
            if (album == null) return null;
            for (Photo p : album.getPhotos()) {
                if (p.getTitle().equals(photoTitle)) {
                    return p;
                }
            }
            return null;
        }

        private void sendError(HttpExchange exchange, int code, String msg) throws IOException {
            JSONObject obj = new JSONObject();
            obj.put("success", false);
            obj.put("error", msg);
            sendJsonResponse(exchange, code, obj);
        }

        private void sendSuccess(HttpExchange exchange, String msg) throws IOException {
            JSONObject obj = new JSONObject();
            obj.put("success", true);
            obj.put("message", msg);
            sendJsonResponse(exchange, 200, obj);
        }
    }

    // Handles serving index.html, JS, and CSS
    class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            URI uri = exchange.getRequestURI();
            String path = uri.getPath();
            
            if (path.equals("/")) {
                path = "/index.html";
            }

            File file = new File(WEB_DIR + path);
            if (!file.exists() || file.isDirectory()) {
                // If it's not found in web dir, they might have entered a local file path for an image
                File absoluteFile = new File(path); // Try as absolute path e.g. /Users/...
                File relativeFile = new File(path.substring(1)); // Try as project relative e.g. data/...
                
                if (absoluteFile.exists() && !absoluteFile.isDirectory()) {
                    file = absoluteFile;
                } else if (relativeFile.exists() && !relativeFile.isDirectory()) {
                    file = relativeFile;
                } else {
                    String response = "404 File Not Found";
                    exchange.sendResponseHeaders(404, response.length());
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response.getBytes());
                    }
                    return;
                }
            }

            String contentType = "text/plain";
            if (path.endsWith(".html")) contentType = "text/html";
            else if (path.endsWith(".css")) contentType = "text/css";
            else if (path.endsWith(".js")) contentType = "application/javascript";
            else if (path.endsWith(".png")) contentType = "image/png";
            else if (path.endsWith(".jpg") || path.endsWith(".jpeg")) contentType = "image/jpeg";
            else if (path.endsWith(".svg")) contentType = "image/svg+xml";

            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, file.length());

            try (OutputStream os = exchange.getResponseBody()) {
                Files.copy(file.toPath(), os);
            }
        }
    }
}
