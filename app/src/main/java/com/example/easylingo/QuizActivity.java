package com.example.easylingo;

import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class QuizActivity extends AppCompatActivity {
    private List<QuestionApprentissage> questions;
    private String language;
    private String level;
    private String theme;
    private int exerciseScore;
    private int exerciseTotal;
    private int currentQuestion;
    private int score;
    private boolean answerSubmitted;
    private boolean resultSaved;
    private long startedAt;
    private JSONArray answers;
    private TextView counter;
    private TextView prompt;
    private TextView feedback;
    private RadioGroup choices;
    private TextView submit;
    private View questionContainer;
    private View resultContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        startedAt = SystemClock.elapsedRealtime();

        language = getIntent().getStringExtra(EasyLingoContract.EXTRA_LANGUAGE);
        level = getIntent().getStringExtra(EasyLingoContract.EXTRA_LEVEL);
        theme = getIntent().getStringExtra(EasyLingoContract.EXTRA_THEME);
        int lessonId = getIntent().getIntExtra(EasyLingoContract.EXTRA_LESSON_ID, 0);
        exerciseScore = getIntent().getIntExtra(EasyLingoContract.EXTRA_EXERCISE_SCORE, 0);
        exerciseTotal = getIntent().getIntExtra(EasyLingoContract.EXTRA_EXERCISE_TOTAL, 0);
        questions = LeconRepository.getQuizQuestions(language, level, lessonId);
        if (questions.isEmpty()) {
            Toast.makeText(this, R.string.quiz_no_questions, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        answers = new JSONArray();
        if (theme == null || theme.trim().isEmpty()) theme = "Général";
        if (language == null) language = "en";
        if (level == null) level = "Débutant";

        ((TextView) findViewById(R.id.quiz_context)).setText(
                getString(R.string.quiz_context_text,
                        LeconRepository.languageName(language), level, theme));
        counter = findViewById(R.id.quiz_counter);
        prompt = findViewById(R.id.quiz_prompt);
        feedback = findViewById(R.id.quiz_feedback);
        choices = findViewById(R.id.quiz_choices);
        submit = findViewById(R.id.quiz_submit);
        questionContainer = findViewById(R.id.quiz_question_container);
        resultContainer = findViewById(R.id.quiz_result_container);
        submit.setOnClickListener(view -> handleSubmit());
        findViewById(R.id.quiz_finish).setOnClickListener(view -> finish());
        showQuestion();
    }

    private void showQuestion() {
        QuestionApprentissage question = questions.get(currentQuestion);
        counter.setText(getString(R.string.exercise_question_count,
                currentQuestion + 1, questions.size()));
        prompt.setText(question.getPrompt());
        feedback.setText("");
        choices.removeAllViews();
        setChoicesEnabled(true);
        for (String choice : question.getChoices()) {
            RadioButton radioButton = new RadioButton(this);
            radioButton.setText(choice);
            radioButton.setTag(choice);
            radioButton.setTextSize(16);
            radioButton.setMinHeight(getResources().getDimensionPixelSize(R.dimen.easylingo_touch));
            choices.addView(radioButton);
        }
        answerSubmitted = false;
        submit.setEnabled(true);
        submit.setText(R.string.quiz_submit);
    }

    private void handleSubmit() {
        if (answerSubmitted) {
            currentQuestion++;
            if (currentQuestion < questions.size()) {
                showQuestion();
            } else {
                showResult();
            }
            return;
        }
        int selectedId = choices.getCheckedRadioButtonId();
        if (selectedId == View.NO_ID) {
            Toast.makeText(this, R.string.exercise_answer_required, Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton selected = findViewById(selectedId);
        String response = selected.getTag() == null
                ? selected.getText().toString() : selected.getTag().toString();
        QuestionApprentissage question = questions.get(currentQuestion);
        boolean correct = response.equalsIgnoreCase(question.getAnswer());
        if (correct) score++;
        feedback.setText((correct ? getString(R.string.exercise_correct)
                : getString(R.string.exercise_incorrect))
                + "\n" + question.getExplanation());
        setChoicesEnabled(false);
        answerSubmitted = true;
        recordAnswer(question, response, correct);
        submit.setText(currentQuestion == questions.size() - 1
                ? R.string.quiz_finish : R.string.quiz_next);
    }

    private void recordAnswer(QuestionApprentissage question, String response, boolean correct) {
        JSONObject item = new JSONObject();
        try {
            item.put("question", question.getPrompt());
            item.put("answer", response);
            item.put("correct_answer", question.getAnswer());
            item.put("correct", correct);
            item.put("explanation", question.getExplanation());
            answers.put(item);
        } catch (JSONException exception) {
            throw new IllegalStateException("Could not record quiz answer", exception);
        }
    }

    private void setChoicesEnabled(boolean enabled) {
        choices.setEnabled(enabled);
        for (int i = 0; i < choices.getChildCount(); i++) {
            choices.getChildAt(i).setEnabled(enabled);
        }
    }

    private void showResult() {
        if (!resultSaved) {
            LearningDatabase database = new LearningDatabase(this);
            try {
                database.saveQuizAttempt(language, level, theme, score, questions.size(),
                        exerciseScore, exerciseTotal, answers.toString(),
                        (SystemClock.elapsedRealtime() - startedAt) / 1000L);
            } finally {
                database.close();
            }
            resultSaved = true;
        }

        questionContainer.setVisibility(View.GONE);
        resultContainer.setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.quiz_result)).setText(
                getString(R.string.quiz_result, score, questions.size()));
        ((TextView) findViewById(R.id.quiz_exercise_result)).setText(
                getString(R.string.quiz_exercise_result, exerciseScore, exerciseTotal));
        ((TextView) findViewById(R.id.quiz_corrections)).setText(formatCorrections());
    }

    private String formatCorrections() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < answers.length(); i++) {
            JSONObject item = answers.optJSONObject(i);
            if (item == null) continue;
            if (text.length() > 0) text.append("\n\n");
            text.append(i + 1).append(". ").append(item.optString("question"));
            text.append("\nTa réponse : ").append(item.optString("answer"));
            text.append("\nRéponse attendue : ").append(item.optString("correct_answer"));
        }
        return text.toString();
    }
}
