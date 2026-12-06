package com.example.easylingo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ApprentissageActivity extends AppCompatActivity {

    private String langue, niveau;
    private int userId;
    private LeconActivity leconActivitySelectionnee = null;
    private final List<LeconActivity> leconActivities = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apprentissage);

        // 1. Récupération des extras (avec valeurs par défaut pour tester seul)
        langue = getIntent().getStringExtra("EXTRA_LANGUE");
        niveau = getIntent().getStringExtra("EXTRA_NIVEAU");
        userId = getIntent().getIntExtra("EXTRA_USER_ID", -1);
        if (langue == null) langue = "Anglais";
        if (niveau == null) niveau = "Débutant";

        TextView tvInfo = findViewById(R.id.tvInfo);
        tvInfo.setText("Langue : " + langue + " | Niveau : " + niveau);

        // 2. Leçons (en dur pour l'instant, SQLite plus tard)
        chargerLecons();
        ListView lvLecons = findViewById(R.id.lvLecons);
        lvLecons.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_single_choice, leconActivities));
        lvLecons.setOnItemClickListener((parent, view, position, id) ->
                leconActivitySelectionnee = leconActivities.get(position));

        // 3. Boutons
        Button btnConsulter = findViewById(R.id.btnConsulter);
        btnConsulter.setOnClickListener(v -> {
            if (!leconChoisie()) return;
            Intent i = new Intent(this, LeconActivity.class);
            i.putExtra("EXTRA_LECON_ID", leconActivitySelectionnee.getId());
            i.putExtra("EXTRA_LANGUE", langue);
            i.putExtra("EXTRA_NIVEAU", niveau);
            startActivity(i);
        });

        findViewById(R.id.btnExercices).setOnClickListener(v -> {
            if (!leconChoisie()) return;
            Intent i = new Intent(this, ExercicesActivity.class);
            i.putExtra("EXTRA_LANGUE", langue);
            i.putExtra("EXTRA_NIVEAU", niveau);
            i.putExtra("EXTRA_LECON_ID", leconActivitySelectionnee.getId());
            startActivity(i);
        });

        findViewById(R.id.btnQuiz).setOnClickListener(v -> {
            Intent i = new Intent(this, QuizActivity.class);
            i.putExtra("EXTRA_LANGUE", langue);
            i.putExtra("EXTRA_NIVEAU", niveau);
            // thème = titre de la leçon choisie, sinon "Général"
            i.putExtra("EXTRA_THEME",
                    leconActivitySelectionnee != null ? leconActivitySelectionnee.getTitre() : "Général");
            startActivity(i);
        });

        findViewById(R.id.btnDictionnaire).setOnClickListener(v -> {
            Intent i = new Intent(this, DictionnaireActivity.class);
            i.putExtra("EXTRA_LANGUE", langue);
            startActivity(i);
        });

        findViewById(R.id.btnProgression).setOnClickListener(v -> {
            Intent i = new Intent(this, ProgressionActivity.class);
            i.putExtra("EXTRA_USER_ID", userId);
            startActivity(i);
        });

        findViewById(R.id.btnChangerNiveau).setOnClickListener(v -> {
            Intent i = new Intent(this, ChoixNiveauActivity.class);
            i.putExtra("EXTRA_LANGUE", langue);
            i.putExtra("EXTRA_NIVEAU", niveau);
            startActivity(i);
        });

        findViewById(R.id.btnChangerLangue).setOnClickListener(v -> {
            Intent i = new Intent(this, ChoixLangueActivity.class);
            i.putExtra("EXTRA_LANGUE", langue);
            startActivity(i);
        });

        findViewById(R.id.btnDeconnexion).setOnClickListener(v -> {
            Intent i = new Intent(this, AuthentificationActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
        });
    }

    private boolean leconChoisie() {
        if (leconActivitySelectionnee == null) {
            Toast.makeText(this, "Choisis d'abord une leçon", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void chargerLecons() {
        leconActivities.add(new LeconActivity(1, "Salutations", "Hello = Bonjour\nGood morning = Bonjour (matin)"));
        leconActivities.add(new LeconActivity(2, "Les nombres", "One = Un\nTwo = Deux\nThree = Trois"));
        leconActivities.add(new LeconActivity(3, "La famille", "Mother = Mère\nFather = Père"));
        leconActivities.add(new LeconActivity(4, "Les couleurs", "Red = Rouge\nBlue = Bleu"));
    }
}