# Swarm Algorithm – Coverage Simulation 🚗🐝

![Swarm Demo](docs/demo.gif)

## 📌 Overview

This project implements a **Swarm Algorithm** based on flocking behavior (Boids model) to simulate a group of autonomous vehicles exploring and covering a 2D environment.

Each vehicle moves according to simple local rules, yet the swarm as a whole exhibits **emergent intelligent behavior**, efficiently covering the entire map without central coordination.

---

## 🧠 What is a Swarm Algorithm?

A **Swarm Algorithm** is a decentralized system inspired by natural collective behavior (e.g., bird flocks, fish schools, insect colonies).

Key characteristics:

* No central control
* Agents follow simple local rules
* Global behavior emerges from interactions

This project is based on the classic **Boids model** (created by Craig Reynolds), using three fundamental rules:

1. **Separation** → avoid collisions
2. **Cohesion** → stay close to neighbours
3. **Alignment** → match direction with neighbours

---

## 🎯 Project Goal

The objective of this simulation is:

> **To evaluate how a swarm of vehicles can efficiently cover a 2D space.**

Each vehicle:

* Moves autonomously
* Interacts only with nearby neighbours
* Contributes to covering the environment

The simulation tracks how well the swarm explores the map over time.

---

## ⚙️ How the Algorithm Works

At each simulation step, every vehicle:

### 1. Computes forces based on 4 rules

* **Cohesion** → move toward average neighbour position
* **Separation** → move away from close neighbours
* **Alignment** → align velocity with neighbours
* **Exploration** → move toward less visited areas

### 2. Combines forces

Each rule contributes with a weight:

```text
acceleration = w1 * cohesion + w2 * separation + w3 * alignment + w4 * exploration
```

### 3. Updates movement

* Velocity is adjusted based on acceleration
* Speed is normalized and limited
* Position is updated accordingly

### 4. Handles environment constraints

* Vehicles bounce off the simulation boundaries

---

## ▶️ How to Run the Project

### Compile:

```bash
javac *.java
```

### Run:

```bash
java Simulation
```

A window will open showing the swarm simulation.

---

## 🔧 Configuration (Simulation.java)

You can tune the simulation via parameters in `Simulation.java` :

### Main parameters

#### 🕒 Simulation speed

```java
static int SLEEP = 8;
```

* Delay between frames (ms)
* Lower = faster simulation

---

#### 🔍 Zoom level

```java
static double SCALE = 0.2;
```

* Controls scaling of the visualization

---

#### 🚗 Number of vehicles

```java
static int NB_VEHICLES = 100;
```

* Number of agents in the swarm
* More vehicles = faster coverage but more collisions

---

#### 🧱 World size

```
static int[] WORLD_SIZE = {1000, 700};
```

* Size of simulation window
* Larger area = harder coverage problem

---

#### 🪜 Total steps

```
static int TOTAL_STEPS = 2000;
```

* Maximum number of simulation steps
* Longer runs may achieve better coverage
* Too long may be inefficient

---

## 📊 Simulation Metrics

At the end of the simulation, several metrics are displayed:

---

### ✅ Coverage

```text
Total coverage: 1.0
280 cells visited among 280 cells in total
```

* **Definition:** percentage of explored cells
* **Interpretation:**

    * `1.0` → full coverage (perfect)
    * lower values → incomplete exploration

---

### 🔁 Average Visits per Cell

```text
Average visits per cell: 714
```

* Measures how often cells are revisited
* **High value → inefficient (too much redundancy)**

---

### 📉 Coverage Uniformity (Variance)

```text
Coverage uniformity (variance): 0.27142859
```

* Measures how evenly the swarm covers the space

| Value | Meaning            |
| ----- | ------------------ |
| Low   | Uniform coverage ✅ |
| High  | Clustering ❌       |

---

### 🔄 Redundancy Ratio

```text
Redundancy ratio: 714.2857
```

* Ratio of total visits vs unique visited cells
* Ideal value: **close to 1**

👉 High value = vehicles revisit same areas too often

---

### ⚡ Coverage Speed

```text
50% coverage reached at step 39
80% coverage reached at step 86
90% coverage reached at step 108
100% coverage reached at step 302
```

* Measures how fast the swarm explores

👉 Faster coverage = better performance

---

### 📍 Visit Distribution

```text
Most visited cell = 985
Least visited cell = 510
Gap = 475
```

* Shows imbalance in exploration

| Metric    | Meaning                    |
| --------- | -------------------------- |
| Small gap | Balanced exploration ✅     |
| Large gap | Some areas over-explored ❌ |

---

## 📈 Interpretation of Example Results

Given:

* **✅ 100% coverage achieved**
* **⚡ Fast exploration (100% in 302 steps)**
* **❌ Very high redundancy (714 visits per cell)**
* **⚠️ Large gap between most/least visited cells**

### Conclusion:

The swarm:

* **Explores quickly** ✅
* **Covers the entire map** ✅
* **But is highly inefficient ❌**

👉 Vehicles revisit the same areas too often
👉 Coverage is not evenly distributed

---

## 🚀 Possible Improvements

* Add **exploration force** toward less visited areas
* Introduce **pheromone-like memory**
* Reduce alignment weight to limit clustering
* Add **obstacle avoidance**
* Implement **adaptive weights**

---

## 🧪 Purpose of the Project

This project demonstrates:

* Emergent behavior from simple rules
* Trade-offs between cohesion and exploration
* How parameter tuning affects swarm intelligence
