package com.example.domainModel.facts;

public interface Fact {
    String getContent();
    Reliability getReliability();
    boolean isInteresting(int threshold);
}
