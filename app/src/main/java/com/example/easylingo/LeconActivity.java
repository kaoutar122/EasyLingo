package com.example.easylingo;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class LeconActivity extends AppCompatActivity {

    public static final String EXTRA_LECON_ID = "EXTRA_LECON_ID";
    public static final String EXTRA_LECON_TITRE = "EXTRA_LECON_TITRE";
    public static final String EXTRA_LECON_CONTENU = "EXTRA_LECON_CONTENU";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecon);

        String titre = getIntent().getStringExtra(EXTRA_LECON_TITRE);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(titre == null ? getString(R.string.lecon_titre_defaut) : titre);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView contenu = findViewById(R.id.tvLeconContenu);
        String texte = getIntent().getStringExtra(EXTRA_LECON_CONTENU);
        contenu.setText(texte == null ? "" : texte);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
