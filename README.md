# 🛡️ PrivTrace — Privacy-Preserving Contact Tracing

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-FF0000?style=for-the-badge&logo=java&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![DSA](https://img.shields.io/badge/DSA-Data_Structures_%26_Algorithms-blue?style=for-the-badge)

**PrivTrace** is a modern, dark-themed **JavaFX desktop-based educational simulator** demonstrating privacy-preserving contact tracing using core **Data Structures & Algorithms (DSA)** and **Differential Privacy**. It simulates decentralized exposure tracking without storing real names, phone numbers, or GPS coordinates. The application is designed for educational and demonstration purposes and does not perform real-world contact tracing.

---

## ✨ Key Features & 6 Interactive Views

1. **Dashboard (`DashboardView`):**
   * Live metric cards tracking recorded contacts, proximity edges, Bloom filter fill ratio, exposure alerts, private real cases, and noisy public counts.
   * Rotating ephemeral IDs (`ID-EPH-XXXX`) with optional **5-minute auto-rotation**, one-click **Load demo data**, and live activity feed.
2. **Record Contacts (`ContactView`):**
   * Records bidirectional device encounters and durations (1–1440 min) with strict input validation (`TracingEngine`).
   * Displays the live **Adjacency List** structure in real time.
3. **Infection Reports (`ReportsView`):**
   * Visualizes a **64×8 Bloom Filter bit array** on a live canvas alongside filter statistics ($m$ bits, $k$ hash functions, false-positive rate, and byte savings vs. raw lists).
   * Includes an $O(k)$ constant-time token lookup tester.
4. **Exposure Alerts (`AlertsView`):**
   * Cross-checks local encounters against the server's Bloom filter locally without leaking contact history.
   * Ranks alerts via a **Binary Max-Heap** ($\text{Risk} = \text{Duration} \times 1.5$) into `HIGH`, `MEDIUM`, and `LOW` badges and exposes the level-order heap array.
5. **Privacy Engine (`PrivacyView`):**
   * Uses a **Laplacian Differential Privacy** engine ($\text{Laplace}(0, 1/\epsilon)$) with an interactive $\epsilon$ slider (`0.1` to `3.0`), privacy budget tracker, and a live **Real vs. Noisy** line chart.
6. **Proximity Graph (`GraphView`):**
   * Renders an interactive radial network canvas where edge thickness scales with contact duration and infected nodes are highlighted in red.

---

## 🧠 Data Structures & Algorithms Summary

| Component | Class | Role in System |
| :--- | :--- | :--- |
| **Adjacency List Graph** | `ProximityGraph` | Stores undirected weighted edges (contact minutes) between anonymous device IDs. |
| **Salted Bloom Filter** | `BloomFilter` | SHA-256 double-hashed bit array (`500` capacity, `1%` FPR) for non-reversible infection checks. |
| **Binary Max-Heap** | `MaxHeap` | Priority queue extracting highest-risk exposure alerts first with non-destructive sorted snapshots. |
| **Laplace Mechanism** | `LaplaceMechanism` | Inverse-CDF Laplace noise generator protecting aggregate public-health case releases. |
| **CSPRNG Pseudonyms** | `PseudonymGenerator` | `SecureRandom` token generator producing rotating `ID-EPH-XXXX` identifiers. |

---

## 📸 Screenshots


### 1. Dashboard & Rotating Ephemeral ID
![Dashboard](screenshots/dashboard.png)

### 2. Record Contacts & Live Adjacency List
![Record Contacts](screenshots/record_contacts.png)

### 3. Infection Reports & Bloom Filter Bit Array
![Infection Reports](screenshots/infection_reports.png)

### 4. Ranked Exposure Alerts (Max-Heap)
![Exposure Alerts](screenshots/exposure_alerts.png)

### 5. Differential Privacy Engine
![Privacy Engine](screenshots/privacy_engine.png)

### 6. Proximity Network Graph
![Proximity Graph](screenshots/proximity_graph.png)

---

## 🛠️ Tech Stack
* **Language:** Java 17 (JDK 21 recommended)
* **GUI & Styling:** JavaFX 21.0.5 + Custom Dark CSS (`style.css`)
* **Build Tool:** Apache Maven (`javafx-maven-plugin`)
* **IDE:** Visual Studio Code

---

## 🚀 How to Run Locally

### Prerequisites
* **Java JDK 17** or newer
* **Apache Maven 3.8+** (automatically downloads JavaFX dependencies)

### Steps
1. **Clone the repository:**
   ```bash
   git clone https://github.com/Malaikadev-pk/PrivTrace.git
   cd PrivTrace
   ```

2. **Run using Maven:**
   ```bash
   mvn javafx:run
   ```

3. **Quick Demo Walkthrough:**
   * Click **Load demo data** on the **Dashboard** (loads 8 contacts, 3 positive cases, and 20 community cases).
   * Open **Exposure Alerts** and click **Check my exposure** to inspect ranked alerts and the Max-Heap array.
   * Go to **Privacy Engine**, click **Publish x10**, and move the $\epsilon$ slider to compare real vs. noisy counts.
   * View **Proximity Graph** to inspect the contact network.

---

## 🧪 Running Core Unit Tests (Headless)
To verify the Max-Heap, Bloom Filter, Proximity Graph, Laplace engine, and input validation without launching the GUI (`SelfTest.java`):
```bash
mvn test-compile exec:java -Dexec.mainClass="SelfTest" -Dexec.classpathScope="test"
```
