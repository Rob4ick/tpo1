package com.example.domainModel;

import com.example.domainModel.facts.Fact;
import com.example.domainModel.facts.Reliability;
import com.example.domainModel.facts.RumorFact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class EditorTest {

    private Editor editor = new Editor(5, Mood.SERIOUS);
    private Book book;

    private Fact fact1 = new RumorFact("a", Reliability.ABSOLUTELY_CERTAIN, "q", 9);
    private Fact fact2 = new RumorFact("b", Reliability.ABSURD, "y", 6);
    private Fact fact3 = new RumorFact("b", Reliability.ABSURD, "y", 2);

    @BeforeEach
    void setUp() {
        book = new Book();
    }

    @Test
    @DisplayName("Редактор выбирает факты по интересу и настроению")
    void test1() {
        book.addFact(fact1);
        book.addFact(fact2);

        List<Fact> result = editor.selectFacts(book);

        assertThat(result).containsExactly(fact1);
    }

    @Test
    @DisplayName("Редактор возвращает пустой список, если факты не соответствуют критериям")
    void test2() {
        book.addFact(fact3);

        List<Fact> result = editor.selectFacts(book);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Редактор возвращает меньше фактов, если в книге недостаточно")
    void test4() {
        book.addFact(fact1);

        List<Fact> result = editor.selectRandomFacts(book, 5);

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("Фильтрует факты по настроению")
    void test5() {
        book.addFact(fact1);
        book.addFact(fact2);

        List<Fact> result = editor.selectRandomFacts(book, 10);

        assertThat(result).containsExactly(fact1);
    }
}