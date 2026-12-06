package com.example.easylingo;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class ApprentissageActivity extends AppCompatActivity {
    private String language;
    private String level;
    private int userId;
    private Lecon selectedLesson;
    private List<Lecon> lessons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apprentissage);

        language = getIntent().getStringExtra(EasyLingoContract.EXTRA_LANGUAGE);
        level = getIntent().getStringExtra(EasyLingoContract.EXTRA_LEVEL);
        userId = getIntent().getIntExtra(EasyLingoContract.EXTRA_USER_ID, -1);
        if (language == null) language = "en";
        if (level == null) level = "Débutant";

        TextView info = findViewById(R.id.tvInfo);
        info.setText(getString(R.string.screen_language_level,
                LeconRepository.languageName(language), level));

        lessons = LeconRepository.getLessons(language, level);
        ListView lessonList = findViewById(R.id.lvLecons);
        lessonList.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_single_choice, lessons));
        lessonList.setOnItemClickListener((parent, view, position, id) ->
                selectedLesson = lessons.get(position));

        findViewById(R.id.btnConsulter).setOnClickListener(view -> {
            if (!requireSelectedLesson()) return;
            Intent intent = lessonIntent(LeconActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnExercices).setOnClickListener(view -> {
            if (!requireSelectedLesson()) return;
            startActivity(lessonIntent(ExercicesActivity.class));
        });

        findViewById(R.id.btnQuiz).setOnClickListener(view -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(EasyLingoContract.EXTRA_LANGUAGE, language);
            intent.putExtra(EasyLingoContract.EXTRA_LEVEL, level);
            intent.putExtra(EasyLingoContract.EXTRA_THEME,
                    selectedLesson == null ? "Général" : selectedLesson.getTitre());
            intent.putExtra(EasyLingoContract.EXTRA_LESSON_ID,
                    selectedLesson == null ? 0 : selectedLesson.getId());
            startActivity(intent);
        });

        findViewById(R.id.btnDictionnaire).setOnClickListener(view -> {
            Intent intent = new Intent();
            intent.putExtra(EasyLingoContract.EXTRA_LANGUAGE, language);
            openFriendActivity("DictionnaireActivity", intent);
        });

        findViewById(R.id.btnProgression).setOnClickListener(view -> {
            Intent intent = new Intent();
            intent.putExtra(EasyLingoContract.EXTRA_USER_ID, userId);
            openFriendActivity("ProgressionActivity", intent);
        });

        findViewById(R.id.btnChangerNiveau).setOnClickListener(view -> {
            Intent intent = new Intent(this, ChoixNiveauActivity.class);
            intent.putExtra(EasyLingoContract.EXTRA_LANGUAGE, language);
            intent.putExtra(EasyLingoContract.EXTRA_LEVEL, level);
            intent.putExtra(EasyLingoContract.EXTRA_USER_ID, userId);
            startActivity(intent);
        });

        findViewById(R.id.btnChangerLangue).setOnClickListener(view -> {
            Intent intent = new Intent(this, ChoixLangueActivity.class);
            intent.putExtra(EasyLingoContract.EXTRA_LANGUAGE, language);
            intent.putExtra(EasyLingoContract.EXTRA_LEVEL, level);
            intent.putExtra(EasyLingoContract.EXTRA_USER_ID, userId);
            startActivity(intent);
        });

        findViewById(R.id.btnDeconnexion).setOnClickListener(view -> {
            Intent intent = new Intent(this, AuthentificationActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private Intent lessonIntent(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        intent.putExtra(EasyLingoContract.EXTRA_LESSON_ID, selectedLesson.getId());
        intent.putExtra(EasyLingoContract.EXTRA_LANGUAGE, language);
        intent.putExtra(EasyLingoContract.EXTRA_LEVEL, level);
        return intent;
    }

    private boolean requireSelectedLesson() {
        if (selectedLesson != null) return true;
        Toast.makeText(this, R.string.choose_lesson_first, Toast.LENGTH_SHORT).show();
        return false;
    }

    private void openFriendActivity(String activityName, Intent intent) {
        intent.setClassName(this, getPackageName() + "." + activityName);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.feature_not_available, Toast.LENGTH_LONG).show();
        }
    }
}
