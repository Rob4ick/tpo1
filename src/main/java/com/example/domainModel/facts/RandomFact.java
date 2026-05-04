package com.example.domainModel.facts;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RandomFact implements Fact {
    private String content;
    private Reliability reliability;
    private String howItWasFound;
    private int interestLevel;

    @Override
    public boolean isInteresting(int threshold) {
        return interestLevel > threshold;
    }

    @Override
    public String getContent() {
        return content;
    }

    @Override
    public Reliability getReliability() {
        return reliability;
    }
}
