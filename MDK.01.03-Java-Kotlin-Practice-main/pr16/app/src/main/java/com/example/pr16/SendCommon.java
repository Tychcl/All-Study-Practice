package com.example.pr16;

import android.os.AsyncTask;
import android.telecom.Call;
import android.util.Log;
import android.widget.EditText;

import org.jsoup.Jsoup;
import org.w3c.dom.Document;

import java.io.IOException;

public class SendCommon extends AsyncTask<Void, Void, Void> {

    public String Url = "https://192.168.1.60:7178/api/Verification/SendCode", Code;

    public EditText TbEmail;

    CallbackResponse CallbackResponse, CallbackError;

    public SendCommon(EditText tbEmail,CallbackResponse callbackError, CallbackResponse callbackResponse){
        this.TbEmail = tbEmail;
        this.CallbackResponse = callbackResponse;
        this.CallbackError = callbackError;
    }

    @Override
    protected Void doInBackground(Void... Voids){
        try {
            org.jsoup.nodes.Document Response = Jsoup.connect(Url + "?email="+TbEmail.getText()).ignoreContentType(true).get();
            Code = Response.text();
        }catch (IOException e){
            Log.e("Errors", e.getMessage());
        }
        return null;
    }

    @Override
    protected void onPostExecute(Void aVoid){
        super.onPostExecute(aVoid);
        if(Code == null) CallbackError.returner("Error");
        else CallbackResponse.returner(Code);
    }
}
