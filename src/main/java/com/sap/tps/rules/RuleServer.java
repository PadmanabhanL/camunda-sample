package com.sap.tps.rules;

import com.google.gson.reflect.TypeToken;
import com.sap.tps.util.ControllerUtils;
import com.sap.tps.util.IdUtil;
import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RuleServer {

    public static ExecutorService executor = Executors.newFixedThreadPool(10);

    public static Map<String,String> idResponseMap = new HashMap<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8087), 0);
        server.createContext("/executeRules", exchange -> {
            if (exchange.getRequestMethod().equals("POST")) {
                String asyncId = IdUtil.generateId();
                InputStream requestBody = exchange.getRequestBody();
                BufferedReader br = new BufferedReader(new InputStreamReader(requestBody));

                String body = br.lines().reduce("", (acc, line) -> acc + line);
                try {
                    idResponseMap.put(asyncId, executor.submit(() -> executeRules(body)).get());
                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException(e);
                }
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().write(asyncId.getBytes());
                exchange.getResponseBody().close();
            } else if (exchange.getRequestMethod().equals("GET")) {
                String requestPath = exchange.getRequestURI().toString();
                String asyncId = requestPath.split("/")[2];
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().write(idResponseMap.get(asyncId).toString().getBytes());
                exchange.getResponseBody().close();
            }
        });

        System.out.println("Server started. Listening on http://localhost:8087/executeRules");
        server.start();
    }

    private static String executeRules(String body) {
        Type type = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, Object> map = ControllerUtils.gson.fromJson(body, type);
        System.out.println("Incoming Payload from TPS:" + map);

        Map<String, Object> responseMap = new HashMap<>();

        if ("TimeEvent".equals(map.get("timeObjectType"))) {
            responseMap = new TimeEventPairingRule("TimeEventPairingRule").execute(map);
        } else if ("TimeRecord".equals(map.get("timeObjectType"))) {
            responseMap = new TimeRecordProcessingRule("TimeRecordProcessingRule").execute(map);
        } else if ("TimeBundle".equals(map.get("timeObjectType"))) {
            responseMap = new TimeBundleProcessingRule("TimeBundleProcessingRule").execute(map);
        }
        return ControllerUtils.gson.toJson(responseMap);
    }
}
