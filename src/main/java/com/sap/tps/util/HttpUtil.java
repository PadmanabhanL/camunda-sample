package com.sap.tps.util;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class HttpUtil {

    public static String checkRuleExecutionStatus(String asyncId) {
        HttpClient httpClient = HttpClient.newHttpClient();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .GET()
                    .header("Content-Type", "application/json")
                    .uri(new URI("http://localhost:8087/executeRules/"+asyncId)).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (URISyntaxException ignored) {
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        return "";
    }

    public static String postRequestToRuleService(String ruleName, Map<String, Object> payload) {
        HttpClient httpClient = HttpClient.newHttpClient();
        try {
            String json = ControllerUtils.gson.toJson(payload);
            HttpRequest request = HttpRequest.newBuilder()
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .uri(new URI("http://localhost:8087/executeRules")).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (URISyntaxException ignored) {
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        return "";
    }
}
