package com.mg.gerente_app.model;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mg.gerente_app.api.ApiZerbitzua;

import java.io.IOException;

public class Langilea {
    private int id;
    private String izena;
    private String abizenak;
    private String rola;

    public static Langilea saiokoLangilea;

    private static final Gson gson = new Gson();

    public Langilea(int id, String izena, String abizenak, String rola) {
        this.id = id;
        this.izena = izena;
        this.abizenak = abizenak;
        this.rola = rola;
    }

    public int getId() { return id; }
    public String getIzena() { return izena; }
    public String getAbizenak() { return abizenak; }
    public String getRola() { return rola; }

    public static Langilea login(String izena, String pasahitza) throws IOException, InterruptedException {
        JsonObject gorputza = new JsonObject();
        gorputza.addProperty("izena", izena);
        gorputza.addProperty("pasahitza", pasahitza);

        JsonObject erantzuna = ApiZerbitzua.post("/auth/login", gorputza.toString());
        if (erantzuna == null) {
            throw new IOException("Zerbait gaizki joan da. Saiatu berriro pixka bat barru.");
        }
        int code = erantzuna.get("code").getAsInt();

        if (code == 401) {
            throw new IOException("Izena edo pasahitza ez da zuzena. Begiratu eta saiatu berriro.");
        }
        if (code == 403) {
            throw new IOException("Zure kontua blokeatuta dago. Hitz egin administratzailearekin.");
        }
        if (code != 200) {
            throw new IOException("Zerbait gaizki joan da. Saiatu berriro pixka bat barru.");
        }

        return gson.fromJson(erantzuna.getAsJsonObject("data"), Langilea.class);
    }
}
