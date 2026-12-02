package com.example.easylingo;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

public class LeconRepositoryTest {
    @Test
    public void returnsFourThemedLessonsForEachSupportedLanguage() {
        for (String language : new String[]{"en", "fr", "es", "de"}) {
            List<Lecon> lessons = LeconRepository.getLessons(language, "Débutant");
            assertEquals(4, lessons.size());
            assertEquals(4, lessons.get(0).getVocabulary().size());
        }
    }

    @Test
    public void createsAllFourExerciseTypesForAValidLesson() {
        Lecon lesson = LeconRepository.getLesson(1, "en", "Débutant");
        assertNotNull(lesson);
        List<QuestionApprentissage> exercises = LeconRepository.getExercises(lesson);
        assertEquals(4, exercises.size());
        assertEquals(QuestionApprentissage.Type.CHOIX, exercises.get(0).getType());
        assertEquals(QuestionApprentissage.Type.TEXTE, exercises.get(1).getType());
        assertEquals(QuestionApprentissage.Type.TEXTE, exercises.get(2).getType());
        assertEquals(QuestionApprentissage.Type.CHOIX, exercises.get(3).getType());
        assertFalse(exercises.get(2).getPrompt().isEmpty());
    }

    @Test
    public void addsSentenceExercisesForHigherLevels() {
        assertEquals(5, LeconRepository.getExercises(
                LeconRepository.getLesson(1, "en", "Intermédiaire")).size());
        assertEquals(6, LeconRepository.getExercises(
                LeconRepository.getLesson(1, "en", "Avancé")).size());
    }
}
