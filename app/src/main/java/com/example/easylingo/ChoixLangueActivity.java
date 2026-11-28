package com.example.easylingo;

// Projet EasyLingo — Sélection de la langue et passage au niveau. Responsable : Kaoutar El-Houssaini.

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ChoixLangueActivity extends AppCompatActivity {
    public static final String EXTRA_EMAIL = "com.example.easylingo.extra.EMAIL";
    public static final String EXTRA_LANGUAGE = "com.example.easylingo.extra.LANGUAGE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choix_langue);

        Spinner spinner = findViewById(R.id.language_spinner);
        TextView summary = findViewById(R.id.language_summary);
        View continueButton = findViewById(R.id.continue_button);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.language_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        continueButton.setEnabled(false);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                boolean selected = position > 0;
                continueButton.setEnabled(selected);
                summary.setText(selected
                        ? getString(R.string.language_selected, parent.getItemAtPosition(position))
                        : getString(R.string.language_none));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                continueButton.setEnabled(false);
                summary.setText(R.string.language_none);
            }
        });

        String[] languageCodes = getResources().getStringArray(R.array.language_codes);
        continueButton.setOnClickListener(view -> {
            int position = spinner.getSelectedItemPosition();
            if (position <= 0) {
                return;
            }

            // Le nom de classe permet de compiler avant l'intégration de cet écran par l'équipe.
            Intent intent = new Intent().setClassName(
                    this, getPackageName() + ".ChoixNiveauActivity");
            intent.putExtra(EXTRA_LANGUAGE, languageCodes[position - 1]);
            intent.putExtra(EXTRA_EMAIL, getIntent().getStringExtra(EXTRA_EMAIL));
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException exception) {
                Toast.makeText(this, R.string.language_next_unavailable, Toast.LENGTH_LONG).show();
            }
        });
    }
}
