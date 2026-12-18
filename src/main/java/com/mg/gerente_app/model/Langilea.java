package com.mg.gerente_app.model;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mg.gerente_app.api.ApiZerbitzua;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Langilea {
    private int id;
    private String erabiltzailea;
    private String izena;
    private String abizenak;
    private String rola;          // "langilea" edo "administratzailea"
    private boolean blokeatuta;
    private boolean tpvBaimena;   // true bada, TPVn login egin dezake

    public static Langilea saiokoLangilea;

    private static final Gson gson = new Gson();

    public Langilea(int id, String izena, String abizenak, String rola) {
        this.id = id;
        this.izena = izena;
        this.abizenak = abizenak;
        this.rola = rola;
    }

    public int getId() { return id; }
    public String getErabiltzailea() { return erabiltzailea; }
    public String getIzena() { return izena; }
    public String getAbizenak() { return abizenak; }
    public String getRola() { return rola; }
    public boolean isBlokeatuta() { return blokeatuta; }
    public boolean isTpvBaimena() { return tpvBaimena; }

    public void setErabiltzailea(String erabiltzailea) { this.erabiltzailea = erabiltzailea; }
    public void setIzena(String izena) { this.izena = izena; }
    public void setAbizenak(String abizenak) { this.abizenak = abizenak; }
    public void setRola(String rola) { this.rola = rola; }
    public void setBlokeatuta(boolean blokeatuta) { this.blokeatuta = blokeatuta; }
    public void setTpvBaimena(boolean tpvBaimena) { this.tpvBaimena = tpvBaimena; }

    // Erabiltzailearen araua (login-ean eta formularioan berdina): 3-20 letra edo zenbaki
    public static boolean erabiltzaileaZuzena(String erabiltzailea) {
        return erabiltzailea.matches("^[a-zA-Z0-9]{3,20}$");
    }

    public boolean isAdministratzailea() {
        return "administratzailea".equalsIgnoreCase(rola);
    }

    // "rolak" taulan: 1 = langilea, 2 = administratzailea
    public int getRolId() {
        return isAdministratzailea() ? 2 : 1;
    }

    public static Langilea login(String erabiltzailea, String pasahitza) throws IOException, InterruptedException {
        JsonObject gorputza = new JsonObject();
        gorputza.addProperty("erabiltzailea", erabiltzailea);
        gorputza.addProperty("pasahitza", pasahitza);

        JsonObject erantzuna = ApiZerbitzua.post("/auth/login", gorputza.toString());
        if (erantzuna == null) {
            throw new IOException("Zerbait gaizki joan da. Saiatu berriro pixka bat barru.");
        }
        int code = erantzuna.get("code").getAsInt();

        if (code == 401) {
            throw new IOException("Erabiltzailea edo pasahitza ez da zuzena. Begiratu eta saiatu berriro.");
        }
        if (code == 403) {
            throw new IOException("Zure kontua blokeatuta dago. Hitz egin administratzailearekin.");
        }
        if (code != 200) {
            throw new IOException("Zerbait gaizki joan da. Saiatu berriro pixka bat barru.");
        }

        return gson.fromJson(erantzuna.getAsJsonObject("data"), Langilea.class);
    }

    // GET api/langileak: langile aktibo guztiak
    public static List<Langilea> denakLortu() throws IOException, InterruptedException {
        JsonObject erantzuna = ApiZerbitzua.get("/langileak");
        erroreaBegiratu(erantzuna, 200);

        List<Langilea> langileak = new ArrayList<>();
        for (JsonElement elementua : erantzuna.getAsJsonArray("dataList")) {
            langileak.add(gson.fromJson(elementua, Langilea.class));
        }
        return langileak;
    }

    // POST api/langileak: langile berria sortu
    public static void sortu(String erabiltzailea, String izena, String abizenak, int rolId, String pasahitza, boolean tpvBaimena)
            throws IOException, InterruptedException {
        JsonObject gorputza = new JsonObject();
        gorputza.addProperty("erabiltzailea", erabiltzailea);
        gorputza.addProperty("izena", izena);
        gorputza.addProperty("abizenak", abizenak);
        gorputza.addProperty("rolId", rolId);
        gorputza.addProperty("pasahitza", pasahitza);
        gorputza.addProperty("tpvBaimena", tpvBaimena);

        JsonObject erantzuna = ApiZerbitzua.post("/langileak", gorputza.toString());
        erroreaBegiratu(erantzuna, 201);
    }

    // PUT api/langileak/{id}: langile honen datuak gorde.
    // pasahitzaBerria hutsik edo null bada, pasahitza ez da aldatzen.
    public void gorde(String pasahitzaBerria) throws IOException, InterruptedException {
        JsonObject gorputza = new JsonObject();
        gorputza.addProperty("erabiltzailea", erabiltzailea);
        gorputza.addProperty("izena", izena);
        gorputza.addProperty("abizenak", abizenak);
        gorputza.addProperty("rolId", getRolId());
        gorputza.addProperty("blokeatuta", blokeatuta);
        gorputza.addProperty("tpvBaimena", tpvBaimena);
        if (pasahitzaBerria != null && !pasahitzaBerria.isEmpty()) {
            gorputza.addProperty("pasahitza", pasahitzaBerria);
        }

        JsonObject erantzuna = ApiZerbitzua.put("/langileak/" + id, gorputza.toString());
        erroreaBegiratu(erantzuna, 200);
    }

    // DELETE api/langileak/{id}: baja eman (APIan ez da ezabatzen, aktibo = false jartzen da)
    public void bajaEman() throws IOException, InterruptedException {
        int code = ApiZerbitzua.delete("/langileak/" + id);
        if (code != 204) {
            throw new IOException("Ezin izan zaio baja eman. Saiatu berriro pixka bat barru.");
        }
    }

    // APIaren erantzunean "code" espero genuena ez bada, errore-mezua bota
    private static void erroreaBegiratu(JsonObject erantzuna, int espero) throws IOException {
        if (erantzuna == null) {
            throw new IOException("Zerbait gaizki joan da. Saiatu berriro pixka bat barru.");
        }
        if (erantzuna.get("code").getAsInt() == espero) {
            return;
        }
        // APIak "detail" eremuan esaten du zer falta den (adib: pasahitzaren araua)
        String mezua = erantzuna.get("message").getAsString();
        if (erantzuna.has("detail") && !erantzuna.get("detail").isJsonNull()) {
            mezua += ". " + erantzuna.get("detail").getAsString();
        }
        throw new IOException(mezua);
    }
}
