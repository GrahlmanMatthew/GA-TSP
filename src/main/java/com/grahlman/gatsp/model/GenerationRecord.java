package com.grahlman.gatsp.model;

/** Immutable snapshot of one generation's statistics. */
public record GenerationRecord(
    int generation,
    double bestFitness,
    double averageFitness,
    double fitnessStdDev,
    Route bestRoute) {}
