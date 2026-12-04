package com.mg.gerente_app.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiZerbitzua {
    // Api3Taldea-ren launchSettings.json-eko portua
    private static final String URL = "http://localhost:5299/api";
    private static final HttpClient bezeroa = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();

    // POST eskaera JSON gorputzarekin (adib: "/auth/login").
    // APIak beti JSON bat itzultzen du (ondo zein gaizki joan), eta hori itzultzen dugu:
    // "code" eremua begiratuta jakingo dugu ondo joan den ala ez.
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
