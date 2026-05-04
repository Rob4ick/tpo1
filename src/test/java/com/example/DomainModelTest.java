package com.example;

import com.example.domainModel.Book;
import com.example.domainModel.Editor;
import com.example.domainModel.Mood;
import com.example.domainModel.facts.Fact;
import com.example.domainModel.facts.RandomFact;
import com.example.domainModel.facts.Reliability;
import com.example.domainModel.facts.RumorFact;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class DomainModelTest {

    @Test
    @DisplayName("Редактор возвращает только факты, подходящие по интересу и надежности")
    void test1() {
        Book book = new Book();
        book.addFact(new RumorFact("a", Reliability.ABSOLUTELY_CERTAIN, "Victor", 10));
        book.addFact(new RumorFact("b", Reliability.PROBABLY_TRUE, "Robert", 8));
        book.addFact(new RumorFact("c", Reliability.ABSURD, "Robert", 9));
        book.addFact(new RumorFact("d", Reliability.ABSOLUTELY_CERTAIN, "Robert", 1));

        Editor editor = new Editor(5, Mood.FUNNY);

        List<Fact> facts = editor.selectFacts(book);

        assertEquals(2, facts.size());
        assertEquals("a", facts.get(0).getContent());
        assertEquals("b", facts.get(1).getContent());
    }

    @Test
    @DisplayName("Интересен ли факт?")
    void test2() {
        Fact fact = new RumorFact("x", Reliability.PROBABLY_TRUE, "Robert", 5);

        assertTrue(fact.isInteresting(4));
        assertFalse(fact.isInteresting(6));
    }

    @Test
    @DisplayName("Фильтрация статьи")
    void test3() {
        Book book = new Book();
        book.addFact(new RumorFact("a", Reliability.ABSOLUTELY_CERTAIN, "Robert", 7));
        book.addFact(new RumorFact("b", Reliability.PROBABLY_TRUE, "Robert", 2));
        book.addFact(new RumorFact("c", Reliability.ABSURD, "Robert", 9));

        List<Fact> filtered = book.getInterestingFacts(5);

        assertEquals(2, filtered.size());
        assertEquals("a", filtered.get(0).getContent());
        assertEquals("c", filtered.get(1).getContent());
    }

    @Test
    @DisplayName("Книга без фактов")
    void test4() {
        Book book = new Book();
        Editor editor = new Editor(0, Mood.SERIOUS);

        assertTrue(book.getInterestingFacts(0).isEmpty());
        assertTrue(book.getRandomFacts(3).isEmpty());
        assertTrue(editor.selectFacts(book).isEmpty());
        assertTrue(editor.selectRandomFacts(book, 3).isEmpty());
    }

    @Test
    @DisplayName("isInteresting возвращает true, если interestLevel > threshold")
    void test5() {
        RandomFact fact = new RandomFact("fact", Reliability.PROBABLY_TRUE, "source", 10);

        assertThat(fact.isInteresting(5)).isTrue();
    }

    @Test
    @DisplayName("isInteresting возвращает false, если interestLevel == threshold")
    void test6() {
        RandomFact fact = new RandomFact("fact", Reliability.ABSURD, "source", 5);

        assertThat(fact.isInteresting(5)).isFalse();
    }

    @Test
    @DisplayName("isInteresting возвращает false, если interestLevel < threshold")
    void test7() {
        RandomFact fact = new RandomFact("fact", Reliability.ABSOLUTELY_CERTAIN, "source", 3);

        assertThat(fact.isInteresting(5)).isFalse();
    }

    @Test
    @DisplayName("Геттеры возвращают корректные значения")
    void test8() {
        RandomFact fact = new RandomFact("content", Reliability.ABSURD, "internet", 7);

        assertThat(fact.getContent()).isEqualTo("content");
        assertThat(fact.getReliability()).isEqualTo(Reliability.ABSURD);
    }
}
