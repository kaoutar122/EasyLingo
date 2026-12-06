package com.example.easylingo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class QuestionApprentissage {
    enum Type {
        CHOIX,
        TEXTE
    }

    private final Type type;
    private final String prompt;
    private final String answer;
    private final String explanation;
    private final List<String> choices;

    QuestionApprentissage(Type type, String prompt, String answer,
                          String explanation, List<String> choices) {
        this.type = type;
        this.prompt = prompt;
        this.answer = answer;
        this.explanation = explanation;
        this.choices = Collections.unmodifiableList(new ArrayList<>(choices));
    }

    Type getType() {
        return type;
    }

    String getPrompt() {
        return prompt;
    }

    String getAnswer() {
        return answer;
    }

    String getExplanation() {
        return explanation;
    }

    List<String> getChoices() {
        return choices;
    }
}
