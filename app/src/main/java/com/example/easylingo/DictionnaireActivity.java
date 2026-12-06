/*
 * Projet : EasyLingo
 * Fichier : DictionnaireActivity.java
 * Description : Recherche de mots, affichage de la traduction et gestion des favoris
 * Responsable(s) :
 * - Jaidane Maria
 */
package com.example.easylingo;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class DictionnaireActivity extends AppCompatActivity {

    // Données fictives (initialisées dans le code, comme demandé par le TP).
    private final Map<String, String> dictionary = new LinkedHashMap<>();
    private final ArrayList<String> words = new ArrayList<>();
    private final ArrayList<String> favorites = new ArrayList<>();

    private ArrayAdapter<String> wordsAdapter;
    private ArrayAdapter<String> favoritesAdapter;

    private TextView translationResult;
    private View favoriteButton;
    private String selectedWord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dictionnaire);

        // Toolbar avec titre et bouton de retour.
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle(R.string.dictionary_title);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Donnée reçue de l'activité précédente (même clé que ChoixLangueActivity).
        String language = getIntent().getStringExtra(ChoixLangueActivity.EXTRA_LANGUAGE);
        TextView languageInfo = findViewById(R.id.language_info);
        languageInfo.setText(getString(R.string.dictionary_language,
                getLanguageName(language)));

        translationResult = findViewById(R.id.translation_result);
        favoriteButton = findViewById(R.id.favorite_button);
        TextInputEditText wordField = findViewById(R.id.word_field);
        ListView wordList = findViewById(R.id.word_list);
        ListView favoritesList = findViewById(R.id.favorites_list);

        dictionary.put("bonjour", "hello");
        dictionary.put("merci", "thank you");
        dictionary.put("chat", "cat");
        dictionary.put("chien", "dog");
        dictionary.put("maison", "house");
        dictionary.put("livre", "book");
        dictionary.put("eau", "water");
        dictionary.put("pomme", "apple");
        words.addAll(dictionary.keySet());

        wordsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, words);
        wordList.setAdapter(wordsAdapter);
        favoritesAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, favorites);
        favoritesList.setAdapter(favoritesAdapter);

        // Filtre la liste pendant la saisie.
        wordField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                wordsAdapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Sélection d'un mot : affichage de sa traduction.
        wordList.setOnItemClickListener((parent, view, position, id) -> {
            selectedWord = (String) parent.getItemAtPosition(position);
            translationResult.setText(getString(R.string.dictionary_result,
                    selectedWord, dictionary.get(selectedWord)));
            favoriteButton.setEnabled(true);
        });

        // Ajout aux favoris puis actualisation de l'affichage.
        favoriteButton.setOnClickListener(view -> {
            if (selectedWord == null) {
                return;
            }
            if (favorites.contains(selectedWord)) {
                Toast.makeText(this, R.string.dictionary_favorite_exists, Toast.LENGTH_SHORT).show();
                return;
            }
            favorites.add(selectedWord);
            favoritesAdapter.notifyDataSetChanged();
            Toast.makeText(this, R.string.dictionary_favorite_added, Toast.LENGTH_SHORT).show();
        });

        // PopupMenu sur un favori.
        favoritesList.setOnItemClickListener((parent, view, position, id) -> {
            String word = favorites.get(position);
            PopupMenu popup = new PopupMenu(this, view);
            popup.getMenuInflater().inflate(R.menu.menu_favorite_popup, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.action_show_translation) {
                    translationResult.setText(getString(R.string.dictionary_result,
                            word, dictionary.get(word)));
                    return true;
                } else if (itemId == R.id.action_remove_favorite) {
                    favorites.remove(word);
                    favoritesAdapter.notifyDataSetChanged();
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dictionnaire, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_clear_favorites) {
            confirmClearFavorites();
            return true;
        } else if (id == R.id.action_help) {
            showHelp();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // AlertDialog de confirmation avant de vider les favoris.
    private void confirmClearFavorites() {
        if (favorites.isEmpty()) {
            Toast.makeText(this, R.string.dictionary_clear_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dictionary_clear_title)
                .setMessage(R.string.dictionary_clear_message)
                .setPositiveButton(R.string.dictionary_yes, (dialog, which) -> {
                    favorites.clear();
                    favoritesAdapter.notifyDataSetChanged();
                })
                .setNegativeButton(R.string.dictionary_no, null)
                .show();
    }

    // AlertDialog d'information.
    private void showHelp() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dictionary_help_title)
                .setMessage(R.string.dictionary_help_message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private String getLanguageName(String languageCode) {
        if (languageCode == null) {
            return getString(R.string.dictionary_language_unknown);
        }
        switch (languageCode.toLowerCase(java.util.Locale.ROOT)) {
            case "en":
                return getString(R.string.language_english);
            case "fr":
                return getString(R.string.language_french);
            case "es":
                return getString(R.string.language_spanish);
            case "de":
                return getString(R.string.language_german);
            default:
                return getString(R.string.dictionary_language_unknown);
        }
    }
}