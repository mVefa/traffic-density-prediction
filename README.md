# Traffic Density Prediction System (JavaFX + Data Structures Project)

This project is a **traffic density prediction and route optimization** tool built using  
**Java, JavaFX, Graph structures, BFS, queues (FIFO), and a simple prediction model**.  
It was developed as a **Data Structures course project**, focusing on practical use of  
graph algorithms and data handling.

## 📍 Features

- Interactive Turkey map (JavaFX)
- City nodes + weighted roads (Graph structure)
- BFS-based prediction propagation
- Dijkstra-like optimal route calculation
- Traffic history stored in FIFO queues
- Time-of-day and day-of-week weighted prediction model
- Dynamic color-coded road visualization
- Bar chart prediction history
- Simple and intuitive UI

## 🧰 Technologies & Data Structures Used

- **Java 17+**
- **JavaFX** (GUI)
- **Graph (Adjacency List)**
- **BFS traversal**
- **Custom Queue (Circular FIFO)**
- **Weighted shortest path logic**
- **OOP architectural design**

## 📊 Prediction Model

Traffic prediction is calculated using:

- Base traffic value  
- Day-of-week coefficient  
- Time-of-day coefficient  
- Historical FIFO queue  
- Weighted combination of (history + model)

Formula:

```
prediction = 0.6 * historyAverage + 0.4 * modelValue
```

## 🚦 Screenshots

### 1️⃣ Main Interface  
![Main Screen](screenshots/main-screen.png)

### 2️⃣ Traffic Simulation  
![Simulation](screenshots/simulation.png)

### 3️⃣ Optimal Route Visualization  
![Route](screenshots/route.png)

## 🧠 Core Algorithms

### Graph Structure
- Cities are stored as `CityNode`
- Roads are stored as adjacency lists (`Road[]`)
- Max city count: 20

### FIFO Queue
Used for storing historical traffic density values.

### BFS Prediction Flow
BFS walks through all reachable cities and updates model values per road.

### Optimal Route Search
A simplified Dijkstra-like algorithm:

- Road cost = distance × (1 + predictedDensity/100)
- Minimizes total weighted travel cost

## ▶️ How to Run

### 1. Clone
```
git clone https://github.com/mVefa/traffic-density-prediction
```

### 2. Open in IntelliJ IDEA
- IntelliJ automatically detects Maven project
- Ensure JavaFX SDK is installed or configured

### 3. Run
Open the class:
```
com.vefa.traffic.MainApp
```
and click **Run**.

## 📝 License

This project is licensed under the **MIT License**.

## 👤 Author

**Vefa**  
Data Structures Course – Traffic Prediction Project
