package com.mg.gerente_app.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiZerbitzua {
    // Linux zerbitzariko APIa (Apache-k /api Kestrel-era bideratzen du). Lokalean: "http://localhost:5299/api"
    private static final String URL = "http://localhost:5299/api";
    private static final HttpClient bezeroa = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();

    // GET eskaera (adib: "/langileak")
    public static JsonObject get(String helbidea) throws IOException, InterruptedException {
        HttpRequest eskaera = HttpRequest.newBuilder()
                .uri(URI.create(URL + helbidea))
                .GET()
                .build();
        return bidali(eskaera);
    }

    // POST eskaera JSON gorputzarekin (adib: "/auth/login", "/langileak")
    public static JsonObject post(String helbidea, String json) throws IOException, InterruptedException {
        HttpRequest eskaera = HttpRequest.newBuilder()
                .uri(URI.create(URL + helbidea))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return bidali(eskaera);
    }

    // PUT eskaera JSON gorputzarekin (adib: "/langileak/5")
    public static JsonObject put(String helbidea, String json) throws IOException, InterruptedException {
        HttpRequest eskaera = HttpRequest.newBuilder()
                .uri(URI.create(URL + helbidea))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return bidali(eskaera);
    }

    // DELETE eskaera (adib: "/langileak/5"). Ondo joanez gero APIak 204 itzultzen du, gorputzik gabe.
    public static int delete(String helbidea) throws IOException, InterruptedException {
        HttpRequest eskaera = HttpRequest.newBuilder()
                .uri(URI.create(URL + helbidea))
                .DELETE()
                .build();
        HttpResponse<String> erantzuna = bezeroa.send(eskaera, HttpResponse.BodyHandlers.ofString());
        return erantzuna.statusCode();
    }

    // APIak beti JSON bat itzultzen du (ondo zein gaizki joan), eta hori itzultzen dugu:
    // "code" eremua begiratuta jakingo dugu ondo joan den ala ez.
    private static JsonObject bidali(HttpRequest eskaera) throws IOException, InterruptedException {
        HttpResponse<String> erantzuna = bezeroa.send(eskaera, HttpResponse.BodyHandlers.ofString());
        return gson.fromJson(erantzuna.body(), JsonObject.class);
    }
}
