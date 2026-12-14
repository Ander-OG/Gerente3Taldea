package com.mg.gerente_app.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiZerbitzua {
    private static final String URL = "http://localhost:5299/api";
    private static final HttpClient bezeroa = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();


    public static JsonObject post(String helbidea, String json) throws IOException, InterruptedException {
        HttpRequest eskaera = HttpRequest.newBuilder()
                .uri(URI.create(URL + helbidea))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> erantzuna = bezeroa.send(eskaera, HttpResponse.BodyHandlers.ofString());
        return gson.fromJson(erantzuna.body(), JsonObject.class);
    }
}
