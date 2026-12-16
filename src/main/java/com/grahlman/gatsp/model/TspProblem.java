package com.grahlman.gatsp.model;

/** Metadata from a TSPLIB problem file header. */
public record TspProblem(
    String name, int dimension, String comments, String type, String edgeWeightType) {}
