package com.example.pr13;

import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private LocationManager _LocationManager;
    private int ACCESS_FINE_LOCATION;
    private int ACCESS_COARSE_LOCATION;
    private TextView result;
    private final LocationListener _LocationListener = new LocationListener() {

        @Override
        public void onLocationChanged(@NonNull Location location) {
            if (location == null) return;
            else {
                String message = "";
                if (location.getProvider().equals(LocationManager.GPS_PROVIDER)) {
                    message += "\nМестоположение определено с помощью GPS: широта - " +
                            location.getLatitude() + ", долгота - " + location.getLongitude();
                }
                if (location.getProvider().equals(LocationManager.NETWORK_PROVIDER)) {
                    message += "\nМестоположение определено с помощью сети: широта - " +
                            location.getLatitude() + ", долгота - " + location.getLongitude();
                }
                result.setText(message);
            }
        }
        @Override
        public void onProviderEnabled(@NonNull String provider) {}

        @Override
        public void onProviderDisabled(@NonNull String provider) {}

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {}
    };
    //11
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        result = findViewById(R.id.TextView);
        _LocationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (GetPermissionGPS()) {
            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                _LocationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER,
                        1000, 10, _LocationListener);
                _LocationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER,
                        1000, 10, _LocationListener);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        _LocationManager.removeUpdates(_LocationListener);
    }
    public void OnSetGPS(View view) {
        if (!GetPermissionGPS()) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        }
    }
    public Boolean GetPermissionGPS() {
        ACCESS_FINE_LOCATION = ActivityCompat.checkSelfPermission(
                this, android.Manifest.permission.ACCESS_FINE_LOCATION);
        ACCESS_COARSE_LOCATION = ActivityCompat.checkSelfPermission(
                this, android.Manifest.permission.ACCESS_FINE_LOCATION);
        return ACCESS_FINE_LOCATION == PackageManager.PERMISSION_GRANTED ||
                ACCESS_COARSE_LOCATION == PackageManager.PERMISSION_GRANTED;
    }
}