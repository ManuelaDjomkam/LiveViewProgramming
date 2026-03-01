# Implementierung eines einfachen Layouts zur Visualisierung einer Baumstruktur mit Clerk

**Autorin:** Manuela Djomkam Moukam  

---

## Projektbeschreibung

Dieses Projekt implementiert eine interaktive Graph-Visualisierung auf Basis des [LiveViewProgramming (LVP)](https://github.com/denkspuren/LiveViewProgramming)-Frameworks. Mithilfe einer schildkrötenähnlichen Zeichenlogik (Turtle Graphics) können verschiedene Arten von Graphen erstellt und im Browser dargestellt werden. Die Graphen bestehen aus Knoten, Kanten und Pfeilen und stellen hierarchische Beziehungen dar. Zur Positionsberechnung der Knoten kommen zwei Algorithmen zum Einsatz: ein Baum-Algorithmus (angelehnt an den Reingold-Tilford-Algorithmus) sowie ein kreisförmiger Anordnungsalgorithmus.

---

## Voraussetzungen

- **JDK 21 oder JDK 22** (String Templates werden ab JDK 23 nicht mehr unterstützt)
  - Download: [Adoptium Temurin 21](https://adoptium.net/temurin/releases/?version=21)
- Kein weiteres Build-Tool erforderlich – der Code läuft direkt in JShell

---

## Installation & Start

Um das Programm zu starten, führen Sie bitte die folgenden Schritte aus:
Die LVP-Datei befindet sich unter: clerks/Graph/Graph.java

1. Entpacken Sie die Datei "LiveViewProgramming.zip".

2. Navigieren Sie zum Ordner "...\LiveViewProgramming\LiveViewProgramming".

3. Öffnen Sie die Kommandozeile (cmd) in diesem Ordner.

4. Öffnen Sie in der Eingabeaufforderung die JShell-Konsole mit folgendem Befehl: jshell --enable-preview -R-ea

5. Führen Sie in der JShell folgenden Befehl aus: /open lvp.java

6. Geben Sie anschließend diesen Befehl ein: Clerk.view()

7. Öffnen Sie den angezeigten Link (http://localhost:50001) in Ihrem Browser.

8. Führen Sie nun folgenden Befehl in der JShell aus: /open clerks/Graph/Graph.java

9. Warten Sie etwa 3 Sekunden, bis die vollständige Dokumentation in den Browser geladen wird. 

10. Die Dokumentation sollte jetzt in Ihrem Browser sichtbar sein.


6. **Graph-Dokumentation laden:**
   ```
   /open clerks/Graph/Graph.java
   ```

7. Nach ca. 3 Sekunden ist die vollständige Dokumentation im Browser sichtbar.

---

## Projektstruktur

```
LiveViewProgramming/
├── lvp.java                          # LVP-Framework (Server, Clerk, Turtle, ...)
├── web/
│   ├── index.html                    # Browser-Oberfläche
│   └── clerk.css                     # Styling
├── clerks/
│   └── Graph/
│       └── Graph.java                # Haupt-Implementierung (Graphen + Dokumentation)
│   └── Turtle/
│       └── Turtle.java               # Turtle-Zeichenlogik
│   └── Markdown/
│       └── Markdown.java             # Markdown-Rendering
│   └── Input/
│       └── Slider.java               # Interaktive Slider-Komponente
│   └── TicTacToe/
│       └── TicTacToe.java
│   └── Dot/
│       └── Dot.java
├── skills/
│   ├── Text/Text.java                # Hilfsmethoden für Datei-Snippets
│   ├── RGB/RGB.java                  # Farbkonstanten
│   └── ObjectInspector/
│       └── ObjectInspector.java
└── docs/
    └── Considerations.md
```

---

## Implementierte Szenarien

### 1. Einfacher Graph (Simple Graph)
Darstellung eines grundlegenden Graphen mit Kreisknoten und Linien als Kanten. Die Struktur ist hierarchisch, übersichtlich und ohne Überlappungen.

```java
Turtle turtle1 = new Turtle(700, 600);
SimpleGraph simpleGraph = new SimpleGraph(turtle1.width, turtle1.height, GraphType.TREE, GraphDesign.SIMPLE, false);
simpleGraph.buildExampleGraph().computeGraph();

GraphVisualizer gV1 = new GraphVisualizer(turtle1, simpleGraph).drawGraph();
```

---

### 2. Gelabelter Graph (Labeled Graph)
Erweiterung des einfachen Graphen: Jeder Knoten trägt eine Bezeichnung (Buchstaben oder Zahlen), die eine eindeutige Identifizierung ermöglicht.

```java
Turtle turtle2 = new Turtle(900, 500);
LabeledGraph labeledGraph = new LabeledGraph(turtle2.width, turtle2.height, GraphType.TREE, GraphDesign.WITHLABEL, false);
labeledGraph.buildExampleGraph().computeGraph();

GraphVisualizer gV2 = new GraphVisualizer(turtle2, labeledGraph).drawGraph();
```

---

### 3. Graph mit Transitionen (Transition Graph)
Kanten werden zusätzlich mit Beschriftungen versehen. Bei zu wenig Platz wird der Text automatisch gekürzt und mit `...` ergänzt.

```java
Turtle turtle3 = new Turtle(1400, 800);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE, GraphDesign.WITHTRANSITION, false);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
```

---

### 4. Farblicher Graph
Knoten werden mit einem automatisch generierten Farbgradienten eingefärbt. Die Farbe variiert je nach Hierarchieebene. Der Parameter `isColored` wird auf `true` gesetzt.

```java
Turtle turtle3 = new Turtle(1400, 800);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE, GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
```

---

### 5. Zoomfunktion

#### Beispiel: ZoomOut
Der Zoomfaktor beträgt 0.7 und wird bei jedem Aufruf von `zoomOut()` multipliziert (−30% pro Schritt). Unterschreitet der Faktor 0.15, wird nicht weiter verkleinert. `zoomIn()` funktioniert analog mit Faktor 1.15 bis max. 1.6.

```java
Turtle turtle3 = new Turtle(1300, 700);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE, GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.zoomOut();
```

#### Beispiel: Graph in 3×3 Regionen aufteilen – Region 1
`divideGraphIntoRegions(n)` teilt den Graphen in n×n Bereiche auf. Die Regionen sind spaltenweise nummeriert: bei n=3 liegen die Regionen 1–3 in Spalte 1, 4–6 in Spalte 2, 7–9 in Spalte 3.

```java
Turtle turtle3 = new Turtle(1300, 700);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE, GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.divideGraphIntoRegions(3).zoomToRegion(1);
```

#### Beispiel: Region 4 (mittlere Spalte, oben)

```java
Turtle turtle3 = new Turtle(1300, 700);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE, GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.divideGraphIntoRegions(3).zoomToRegion(4);
```

#### Beispiel: Region 7 (letzte Spalte, oben)

```java
Turtle turtle3 = new Turtle(1300, 700);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE, GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.divideGraphIntoRegions(3).zoomToRegion(7);
```

> **Hinweis:** Optimale Ergebnisse werden bei einer Unterteilung in mindestens 3×3 Regionen erzielt.

---

### 6. 🎉 Bonus: Kreis-Layout
Alternativ zum Baum-Layout kann ein kreisförmiges Layout gewählt werden. Dazu wird `GraphType.CIRCLE` statt `GraphType.TREE` übergeben.

```java
Turtle turtle3 = new Turtle(1500, 1000);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.CIRCLE, GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
```

#### Beispiel: Kreis-Layout mit Zoom – 4×4 Regionen, Region 16

```java
Turtle turtle3 = new Turtle(1500, 1000);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.CIRCLE, GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.divideGraphIntoRegions(4).zoomToRegion(16);
```

---

## Klassenübersicht

| Klasse / Interface | Beschreibung |
|--------------------|--------------|
| `TriFunction<T,U,V,R>` | Funktionales Interface für Funktionen mit drei Parametern |
| `NodeKey` | Record: Knotenschlüssel mit Label und Level |
| `Transition` | Record: Übergang zwischen zwei Knoten mit Text |
| `GraphDesign` | Enum: `SIMPLE`, `WITHLABEL`, `WITHTRANSITION` |
| `GraphType` | Enum: `TREE`, `CIRCLE` |
| `Node` | Knoten mit Koordinaten, Kindern, Elternknoten und Übergängen |
| `Region` | Rechteckiger Bereich für die Zoom-Regioneneinteilung |
| `Graph` | Abstrakte Basisklasse mit Methoden zur Graphenerstellung und -berechnung |
| `SimpleGraph` | Einfacher Graph ohne Labels oder Übergänge |
| `LabeledGraph` | Graph mit beschrifteten Knoten |
| `TransitionGraph` | Graph mit beschrifteten Knoten und Kantenbeschriftungen |
| `GraphVisualizer` | Visualisierungslogik: Zeichnen, Farben, Zoom |
| `Zoomer` | Hilfsklasse für Zoom- und Pan-Operationen |

---

## Algorithmen

### `computeTreeNodePositions` (Baumstruktur)
Rekursiver Algorithmus zur Positionierung von Knoten in einer Baumstruktur, angelehnt an den [Reingold-Tilford-Algorithmus](https://rachel53461.wordpress.com/tag/reingold-tilford/). Elternknoten werden über ihren Kindern zentriert; Überlappungen auf gleicher Ebene werden verhindert.

### `computeCircularNodePositions` (Kreisstruktur)
Positioniert Knoten kreisförmig mithilfe von Polarkoordinaten. Jede Tiefenebene des Graphen erhält einen größeren Radius. Kollisionen zwischen Knoten werden durch dynamische Anpassung des Winkels und Radius vermieden.

---

## Verwendete Technologien

- **Java 21** mit Preview-Features (String Templates)
- **JShell** als interaktive Laufzeitumgebung
- **LiveViewProgramming (LVP)** – HTTP-Server mit Server-Sent Events (SSE) für Live-Updates im Browser
- **Turtle Graphics** – Zeichenlogik für die Canvas-Visualisierung
- **HTML5 Canvas** – Rendering im Browser

---

## Lizenz

Dieses Projekt entstand im Rahmen eines Hochschulprojekts.
