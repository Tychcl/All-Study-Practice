package com.example.pr29;


import android.os.AsyncTask;
import android.widget.TextView;

import com.google.gson.GsonBuilder;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;

public class GetAddressByGPS extends AsyncTask<Void, Void, Void> {
    TextView textAddress;
    String coordinats;
    String token = "181677f6-9ff0-41e0-a5fa-6d73d3340a3e";
    AddressResponse Response = null;

    public GetAddressByGPS(String coordinats, TextView TextAdress) {
        this.coordinats = coordinats;
        this.textAddress = TextAdress;
    }
    @Override
    protected Void doInBackground(Void... voids) {
        try {
            Document document = Jsoup.connect("https://geocode-maps.yandex.ru/1.x/?apikey="
                            + token + "&geocode=" + coordinats + "&format=json&results=1")
                    .ignoreContentType(true)
                    .get();
            GsonBuilder builder = new GsonBuilder();
            Response = builder.create().fromJson(document.text(), AddressResponse.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
    @Override
    protected void onPostExecute(Void voids) {
        try {
            String address = Response.response.GeoObjectCollection.featureMember
                    .get(0).GeoObject.metaDataProperty.GeocoderMetaData.text;
            textAddress.setText(address);
        } catch (Exception e) {
            textAddress.setText("Адрес не найден");
            e.printStackTrace();
        }
    }
}