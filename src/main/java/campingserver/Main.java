package campingserver;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

public class Main {
    record Res(int code, String body) {}

    interface Route {
        Res run(Map<String, String> params) throws Exception;
    }

    static BookingService service;

    public static void main(String[] args) throws Exception {
        Storage storage = "memory".equalsIgnoreCase(System.getenv("STORAGE")) ? new MemoryStorage() : new Db();
        service = new BookingService(storage, new BookingLog("logs/bookings.log"));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.setExecutor(Executors.newFixedThreadPool(4));
        route(server, "/status", p -> status());
        route(server, "/weather", Main::weather);
        route(server, "/grid", p -> gridJson());
        route(server, "/sites", p -> sitesJson());
        route(server, "/book", Main::book);
        server.start();
        System.out.println("Server running on port 8080");

        new BookingLoader(service).start();
    }

    static Res status() {
        WeatherRules r = service.rules();
        return new Res(200, "{\"status\":\"" + r.status() + "\",\"temp\":" + r.temp()
                + ",\"hum\":" + r.hum() + ",\"rain\":" + r.rain()
                + ",\"rainMin\":" + r.rainMinutes() + ",\"age\":" + r.ageSeconds()
                + ",\"reason\":\"" + r.reason() + "\"}");
    }

    static Res weather(Map<String, String> p) {
        service.updateWeather(Float.parseFloat(p.get("t")), Float.parseFloat(p.get("h")), Integer.parseInt(p.get("r")));
        return status();
    }

    static Res gridJson() {
        BookingGrid grid = service.grid();
        StringBuilder sb = new StringBuilder("{\"status\":\"" + service.rules().status() + "\",\"grid\":[");
        for (int s = 0; s < BookingGrid.SITES; s++) {
            sb.append(s == 0 ? "[" : ",[");
            for (int d = 0; d < BookingGrid.DAYS; d++) {
                sb.append(d == 0 ? "" : ",").append(grid.getCamper(s, d));
            }
            sb.append("]");
        }
        sb.append("]}");
        return new Res(200, sb.toString());
    }

    static Res sitesJson() {
        StringBuilder sb = new StringBuilder("{\"sites\":[");
        for (int id = 1; id <= BookingGrid.SITES; id++) {
            Site site = Site.create(id);
            sb.append(id == 1 ? "" : ",").append(site.toJson());
        }
        sb.append("]}");
        return new Res(200, sb.toString());
    }

    static Res book(Map<String, String> p) throws BookingException {
        int bookingId = service.book(p.get("name"), p.get("phone"), Integer.parseInt(p.get("site")), Integer.parseInt(p.get("day")));
        return new Res(200, "{\"ok\":true,\"bookingId\":" + bookingId + "}");
    }

    static void route(HttpServer server, String path, Route route) {
        server.createContext(path, ex -> {
            Res res;
            try {
                if (ex.getRequestMethod().equals("OPTIONS")) res = new Res(204, "");
                else res = route.run(params(ex.getRequestURI()));
            } catch (BookingException e) {
                res = new Res(e.getCode(), "{\"ok\":false,\"error\":\"" + e.getError() + "\"}");
            } catch (Exception e) {
                res = new Res(400, "{\"ok\":false,\"error\":\"BAD_REQUEST\"}");
            }
            Headers h = ex.getResponseHeaders();
            h.set("Content-Type", "application/json");
            h.set("Access-Control-Allow-Origin", "*");
            h.set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            h.set("Access-Control-Allow-Headers", "*");
            byte[] body = res.body().getBytes(StandardCharsets.UTF_8);
            if (res.code() == 204) {
                ex.sendResponseHeaders(204, -1);
            } else {
                ex.sendResponseHeaders(res.code(), body.length);
                try (OutputStream out = ex.getResponseBody()) {
                    out.write(body);
                }
            }
            ex.close();
        });
    }

    static Map<String, String> params(URI uri) {
        Map<String, String> map = new HashMap<>();
        String query = uri.getRawQuery();
        if (query == null) return map;
        for (String part : query.split("&")) {
            String[] kv = part.split("=", 2);
            map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return map;
    }
}
