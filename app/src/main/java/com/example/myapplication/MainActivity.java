package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private SoundManager soundManager;
    private Button boutonSon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        soundManager = new SoundManager(this);

        boutonSon = findViewById(R.id.bouton_son);
        mettreAJourIconeSon();
        boutonSon.setOnClickListener(v -> {
            soundManager.setSonActive(this, !soundManager.isSonActive());
            mettreAJourIconeSon();
        });

        findViewById(R.id.button_calculatrice).setOnClickListener(v ->
                startActivity(new Intent(this, CalculatriceActivity.class)));

        findViewById(R.id.bouton_historique).setOnClickListener(v ->
                startActivity(new Intent(this, HistoriqueActivity.class)));
    }

    private void mettreAJourIconeSon() {
        boutonSon.setText(soundManager.isSonActive()
                ? getString(R.string.son_actif)
                : getString(R.string.son_coupe));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        soundManager.liberer();
    }
}
