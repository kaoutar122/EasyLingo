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
    public static final String EXTRA_EMAIL = EasyLingoContract.EXTRA_EMAIL;
    public static final String EXTRA_LANGUAGE = EasyLingoContract.EXTRA_LANGUAGE;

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
        String currentLanguage = getIntent().getStringExtra(EXTRA_LANGUAGE);
        String[] languageCodes = getResources().getStringArray(R.array.language_codes);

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
        if (currentLanguage != null) {
            for (int i = 0; i < languageCodes.length; i++) {
                if (currentLanguage.equals(languageCodes[i])) {
                    spinner.setSelection(i + 1);
                    break;
                }
            }
        }

        continueButton.setOnClickListener(view -> {
            int position = spinner.getSelectedItemPosition();
            if (position <= 0) {
                return;
            }

            Intent intent = new Intent(this, ChoixNiveauActivity.class);
            intent.putExtra(EXTRA_LANGUAGE, languageCodes[position - 1]);
            intent.putExtra(EXTRA_EMAIL, getIntent().getStringExtra(EXTRA_EMAIL));
            intent.putExtra(EasyLingoContract.EXTRA_LEVEL,
                    getIntent().getStringExtra(EasyLingoContract.EXTRA_LEVEL));
            intent.putExtra(EasyLingoContract.EXTRA_USER_ID,
                    getIntent().getIntExtra(EasyLingoContract.EXTRA_USER_ID, -1));
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException exception) {
                Toast.makeText(this, R.string.language_next_unavailable, Toast.LENGTH_LONG).show();
            }
        });
    }
}
