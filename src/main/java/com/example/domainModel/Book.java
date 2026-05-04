package com.example.domainModel;

import com.example.domainModel.facts.Fact;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Getter
@NoArgsConstructor
public class Book {
    private List<Fact> facts = new ArrayList<>();
    private Random random = new Random();

    public void addFact(Fact fact) {
        facts.add(fact);
    }

    public List<Fact> getInterestingFacts(int threshold) {
        return facts.stream()
                .filter(fact -> fact.isInteresting(threshold))
                .toList();
    }

    public List<Fact> getRandomFacts(int count) {
        List<Fact> allFacts = new ArrayList<>(facts);
        Collections.shuffle(allFacts, random);
        return allFacts.stream().limit(count).toList();
    }
}
