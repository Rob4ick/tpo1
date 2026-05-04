package com.example.domainModel;

import com.example.domainModel.facts.Fact;
import lombok.AllArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
public class Editor {
    private int interestLevelThreshold;
    @Setter
    private Mood mood;

    public List<Fact> selectFacts(Book book) {;
        return book.getInterestingFacts(interestLevelThreshold).stream()
                .filter(fact -> fact.getReliability().ordinal() <= mood.getMaxReliability())
                .toList();
    }

    public List<Fact> selectRandomFacts(Book book, int count) {
        return book.getRandomFacts(count).stream()
                .filter(fact -> fact.getReliability().ordinal() <= mood.getMaxReliability())
                .toList();
    }
}
