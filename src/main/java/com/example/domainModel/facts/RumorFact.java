package com.example.domainModel.facts;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RumorFact implements Fact {
    private String content;
    private Reliability reliability;
    private String ownerName;
    private int interestLevel;

    @Override
    public boolean isInteresting(int threshold) {
        return interestLevel > threshold;
    }
}
