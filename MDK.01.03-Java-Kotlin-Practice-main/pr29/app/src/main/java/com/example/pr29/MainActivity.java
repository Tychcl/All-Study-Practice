package com.example.pr29;

import android.Manifest;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraListener;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.CameraUpdateReason;
import com.yandex.mapkit.map.Map;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.runtime.image.ImageProvider;

public class MainActivity extends AppCompatActivity {
    LocationManager locationManager;
    TextView textAddress;
    MapView mapView;
    LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            mapView.getMap().move(
                    new CameraPosition(
                            new Point(location.getLatitude(),
                                    location.getLongitude()),
                            15, 0, 0));
            mapView.getMap().getMapObjects().clear();
            mapView.getMap().getMapObjects().addPlacemark(
                    new Point(location.getLatitude(), location.getLongitude()),
                    ImageProvider.fromResource(MainActivity.this,
                            R.drawable.location)
            );

            GetAddressByGPS getAddressByGPS = new GetAddressByGPS(
                    String.valueOf(location.getLongitude()) +
                            "," + String.valueOf(location.getLatitude()),
                    textAddress
            );
            getAddressByGPS.execute();
        }
        @Override
        public void onProviderDisabled(@NonNull String provider) {

        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {

        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {

        }
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MapKitFactory.setApiKey("01094ea4-6744-46ad-a561-5d0b0a0fd159");
        MapKitFactory.initialize(this);

        setContentView(R.layout.activity_main);
        mapView = findViewById(R.id.mapview);
        textAddress = findViewById(R.id.edittext);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

    }
    protected void onStart(){
        super.onStart();
        if(ActivityCompat.checkSelfPermission(this,
                android.Manifest.permission.ACCESS_FINE_LOCATION) !=
                PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION) !=
                        PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    1);
        }
        locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER,
                1000, 10, locationListener);
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER,
                1000, 10, locationListener);
        MapKitFactory.getInstance().onStart();
        mapView.onStart();
    }

    protected void onStop(){
        super.onStop();

        mapView.onStop();
        MapKitFactory.getInstance().onStop();
    }

}