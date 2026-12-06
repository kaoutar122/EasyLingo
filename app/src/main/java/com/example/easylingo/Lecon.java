package com.example.easylingo;

import java.util.Collections;
import java.util.List;

public final class Lecon {
    private final int id;
    private final String titre;
    private final String description;
    private final String example;
    private final String exampleTranslation;
    private final String languageCode;
    private final String level;
    private final List<Vocabulaire> vocabulary;

    Lecon(int id, String titre, String description, String example,
          String exampleTranslation, String languageCode, String level,
          List<Vocabulaire> vocabulary) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.example = example;
        this.exampleTranslation = exampleTranslation;
        this.languageCode = languageCode;
        this.level = level;
        this.vocabulary = Collections.unmodifiableList(vocabulary);
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getExample() {
        return example;
    }

    public String getExampleTranslation() {
        return exampleTranslation;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    public String getLevel() {
        return level;
    }

    public List<Vocabulaire> getVocabulary() {
        return vocabulary;
    }

    @Override
    public String toString() {
        return titre;
    }

    public static final class Vocabulaire {
        private final String mot;
        private final String traduction;

        Vocabulaire(String mot, String traduction) {
            this.mot = mot;
            this.traduction = traduction;
        }

        public String getMot() {
            return mot;
        }

        public String getTraduction() {
            return traduction;
        }
    }
}
