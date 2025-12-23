package com.example.pr7;

import android.content.Context;
import android.content.DialogInterface;

import androidx.appcompat.app.AlertDialog;

public class Common {

    public static void AlertDialog(String title, String message, Context c){
        AlertDialog.Builder b = new AlertDialog.Builder(c);
        b.setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .setNegativeButton("OK",
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.cancel();
                            }
                        });
        AlertDialog ad = b.create();
        ad.show();

    }
}
