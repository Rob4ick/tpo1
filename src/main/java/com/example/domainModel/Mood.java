package com.example.domainModel;

import com.example.domainModel.facts.Reliability;
import lombok.Getter;

@Getter
public enum Mood {
    SERIOUS(Reliability.ABSOLUTELY_CERTAIN.ordinal()),
    FUNNY(Reliability.PROBABLY_TRUE.ordinal()),
    DRUNK(Reliability.ABSURD.ordinal());

    private final int maxReliability;

    Mood(int maxReliability) {
        this.maxReliability = maxReliability;
    }
}
