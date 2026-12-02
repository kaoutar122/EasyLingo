package com.example.easylingo;

import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

public class ExercicesActivity extends AppCompatActivity {
    private List<QuestionApprentissage> questions;
    private String language;
    private String level;
    private String theme;
    private int lessonId;
    private int currentQuestion;
    private int score;
    private boolean answerSubmitted;
    private long startedAt;
    private TextView counter;
    private TextView prompt;
    private TextView feedback;
    private RadioGroup choices;
    private View answerLayout;
    private EditText answerInput;
    private TextView submit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercices);
        startedAt = SystemClock.elapsedRealtime();

        language = getIntent().getStringExtra(EasyLingoContract.EXTRA_LANGUAGE);
        level = getIntent().getStringExtra(EasyLingoContract.EXTRA_LEVEL);
        lessonId = getIntent().getIntExtra(EasyLingoContract.EXTRA_LESSON_ID, -1);
        Lecon lesson = LeconRepository.getLesson(lessonId, language, level);
        if (lesson == null) {
            Toast.makeText(this, R.string.lesson_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        theme = lesson.getTitre();
        questions = LeconRepository.getExercises(lesson);

        ((TextView) findViewById(R.id.exercise_context)).setText(
                getString(R.string.screen_language_level,
                        LeconRepository.languageName(language), level == null ? "" : level));
        counter = findViewById(R.id.exercise_counter);
        prompt = findViewById(R.id.exercise_prompt);
        feedback = findViewById(R.id.exercise_feedback);
        choices = findViewById(R.id.exercise_choices);
        answerLayout = findViewById(R.id.exercise_answer_layout);
        answerInput = findViewById(R.id.exercise_answer);
        submit = findViewById(R.id.exercise_submit);
        submit.setOnClickListener(view -> handleSubmit());
        showQuestion();
    }

    private void showQuestion() {
        QuestionApprentissage question = questions.get(currentQuestion);
        counter.setText(getString(R.string.exercise_question_count,
                currentQuestion + 1, questions.size()));
        prompt.setText(question.getPrompt());
        feedback.setText("");
        choices.removeAllViews();
        choices.setEnabled(true);
        answerInput.setText("");
        answerInput.setEnabled(true);

        boolean isChoice = question.getType() == QuestionApprentissage.Type.CHOIX;
        choices.setVisibility(isChoice ? View.VISIBLE : View.GONE);
        answerLayout.setVisibility(isChoice ? View.GONE : View.VISIBLE);
        for (String choice : question.getChoices()) {
            RadioButton radioButton = new RadioButton(this);
            radioButton.setText(choice);
            radioButton.setTextSize(16);
            radioButton.setTag(choice);
            radioButton.setMinHeight(getResources().getDimensionPixelSize(R.dimen.easylingo_touch));
            choices.addView(radioButton);
        }
        answerSubmitted = false;
        submit.setEnabled(true);
        submit.setText(R.string.exercise_submit);
    }

    private void handleSubmit() {
        if (answerSubmitted) {
            currentQuestion++;
            if (currentQuestion < questions.size()) {
                showQuestion();
            } else {
                finishExercises();
            }
            return;
        }

        String response = getResponse();
        if (response == null || response.trim().isEmpty()) {
            Toast.makeText(this, R.string.exercise_answer_required, Toast.LENGTH_SHORT).show();
            return;
        }
        hideKeyboard();
        QuestionApprentissage question = questions.get(currentQuestion);
        boolean correct = normalize(response).equals(normalize(question.getAnswer()));
        if (correct) score++;
        feedback.setText((correct ? getString(R.string.exercise_correct)
                : getString(R.string.exercise_incorrect))
                + "\n" + question.getExplanation());
        answerSubmitted = true;
        setChoicesEnabled(false);
        answerInput.setEnabled(false);
        submit.setText(currentQuestion == questions.size() - 1
                ? R.string.exercise_to_quiz : R.string.exercise_next);
    }

    private String getResponse() {
        if (questions.get(currentQuestion).getType() == QuestionApprentissage.Type.CHOIX) {
            int selectedId = choices.getCheckedRadioButtonId();
            if (selectedId == View.NO_ID) return null;
            RadioButton selected = findViewById(selectedId);
            Object tag = selected.getTag();
            return tag == null ? selected.getText().toString() : tag.toString();
        }
        return answerInput.getText() == null ? "" : answerInput.getText().toString();
    }

    private void setChoicesEnabled(boolean enabled) {
        choices.setEnabled(enabled);
        for (int i = 0; i < choices.getChildCount(); i++) {
            choices.getChildAt(i).setEnabled(enabled);
        }
    }

    private void finishExercises() {
        long duration = (SystemClock.elapsedRealtime() - startedAt) / 1000L;
        LearningDatabase database = new LearningDatabase(this);
        try {
            database.saveExerciseAttempt(language, level == null ? "" : level,
                    lessonId, score, questions.size(), duration);
        } finally {
            database.close();
        }

        android.content.Intent intent = new android.content.Intent(this, QuizActivity.class);
        intent.putExtra(EasyLingoContract.EXTRA_LANGUAGE, language);
        intent.putExtra(EasyLingoContract.EXTRA_LEVEL, level);
        intent.putExtra(EasyLingoContract.EXTRA_LESSON_ID, lessonId);
        intent.putExtra(EasyLingoContract.EXTRA_THEME, theme);
        intent.putExtra(EasyLingoContract.EXTRA_EXERCISE_SCORE, score);
        intent.putExtra(EasyLingoContract.EXTRA_EXERCISE_TOTAL, questions.size());
        startActivity(intent);
        finish();
    }

    private void hideKeyboard() {
        InputMethodManager manager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) manager.hideSoftInputFromWindow(answerInput.getWindowToken(), 0);
    }

    private String normalize(String value) {
        String withoutAccents = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return TextUtils.join(" ", withoutAccents.toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ").trim().split("\\s+"));
    }
}
