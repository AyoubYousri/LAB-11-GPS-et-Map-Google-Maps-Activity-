package com.example.googlemapsactivity;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

/**
 * MainActivity : Gère l'affichage de Google Maps et la localisation en temps réel.
 * Cette classe implémente OnMapReadyCallback pour être notifiée quand la carte est prête.
 */
public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Marker currentMarker; // Référence au marqueur affichant la position actuelle
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Liaison avec le fichier de layout activity_main.xml
        setContentView(R.layout.activity_main);

        // Initialisation du fragment de carte
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    /**
     * Méthode appelée lorsque la carte Google Maps est chargée et prête.
     * @param googleMap L'instance de la carte.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        // Configuration de l'interface de la carte (boutons de zoom, etc.)
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);
        
        // Initialisation de la logique de localisation
        initLocationLogic();
    }

    /**
     * Gère les permissions et l'abonnement aux mises à jour de localisation.
     */
    private void initLocationLogic() {
        if (mMap == null) return;

        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        // Vérification des permissions de localisation (ACCESS_FINE_LOCATION recommandé pour GPS)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            // Affiche le point bleu natif de Google sur la carte
            mMap.setMyLocationEnabled(true);

            if (locationManager != null) {
                // Demande des mises à jour de position
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        1000, // Intervalle minimum de 1 seconde
                        50,   // Distance minimum de 50 mètres
                        new LocationListener() {
                            @Override
                            public void onLocationChanged(@NonNull Location location) {
                                // Conversion de la position reçue en LatLng pour Google Maps
                                LatLng pos = new LatLng(location.getLatitude(), location.getLongitude());

                                // Gestion du marqueur sur la carte
                                if (currentMarker == null) {
                                    // Créer le marqueur s'il n'existe pas encore
                                    currentMarker = mMap.addMarker(new MarkerOptions()
                                            .position(pos)
                                            .title("Votre position actuelle"));
                                } else {
                                    // Mettre à jour la position du marqueur existant
                                    currentMarker.setPosition(pos);
                                }

                                // Centrer la caméra sur la nouvelle position avec un zoom de 15
                                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 15.0f));
                            }

                            @Override
                            public void onProviderDisabled(@NonNull String provider) {
                                // Afficher une alerte si le GPS/Fournisseur est désactivé
                                buildAlertMessageNoGps();
                            }
                        }
                );
            }
        } else {
            // Demander la permission à l'utilisateur si elle manque
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    /**
     * Callback pour la réponse à la demande de permission.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Accès à la position autorisé", Toast.LENGTH_SHORT).show();
                initLocationLogic();
            } else {
                Toast.makeText(this, "Accès à la position refusé", Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Boîte de dialogue pour rediriger l'utilisateur vers les réglages du GPS.
     */
    private void buildAlertMessageNoGps() {
        new AlertDialog.Builder(this)
                .setTitle("Localisation désactivée")
                .setMessage("Voulez-vous activer le GPS pour une meilleure expérience ?")
                .setCancelable(false)
                .setPositiveButton("Activer", (dialog, id) ->
                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("Plus tard", (dialog, id) -> dialog.cancel())
                .show();
    }
}
