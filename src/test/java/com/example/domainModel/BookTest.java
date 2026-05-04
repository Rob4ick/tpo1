package com.example.domainModel;

import com.example.domainModel.facts.Fact;
import com.example.domainModel.facts.Reliability;
import com.example.domainModel.facts.RumorFact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class BookTest {

    private Book book;

    private Fact fact1 = new RumorFact("a", Reliability.ABSOLUTELY_CERTAIN, "q", 7);
    private Fact fact2 = new RumorFact("b", Reliability.ABSOLUTELY_CERTAIN, "y", 3);

    @BeforeEach
    void setUp() {
        book = new Book();
    }

    @Test
    @DisplayName("Добавление факта в книгу")
    void test1() {
        book.addFact(fact1);
        assertThat(book.getFacts()).hasSize(1).contains(fact1);
    }

    @Test
    @DisplayName("Получение интересных фактов по порогу интереса")
    void test2() {
        book.addFact(fact1);
        book.addFact(fact2);

        List<Fact> result = book.getInterestingFacts(5);

        assertThat(result).hasSize(1).containsExactly(fact1);
    }

    @Test
    @DisplayName("Получение интересных фактов, когда их нет")
    void test3() {
        book.addFact(fact2);

        List<Fact> result = book.getInterestingFacts(5);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Получение случайных фактов из книги")
    void test4() {
        for (int i = 0; i < 10; i++) {
            book.addFact(fact2);
        }

        List<Fact> result = book.getRandomFacts(3);

        assertThat(result).hasSize(3);
    }

    @Test
    @DisplayName("Если запрашиваемое количество фактов больше, чем есть в книге, возвращаем все факты")
    void test5() {
        book.addFact(fact1);
        book.addFact(fact2);

        List<Fact> result = book.getRandomFacts(5);

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("Если запрашиваемое количество фактов равно нулю, возвращаем пустой список")
    void test6() {
        book.addFact(fact2);

        List<Fact> result = book.getRandomFacts(0);

        assertThat(result).isEmpty();
    }
}
