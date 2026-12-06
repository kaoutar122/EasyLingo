package com.example.easylingo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ChoixNiveauActivity extends AppCompatActivity {

    private String langue;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choix_niveau);

        // 1. Extras reçus (valeurs par défaut pour tester seul)
        langue = getIntent().getStringExtra(EasyLingoContract.EXTRA_LANGUAGE);
        String niveauActuel = getIntent().getStringExtra(EasyLingoContract.EXTRA_LEVEL);
        userId = getIntent().getIntExtra(EasyLingoContract.EXTRA_USER_ID, -1);
        if (langue == null) langue = "en";

        TextView tvLangue = findViewById(R.id.tvLangue);
        tvLangue.setText("Langue : " + LeconRepository.languageName(langue));

        RadioGroup rgNiveau = findViewById(R.id.rgNiveau);
        TextView tvDescription = findViewById(R.id.tvDescription);

        // 2. Présélectionner le niveau actuel (cas « Changer de niveau »)
        if ("Débutant".equals(niveauActuel)) rgNiveau.check(R.id.rbDebutant);
        else if ("Intermédiaire".equals(niveauActuel)) rgNiveau.check(R.id.rbIntermediaire);
        else if ("Avancé".equals(niveauActuel)) rgNiveau.check(R.id.rbAvance);

        // 3. Petite description selon le choix
        rgNiveau.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbDebutant)
                tvDescription.setText("Tu commences à zéro : bases, salutations, vocabulaire simple.");
            else if (checkedId == R.id.rbIntermediaire)
                tvDescription.setText("Tu comprends l'essentiel : phrases plus longues et conversations.");
            else if (checkedId == R.id.rbAvance)
                tvDescription.setText("Tu es à l'aise : expressions complexes et textes avancés.");
        });

        // 4. Bouton Commencer
        Button btnCommencer = findViewById(R.id.btnCommencer);
        btnCommencer.setOnClickListener(v -> {
            int id = rgNiveau.getCheckedRadioButtonId();
            if (id == -1) {
                Toast.makeText(this, "Choisis un niveau", Toast.LENGTH_SHORT).show();
                return;
            }

            String niveau;
            if (id == R.id.rbDebutant) niveau = "Débutant";
            else if (id == R.id.rbIntermediaire) niveau = "Intermédiaire";
            else niveau = "Avancé";

            Intent i = new Intent(this, ApprentissageActivity.class);
            i.putExtra(EasyLingoContract.EXTRA_LANGUAGE, langue);
            i.putExtra(EasyLingoContract.EXTRA_LEVEL, niveau);
            i.putExtra(EasyLingoContract.EXTRA_USER_ID, userId);
            // Évite d'empiler plusieurs hubs quand on vient de « Changer de niveau »
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
            finish();
        });
    }
}