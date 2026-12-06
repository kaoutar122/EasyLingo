package com.example.easylingo;

import android.os.Bundle;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class LeconActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {
    private Lecon lesson;
    private String level;
    private TextToSpeech textToSpeech;
    private boolean speechAvailable;
    private long startedAt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecon);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.lecon_titre_defaut);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        startedAt = SystemClock.elapsedRealtime();

        String language = getIntent().getStringExtra(EasyLingoContract.EXTRA_LANGUAGE);
        level = getIntent().getStringExtra(EasyLingoContract.EXTRA_LEVEL);
        int lessonId = getIntent().getIntExtra(EasyLingoContract.EXTRA_LESSON_ID, -1);
        lesson = LeconRepository.getLesson(lessonId, language, level);
        if (lesson == null) {
            Toast.makeText(this, R.string.lesson_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ((TextView) findViewById(R.id.lesson_title)).setText(lesson.getTitre());
        ((TextView) findViewById(R.id.lesson_description)).setText(lesson.getDescription());
        ((TextView) findViewById(R.id.lesson_example)).setText(lesson.getExample());
        ((TextView) findViewById(R.id.lesson_example_translation))
                .setText(lesson.getExampleTranslation());
        populateVocabulary();
        findViewById(R.id.lesson_complete).setOnClickListener(view -> markCompleted());
        textToSpeech = new TextToSpeech(this, this);
    }

    private void populateVocabulary() {
        LinearLayout list = findViewById(R.id.lesson_vocabulary);
        int padding = getResources().getDimensionPixelSize(R.dimen.easylingo_small_space);
        for (Lecon.Vocabulaire word : lesson.getVocabulary()) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, padding, 0, padding);

            TextView wordText = new TextView(this);
            wordText.setText(getString(R.string.lesson_word_pair, word.getMot(), word.getTraduction()));
            wordText.setTextColor(getColor(R.color.easylingo_secondary));
            wordText.setTextSize(16);
            LinearLayout.LayoutParams textParams =
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            row.addView(wordText, textParams);

            MaterialButton speakButton = new MaterialButton(this);
            speakButton.setText(R.string.lesson_listen);
            speakButton.setOnClickListener(view -> speak(word.getMot()));
            row.addView(speakButton);
            list.addView(row);
        }
    }

    private void speak(String text) {
        if (!speechAvailable || textToSpeech == null) {
            Toast.makeText(this, R.string.speech_unavailable, Toast.LENGTH_SHORT).show();
            return;
        }
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lesson-pronunciation");
    }

    private void markCompleted() {
        LearningDatabase database = new LearningDatabase(this);
        try {
            database.markLessonCompleted(
                    lesson.getLanguageCode(),
                    level == null ? "" : level,
                    lesson.getId(),
                    lesson.getVocabulary().size(),
                    (SystemClock.elapsedRealtime() - startedAt) / 1000L);
        } finally {
            database.close();
        }
        Toast.makeText(this, R.string.lesson_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS && textToSpeech != null) {
            int languageStatus = textToSpeech.setLanguage(
                    Locale.forLanguageTag(lesson.getLanguageCode()));
            speechAvailable = languageStatus != TextToSpeech.LANG_MISSING_DATA
                    && languageStatus != TextToSpeech.LANG_NOT_SUPPORTED;
        }
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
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
