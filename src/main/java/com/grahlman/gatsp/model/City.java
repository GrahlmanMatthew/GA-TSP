package com.grahlman.gatsp.model;

/** Immutable (x, y) coordinate of one city in the TSP instance. */
public record City(float x, float y) {

  public float distanceTo(City other) {
    float dx = this.x - other.x;
    float dy = this.y - other.y;
    return (float) Math.sqrt(dx * dx + dy * dy);
  }
}
