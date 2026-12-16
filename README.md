# GA-TSP

🧬 Genetic algorithm solving the Travelling Salesman Problem with tour visualisation

[![CI](https://github.com/GrahlmanMatthew/GA-TSP/actions/workflows/ci.yml/badge.svg)](https://github.com/GrahlmanMatthew/GA-TSP/actions/workflows/ci.yml)
![GitHub release](https://img.shields.io/github/v/release/GrahlmanMatthew/GA-TSP)

![Route evolution](output/evolution.gif)

## How it works

The **Travelling Salesman Problem (TSP)** asks: given a list of cities, what is the
shortest possible route that visits each city exactly once and returns to the start?
It is one of the most studied problems in computer science — simple to state,
but computationally hard to solve exactly at scale.

This project attacks TSP with a **Genetic Algorithm**. A population of random tours
is evolved over many generations using tournament selection, uniform-order crossover
(UOX) or order crossover (OX), and swap mutation. Fitness is the inverse of total
Euclidean tour distance — shorter routes score higher. After all runs complete, the
program writes four output files: a static tour map, a fitness convergence chart,
a population diversity chart, and an animated GIF of the best tour evolving across
generations.

## Prerequisites

- Java 21
- Maven (or use the included wrapper `./mvnw`)

Optional for pinning the JDK per-project:

```bash
curl -s "https://get.sdkman.io" | bash
sdk env install
```

## Installation and setup

```bash
git clone https://github.com/GrahlmanMatthew/GA-TSP.git
cd GA-TSP
pre-commit install
pre-commit install --hook-type commit-msg
```

## Usage

```bash
./mvnw package
java -jar target/ga-tsp-1.0.0.jar \
  --file data/berlin52.tsp \
  --runs 5 \
  --seed 21 \
  --pop 100 \
  --gens 200 \
  --tourn 6 \
  --crossover ox \
  --crossover-rate 95 \
  --mutation-rate 5 \
  --elitism
```

Output files are written to `output/`.

## Configuration

| Flag | Default | Description |
|---|---|---|
| `--file` | required | Path to a `.tsp` TSPLIB file |
| `--runs` | `1` | Number of independent GA runs |
| `--seed` | `42` | Random seed for reproducibility |
| `--pop` | `100` | Population size |
| `--gens` | `200` | Generations per run |
| `--tourn` | `5` | Tournament size |
| `--crossover` | `ox` | Crossover type: `ox` or `uox` |
| `--crossover-rate` | `95` | Crossover rate (0–100) |
| `--mutation-rate` | `5` | Mutation rate (0–100) |
| `--elitism` | off | Preserve best route each generation |
| `--gif-run` | `0` | Which run index to animate (0-based) |
| `--output` | `output/` | Directory for generated images |

## Running the tests

```bash
./mvnw verify
```
