package com.example.easylingo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class LeconRepository {
    private static final String[] TITLES = {
            "Salutations", "Les nombres", "La famille", "Les couleurs"
    };

    private LeconRepository() {
    }

    static String languageName(String languageCode) {
        if ("fr".equals(languageCode)) return "Français";
        if ("es".equals(languageCode)) return "Espagnol";
        if ("de".equals(languageCode)) return "Allemand";
        return "Anglais";
    }

    static String languageCode(String languageName) {
        if ("Français".equalsIgnoreCase(languageName)) return "fr";
        if ("Espagnol".equalsIgnoreCase(languageName)) return "es";
        if ("Allemand".equalsIgnoreCase(languageName)) return "de";
        return "en";
    }

    static List<Lecon> getLessons(String languageCode, String level) {
        String code = normalizeLanguage(languageCode);
        List<Lecon> lessons = new ArrayList<>();
        for (int id = 1; id <= TITLES.length; id++) {
            lessons.add(createLesson(id, code, level));
        }
        return lessons;
    }

    static Lecon getLesson(int id, String languageCode, String level) {
        if (id < 1 || id > TITLES.length) {
            return null;
        }
        return createLesson(id, normalizeLanguage(languageCode), level);
    }

    static List<QuestionApprentissage> getExercises(Lecon lesson) {
        List<Lecon.Vocabulaire> words = lesson.getVocabulary();
        Lecon.Vocabulaire first = words.get(0);
        Lecon.Vocabulaire second = words.get(1);
        Lecon.Vocabulaire third = words.get(2);
        List<String> translations = translations(words);

        String[] scrambledWords = lesson.getExample().split("\\s+");
        Collections.reverse(Arrays.asList(scrambledWords));
        String scrambled = join(scrambledWords);

        List<QuestionApprentissage> questions = new ArrayList<>();
        questions.add(new QuestionApprentissage(
                QuestionApprentissage.Type.CHOIX,
                "Associe le mot \"" + first.getMot() + "\" à sa traduction.",
                first.getTraduction(),
                first.getMot() + " = " + first.getTraduction(),
                translations));
        questions.add(new QuestionApprentissage(
                QuestionApprentissage.Type.TEXTE,
                "Complète : écris la traduction de \"" + second.getMot() + "\".",
                second.getTraduction(),
                second.getMot() + " = " + second.getTraduction(),
                Collections.<String>emptyList()));
        questions.add(new QuestionApprentissage(
                QuestionApprentissage.Type.TEXTE,
                "Remets ces mots dans l'ordre : " + scrambled,
                lesson.getExample(),
                lesson.getExample() + " = " + lesson.getExampleTranslation(),
                Collections.<String>emptyList()));

        List<String> pairs = new ArrayList<>();
        for (Lecon.Vocabulaire word : words) {
            pairs.add(word.getMot() + " — " + word.getTraduction());
        }
        questions.add(new QuestionApprentissage(
                QuestionApprentissage.Type.CHOIX,
                "Choisis la bonne paire pour \"" + third.getMot() + "\".",
                third.getMot() + " — " + third.getTraduction(),
                third.getMot() + " = " + third.getTraduction(),
                pairs));
        if (!"Débutant".equalsIgnoreCase(lesson.getLevel())) {
            questions.add(new QuestionApprentissage(
                    QuestionApprentissage.Type.TEXTE,
                    "Traduis cette phrase : " + lesson.getExample(),
                    lesson.getExampleTranslation(),
                    lesson.getExample() + " = " + lesson.getExampleTranslation(),
                    Collections.<String>emptyList()));
        }
        if ("Avancé".equalsIgnoreCase(lesson.getLevel())) {
            questions.add(new QuestionApprentissage(
                    QuestionApprentissage.Type.TEXTE,
                    "Traduis dans la langue étudiée : " + lesson.getExampleTranslation(),
                    lesson.getExample(),
                    lesson.getExampleTranslation() + " = " + lesson.getExample(),
                    Collections.<String>emptyList()));
        }
        return questions;
    }

    static List<QuestionApprentissage> getQuizQuestions(String languageCode, String level, int lessonId) {
        List<Lecon> lessons;
        if (lessonId > 0) {
            Lecon lesson = getLesson(lessonId, languageCode, level);
            if (lesson == null) return Collections.emptyList();
            lessons = Collections.singletonList(lesson);
        } else {
            lessons = getLessons(languageCode, level);
        }
        List<QuestionApprentissage> questions = new ArrayList<>();
        for (Lecon lesson : lessons) {
            for (Lecon.Vocabulaire word : lesson.getVocabulary()) {
                List<String> options = translations(lesson.getVocabulary());
                questions.add(new QuestionApprentissage(
                        QuestionApprentissage.Type.CHOIX,
                        "Comment traduit-on \"" + word.getMot() + "\" ?",
                        word.getTraduction(),
                        lesson.getTitre() + " : " + word.getMot() + " = " + word.getTraduction(),
                        options));
            }
            if (!"Débutant".equalsIgnoreCase(level)) {
                List<String> exampleOptions = new ArrayList<>();
                for (int id = 1; id <= TITLES.length; id++) {
                    exampleOptions.add(example(id, normalizeLanguage(languageCode))[1]);
                }
                questions.add(new QuestionApprentissage(
                        QuestionApprentissage.Type.CHOIX,
                        "Comment traduit-on cette phrase : \"" + lesson.getExample() + "\" ?",
                        lesson.getExampleTranslation(),
                        lesson.getExample() + " = " + lesson.getExampleTranslation(),
                        exampleOptions));
            }
        }
        return questions;
    }

    private static Lecon createLesson(int id, String code, String level) {
        String[][] rows = vocabulary(id, code);
        List<Lecon.Vocabulaire> words = new ArrayList<>();
        for (String[] row : rows) {
            words.add(new Lecon.Vocabulaire(row[0], row[1]));
        }
        String[] example = example(id, code);
        String levelDescription = level == null || level.trim().isEmpty()
                ? "Tous niveaux"
                : "Niveau " + level;
        String description;
        switch (id) {
            case 1:
                description = "Apprends les salutations essentielles. " + levelDescription + ".";
                break;
            case 2:
                description = "Découvre les nombres et leur prononciation. " + levelDescription + ".";
                break;
            case 3:
                description = "Parle des membres de la famille. " + levelDescription + ".";
                break;
            default:
                description = "Apprends à nommer les couleurs. " + levelDescription + ".";
                break;
        }
        return new Lecon(id, TITLES[id - 1], description, example[0], example[1],
                code, level, words);
    }

    private static String normalizeLanguage(String code) {
        if ("fr".equals(code) || "es".equals(code) || "de".equals(code)) {
            return code;
        }
        return "en";
    }

    private static String[][] vocabulary(int lessonId, String code) {
        if ("fr".equals(code)) {
            switch (lessonId) {
                case 1: return rows("Bonjour", "Hello", "Au revoir", "Goodbye", "S'il vous plaît", "Please", "Merci", "Thank you");
                case 2: return rows("Un", "One", "Deux", "Two", "Trois", "Three", "Quatre", "Four");
                case 3: return rows("Mère", "Mother", "Père", "Father", "Sœur", "Sister", "Frère", "Brother");
                default: return rows("Rouge", "Red", "Bleu", "Blue", "Vert", "Green", "Jaune", "Yellow");
            }
        }
        if ("es".equals(code)) {
            switch (lessonId) {
                case 1: return rows("Hola", "Bonjour", "Adiós", "Au revoir", "Por favor", "S'il vous plaît", "Gracias", "Merci");
                case 2: return rows("Uno", "Un", "Dos", "Deux", "Tres", "Trois", "Cuatro", "Quatre");
                case 3: return rows("Madre", "Mère", "Padre", "Père", "Hermana", "Sœur", "Hermano", "Frère");
                default: return rows("Rojo", "Rouge", "Azul", "Bleu", "Verde", "Vert", "Amarillo", "Jaune");
            }
        }
        if ("de".equals(code)) {
            switch (lessonId) {
                case 1: return rows("Hallo", "Bonjour", "Auf Wiedersehen", "Au revoir", "Bitte", "S'il vous plaît", "Danke", "Merci");
                case 2: return rows("Eins", "Un", "Zwei", "Deux", "Drei", "Trois", "Vier", "Quatre");
                case 3: return rows("Mutter", "Mère", "Vater", "Père", "Schwester", "Sœur", "Bruder", "Frère");
                default: return rows("Rot", "Rouge", "Blau", "Bleu", "Grün", "Vert", "Gelb", "Jaune");
            }
        }
        switch (lessonId) {
            case 1: return rows("Hello", "Bonjour", "Goodbye", "Au revoir", "Please", "S'il vous plaît", "Thank you", "Merci");
            case 2: return rows("One", "Un", "Two", "Deux", "Three", "Trois", "Four", "Quatre");
            case 3: return rows("Mother", "Mère", "Father", "Père", "Sister", "Sœur", "Brother", "Frère");
            default: return rows("Red", "Rouge", "Blue", "Bleu", "Green", "Vert", "Yellow", "Jaune");
        }
    }

    private static String[] example(int lessonId, String code) {
        if (lessonId == 1) {
            if ("fr".equals(code)) return new String[]{"Bonjour, comment allez-vous ?", "Hello, how are you?"};
            if ("es".equals(code)) return new String[]{"Hola, ¿cómo estás?", "Bonjour, comment vas-tu ?"};
            if ("de".equals(code)) return new String[]{"Guten Morgen, wie geht es dir?", "Bonjour, comment vas-tu ?"};
            return new String[]{"Good morning, how are you?", "Bonjour, comment allez-vous ?"};
        }
        if (lessonId == 2) {
            if ("fr".equals(code)) return new String[]{"J'ai trois livres.", "I have three books."};
            if ("es".equals(code)) return new String[]{"Tengo tres libros.", "J'ai trois livres."};
            if ("de".equals(code)) return new String[]{"Ich habe drei Bücher.", "J'ai trois livres."};
            return new String[]{"I have three books.", "J'ai trois livres."};
        }
        if (lessonId == 3) {
            if ("fr".equals(code)) return new String[]{"Ma soeur aime lire.", "My sister likes to read."};
            if ("es".equals(code)) return new String[]{"Mi hermana lee un libro.", "Ma soeur lit un livre."};
            if ("de".equals(code)) return new String[]{"Meine Schwester liest gern.", "Ma soeur aime lire."};
            return new String[]{"My sister likes to read.", "Ma soeur aime lire."};
        }
        if ("fr".equals(code)) return new String[]{"Le ciel est bleu.", "The sky is blue."};
        if ("es".equals(code)) return new String[]{"El cielo es azul.", "Le ciel est bleu."};
        if ("de".equals(code)) return new String[]{"Der Himmel ist blau.", "Le ciel est bleu."};
        return new String[]{"The sky is blue.", "Le ciel est bleu."};
    }

    private static String[][] rows(String... values) {
        String[][] result = new String[values.length / 2][2];
        for (int i = 0; i < values.length; i += 2) {
            result[i / 2][0] = values[i];
            result[i / 2][1] = values[i + 1];
        }
        return result;
    }

    private static List<String> translations(List<Lecon.Vocabulaire> words) {
        List<String> values = new ArrayList<>();
        for (Lecon.Vocabulaire word : words) {
            values.add(word.getTraduction());
        }
        return values;
    }

    private static String join(String[] words) {
        StringBuilder builder = new StringBuilder();
        for (String word : words) {
            if (builder.length() > 0) builder.append(' ');
            builder.append(word);
        }
        return builder.toString();
    }
}
