
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

interface TriFunction<T, U, V, R> {

    R apply(T t, U u, V v);
}

record NodeKey(String label, int level) {

    public NodeKey  {
        if (label.length() > 4) {
            label = label.substring(0, 4);
        }
    }
}

record Transition(Node fromNode, Node toNode, String text) {

}

enum GraphDesign {
    SIMPLE,
    WITHLABEL,
    WITHTRANSITION
}

enum GraphType {
    TREE,
    CIRCLE
}

class Node {

    private NodeKey key;
    private double x, y;

    private List<Node> children = new ArrayList<>();
    private Node parent;
    private List<Transition> transitions = new ArrayList<>();

    Node(NodeKey key) {
        this.key = key;
    }

    public NodeKey getKey() {
        return this.key;
    }

    public double getX() {
        return this.x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getY() {
        return this.y;
    }

    public List<Node> getChildren() {
        return this.children;
    }

    public Node getParent() {
        return this.parent;
    }

    public List<Transition> getTransitions() {
        return this.transitions;
    }

    public void setParent(Node parent) {
        this.parent = parent;
    }
}

class Region {

    private final double x1, y1, x2, y2;

    public Region(double x1, double y1, double x2, double y2) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    public double getWidth() {
        return this.x2 - this.x1;
    }

    public double getHeight() {
        return this.y2 - this.y1;
    }

    public double getCenterX() {
        return (this.x1 + this.x2) / 2;
    }

    public double getCenterY() {
        return (this.y1 + this.y2) / 2;
    }
}

abstract class Graph{

    public final double NODE_RADIUS = 15;
    private final double LEVEL_HEIGHT = this.NODE_RADIUS * 8;
    private final double CHILD_SPACING = this.NODE_RADIUS * 3;
    private final int width, height;

    List<Node> nodes = new ArrayList<>();
    Map<NodeKey, Node> nodeMap = new HashMap<>();

    boolean isColored;

    GraphDesign design = GraphDesign.SIMPLE;
    GraphType type = GraphType.TREE;

    public Graph(int width, int height, GraphType type, GraphDesign design, boolean isColored) {
        this.width = width;
        this.height = height;
        this.design = design;
        this.isColored = isColored;
        this.type = type;
    }

    public BiConsumer<List<Node>, Node> addIfNotExist = (list, node) -> {
        if (!list.contains(node)) {
            list.add(node);
        }
    };

    public BiFunction<String, Integer, NodeKey> nodeKeyConstructor = NodeKey::new;

    public void createHierarchy(NodeKey nodeKeyFrom, NodeKey nodeKeyTo) {
        Node fromNode = getNode(nodeKeyFrom);
        Node toNode = getNode(nodeKeyTo);
        addChildrenOrParent(fromNode, toNode);
    }

    public void addChildrenOrParent(Node fromNode, Node toNode) {
        addIfNotExist.accept(fromNode.getChildren(), toNode);
        toNode.setParent(fromNode);
    }

    public Node getRoot() {
        return nodes.get(0);
    }

    public Node getNode(NodeKey key) {
        if (!nodeMap.containsKey(key)) {
            Node node = new Node(key);
            nodes.add(node);
            nodeMap.put(node.getKey(), node);
        }
        return nodeMap.get(key);
    }

    public void removeEdge(NodeKey key) {
        assert nodeMap.containsKey(key) : "The Node you want to remove does not exist.";
        Node node = nodeMap.get(key);
        nodeMap.remove(key);
        nodes.remove(node);
        node.getParent().getChildren().remove(node);
    }

    public Graph computeGraph() {
        Node root = getRoot();
        switch (this.type) {
            case CIRCLE -> computeCircularNodePositions(root, this.width / 2, this.height / 2, Math.min(this.width, this.height) * 0.4);
            default -> computeTreeNodePositions(root, 0, 1);
        }
        return this;
    }

    private double computeTreeNodePositions(Node node, double x, int level) {
        node.setY(level * this.LEVEL_HEIGHT);

        if (node.getChildren().isEmpty()) {
            node.setX(x);
            return x + this.CHILD_SPACING;
        } else {
            double leftX = x;
            double rightX = x;
            for (Node child : node.getChildren()) {
                rightX = computeTreeNodePositions(child, rightX, level + 1);
            }
            node.setX((leftX + rightX - this.CHILD_SPACING) / 2);
            return rightX;
        }
    }

    private void computeCircularNodePositions(Node root, double centerX, double centerY, double maxRadius) {
        int maxDepth = nodes.stream().mapToInt(n -> n.getKey().level()).max().orElse(1);
        root.setX(centerX);
        root.setY(centerY);

        positionNodesRecursively(root, centerX, centerY, maxRadius, 0, 2 * Math.PI, maxDepth, 100);
    }

    private void positionNodesRecursively(Node node, double centerX, double centerY, double maxRadius,
            double startAngle, double endAngle, int maxDepth, double currentRadius) {
        if (node == null) {
            return;
        }

        double nodeAngle = (startAngle + endAngle) / 2;
        node.setX(centerX + currentRadius * Math.cos(nodeAngle));
        node.setY(centerY + currentRadius * Math.sin(nodeAngle));

        int childCount = node.getChildren().size();
        if (childCount > 0) {
            double angleStep = Math.abs(endAngle - startAngle) / childCount;
            double radiusIncrement = (NODE_RADIUS * 2 + CHILD_SPACING);

            double nextRadius = currentRadius + radiusIncrement;

            double minAngleStep = 2 * Math.asin((CHILD_SPACING / 2) / Math.max(nextRadius, 1e-6));
            if (angleStep < minAngleStep) {
                nextRadius = (CHILD_SPACING / 2) / Math.sin(Math.max(angleStep / 2, 1e-6));
            }

            double childAngle = startAngle;
            for (Node child : node.getChildren()) {
                double childEndAngle = childAngle + angleStep;
                positionNodesRecursively(child, centerX, centerY, maxRadius,
                        childAngle, childEndAngle, maxDepth, nextRadius);
                childAngle = childEndAngle;
            }
        }
    }

    public abstract Graph buildExampleGraph();
}

 class SimpleGraph extends Graph {

    public SimpleGraph(int width, int height, GraphType type, GraphDesign design, boolean isColored) {
        super(width, height, type, design, isColored);
        assert this.design == GraphDesign.SIMPLE : this.design + " is not allow as design for a simple graph";

    }

    public void addEdge(int levelFrom, int posFrom) {
        NodeKey nodeKeyFrom = nodeKeyConstructor.apply(Integer.toString(posFrom), levelFrom);
        NodeKey nodeKeyTo = nodeKeyConstructor.apply(Integer.toString(getNodesNbrInLevel(levelFrom + 1) + 1), levelFrom + 1);

        createHierarchy(nodeKeyFrom, nodeKeyTo);
    }

    private int getNodesNbrInLevel(int level) {
        List<Node> nodesInLevel = nodes.stream()
                .filter(n -> n.getKey().level() == level - 1)
                .flatMap((node -> node.getChildren().stream()))
                .toList();
        return nodesInLevel.size();
    }

    @Override
    public Graph buildExampleGraph() {
        //add five children to the root node
        addEdge(1, 1);
        addEdge(1, 1);
        addEdge(1, 1);
        addEdge(1, 1);
        addEdge(1, 1);

        //add three children to the second children of the root node
        addEdge(2, 2);
        addEdge(2, 2);
        addEdge(2, 2);

        //add five children to the fourth children of the root node
        addEdge(2, 4);
        addEdge(2, 4);
        addEdge(2, 4);
        addEdge(2, 4);
        addEdge(2, 4);

        addEdge(3, 4);
        addEdge(3, 4);
        addEdge(3, 4);
        addEdge(3, 4);
        addEdge(3, 4);
        addEdge(4, 4);
        return this;
    }
}

class LabeledGraph extends Graph {

    public LabeledGraph(int width, int height, GraphType type, GraphDesign design, boolean isColored) {
        super(width, height, type, design, isColored);
        assert this.design == GraphDesign.WITHLABEL : this.design + " is not allow as design for a labeled graph";
    }

    public void addEdge(String from, String to, int levelFrom) {

        NodeKey nodeKeyFrom = nodeKeyConstructor.apply(from, levelFrom);
        NodeKey nodeKeyTo = nodeKeyConstructor.apply(to, levelFrom + 1);
        createHierarchy(nodeKeyFrom, nodeKeyTo);
    }

    @Override
    public Graph buildExampleGraph() {
        addEdge("A", "B", 1);
        addEdge("A", "C", 1);

        addEdge("A", "D", 1);
        addEdge("A", "E", 1);
        addEdge("A", "G", 1);

        addEdge("B", "B_1", 1);
        addEdge("B", "B_2", 2);
        addEdge("B", "B_3", 2);
        addEdge("B", "B_4", 2);

        addEdge("G", "G_1", 2);
        addEdge("G", "G_2", 2);
        addEdge("G", "G_3", 2);

        addEdge("D", "D_1", 2);
        addEdge("D", "D_2", 2);
        addEdge("D", "D_3", 2);
        addEdge("D", "D_4", 2);
        addEdge("D", "D_5", 2);

        addEdge("C", "C_1", 2);
        addEdge("C", "C_2", 2);

        addEdge("E", "E_1", 2);
        addEdge("E", "E_2", 2);
        addEdge("E", "E_3", 2);

        addEdge("E_3", "F_1", 3);
        addEdge("E_3", "F_2", 3);
        addEdge("E_3", "F_3", 3);
        addEdge("E_3", "F_4", 3);

        return this;
    }
}

 class TransitionGraph extends Graph {

    public TransitionGraph(int width, int height, GraphType type, GraphDesign design, boolean isColored) {
        super(width, height, type, design, isColored);
        assert this.design == GraphDesign.WITHTRANSITION : this.design + " is not allow as design for a transition graph";
    }

    public void addEdge(String from, String to, int levelFrom, String transitionText) {

        NodeKey nodeKeyFrom = nodeKeyConstructor.apply(from, levelFrom);
        NodeKey nodeKeyTo = nodeKeyConstructor.apply(to, levelFrom + 1);

        Node fromNode = getNode(nodeKeyFrom);
        Node toNode = getNode(nodeKeyTo);

        addChildrenOrParent(fromNode, toNode);

        if (hasTransitionText(transitionText)) {
            TriFunction<Node, Node, String, Transition> transitionConstructor = Transition::new;
            Transition transition = transitionConstructor.apply(fromNode, toNode, transitionText);
            fromNode.getTransitions().add(transition);
        }
    }

    private boolean hasTransitionText(String transitionText) {
        return transitionText != null && !transitionText.isEmpty();
    }

    @Override
    public Graph buildExampleGraph() {
        addEdge("A", "B", 1, "a transition to b");
        addEdge("A", "C", 1, "a transition to c");
        addEdge("A", "D", 1, "a transition to d");
        addEdge("A", "E", 1, "a transition to e");
        addEdge("A", "F", 1, "a transition to f");
        addEdge("A", "G", 1, "a transition to g");

        addEdge("F", "F_1", 2, "f transition to f_1");
        addEdge("F", "F_2", 2, "f transition to f_2");
        addEdge("F", "F_3", 2, "f transition to f_2");

        addEdge("F_2", "H_1", 3, "f_2 transition to h_1");
        addEdge("F_2", "H_2", 3, "f_2 transition to h_2");
        addEdge("F_2", "H_3", 3, "f_2 transition to h_3");

        addEdge("B", "B_1", 2, "b transition to b_1");
        addEdge("B", "B_2", 2, "b transition to b_2");
        addEdge("B", "B_3", 2, "b transition to b_3");
        addEdge("B", "B_4", 2, "b transition to b_4");

        addEdge("B_1", "I_1", 3, "b_1 transition to i_1");
        addEdge("B_1", "I_2", 3, "b_1 transition to i_2");
        addEdge("B_1", "I_3", 3, "b_1 transition to i_3");
        addEdge("B_1", "I_4", 3, "b_1 transition to i_4");
        addEdge("B_3", "K_1", 3, "b_3 transition to k_1");
        addEdge("B_3", "K_2", 3, "b_3 transition to k_2");

        addEdge("D", "D_1", 2, "d transition to d_1");
        addEdge("D", "D_2", 2, "d transition to d_2");
        addEdge("D", "D_3", 2, "d transition to d_3");

        addEdge("G", "G_1", 2, "g transition to g_1");
        addEdge("G", "G_2", 2, "g transition to g_2");
        addEdge("G", "G_3", 2, "g transition to g_3");
        addEdge("G", "G_4", 2, "g transition to g_3");

        addEdge("C", "C_1", 2, "c transition to c_1");
        addEdge("C", "C_2", 2, "c transition to c_2");
        addEdge("C", "C_3", 2, "c transition to c_3");

        addEdge("C_2", "O", 3, "c_2 to 0");
        addEdge("C_2", "1", 3, "c_2 to 1");
        addEdge("C_3", "5", 3, "c_3 to 5");
        addEdge("C_3", "17", 3, "c_3 to 17");
        addEdge("C_3", "25", 3, "c_3 to 25");
        addEdge("C_3", "23", 3, "c_3 to 23");

        addEdge("E", "E_1", 2, "e transition to e_1");
        addEdge("E", "E_2", 2, "e transition to e_2");
        addEdge("E", "E_3", 2, "e transition to e_3");

        addEdge("E_2", "V", 3, "e_2 to v");

        addEdge("V", "V_1", 4, "v to v_1");
        addEdge("V", "V_2", 4, "v to v_2");
        addEdge("V", "V_3", 4, "v to v_3");
        addEdge("V_2", "a", 5, "v_2 to a");
        addEdge("V_2", "b", 5, "v_2 to b");
        addEdge("V_2", "c", 5, "v_2 to c");
        addEdge("V_2", "d", 5, "v_2 to d");

        addEdge("K_1", "U", 4, "k_1 to u");
        addEdge("K_1", "l", 4, "k_1 to l");
        addEdge("K_2", "P", 4, "k_2 to p");
        addEdge("K_2", "O", 4, "k_2 to 0");
        addEdge("K_2", "Ä", 4, "k_2 to ä");
        addEdge("D_1", "K", 3, "d_1 to k");
        addEdge("D_1", "Ü", 3, "d_1 to ü");
        addEdge("C_1", "H", 3, "c_1 to h");
        addEdge("C_1", "p", 3, "c_1 to p");
        return this;
    }
}

class GraphVisualizer {

    private int width, height;
    private Zoomer zoomer;
    private Region[][] regions;
    private boolean isZoom;
    private boolean isColored;

    Turtle turtle;
    Graph graph;

    GraphVisualizer(Turtle turtle, Graph graph) {
        this.width = turtle.width;
        this.height = turtle.height;
        this.graph = graph;
        this.turtle = turtle;
        this.isColored = graph.isColored;
        this.zoomer = new Zoomer(turtle, graph);
    }

    public GraphVisualizer drawGraph() {
        turtle.reset();
        if (graph.type == GraphType.TREE) {
            turtle.penUp().left(90).forward(this.height / 3).right(90);
        }

        if (this.isZoom) {
            zoomer.applyZoomAndPan();
            this.isZoom = false;
        }

        switch (graph.design) {
            case WITHLABEL -> {
              drawNode();
              drawLabel();
              drawArrow();
            }
            case WITHTRANSITION -> {
              drawNode();
              drawLabel();
              drawArrow();
              drawTransition();
            }
            default -> {
             drawNode();
             drawArrow();
            }
        }
        return this;
    }

    public GraphVisualizer divideGraphIntoRegions(int n) {
        assert n >= 2 : "The minimum required to divide the graph is 2, which means 2x2";

        double[] bounds = calculateGraphBounds();
        createRegions(n, bounds);

        return this;
    }

    private double[] calculateGraphBounds() {
        Node root = graph.getRoot();
        double maxX = Double.MIN_VALUE;
        double minX = Double.MAX_VALUE;
        double maxY = Double.MIN_VALUE;
        double minY = Double.MAX_VALUE;

        for (Node node : graph.nodes) {
            double distance = calculateDistance(root, node);
            double angle = calculateAngle(root, node);
            double x = distance * Math.cos(Math.toRadians(angle));
            double y = distance * Math.sin(Math.toRadians(angle));
            maxX = Math.max(maxX, x);
            minX = Math.min(minX, x);
            maxY = Math.max(maxY, y);
            minY = Math.min(minY, y);
        }

        return new double[]{minX, minY, maxX, maxY};
    }

    private void createRegions(int n, double[] bounds) {
        double padding = graph.NODE_RADIUS * 2;
        final double finalMinX = bounds[0] - padding;
        final double finalMinY = bounds[1] - padding;
        final double regionWidth = (bounds[2] + (2 * padding) - bounds[0]) / n;
        final double regionHeight = (bounds[3] + (2 * padding) - bounds[1]) / n;

        this.regions = new Region[n][n];

        IntStream.range(0, n).forEach(i -> {
            IntStream.range(0, n).forEach(j -> {
                double x1 = finalMinX + (i * regionWidth);
                double y1 = finalMinY + (j * regionHeight);
                double x2 = x1 + regionWidth;
                double y2 = y1 + regionHeight;
                this.regions[i][j] = new Region(x1, y1, x2, y2);
            });
        });
    }

    private Region getRegion(int m) {
        assert m >= 1 && m <= regions.length * regions.length : "Invalid region number";
        int row = (m - 1) / this.regions.length;
        int col = (m - 1) % this.regions.length;
        return this.regions[row][col];
    }

    public GraphVisualizer zoomToRegion(int m) {
        assert m >= 1 : "Please select the region you want to zoom in: " + m +" is not valid";
        Region region = getRegion(m);

        double regionWidth = region.getWidth();
        double regionHeight = region.getHeight();

        double zoomFactorX = this.width / regionWidth;
        double zoomFactorY = this.height / regionHeight;
        double zoomFactor = Math.min(zoomFactorX, zoomFactorY);

        double panX = -region.getCenterX();
        double panY = -region.getCenterY();
        zoomFactor = zoomFactor > 1.3 ? 1.3 : zoomFactor;
        zoomer.setZoomFactor(zoomFactor);
        zoomer.setPanX(panX);
        zoomer.setPanY(panY);
        this.isZoom = true;

        drawGraph();
        return this;
    }

    public GraphVisualizer zoomOut() {
        double zoomFactor = zoomer.calculateZoomOutFactor();
        zoomer.setZoomFactor(zoomFactor);
        this.isZoom = true;
        drawGraph();
        return this;
    }

    public GraphVisualizer zoomIn() {
        double zoomFactor = zoomer.calculateZoomInFactor();
        zoomer.setZoomFactor(zoomFactor);
        this.isZoom = true;
        drawGraph();
        return this;
    }

    private void drawNode() {
        Node root = graph.getRoot();
        int maxLevel = graph.nodes.stream().mapToInt(n -> n.getKey().level()).max().orElse(0);
        int[] colors = generateGradientColors(maxLevel);

        graph.nodes.stream()
                .forEach(node -> {
                    moveToNode(root, node, true);

                    drawCircle(this.turtle, graph.NODE_RADIUS);
                    if (this.isColored) {
                        int color = colors[node.getKey().level() - 1];
                        turtle.color(color);
                        turtle.fillCircle(graph.NODE_RADIUS).penUp();
                        turtle.color(0);
                    }
                    turtle.penUp();

                    moveToNode(root, node, false);
                });
    }

    private void drawArrow() {
        Node root = graph.getRoot();
        List<Node> parents = graph.nodes.stream()
                .filter(parent -> !parent.getChildren().isEmpty())
                .collect(Collectors.toList());
        Consumer<Node> drawArrow = parent -> parent.getChildren().forEach(child -> {
            double distance = calculateDistance(parent, child) - (graph.NODE_RADIUS * 2);
            moveToDistance(parent, child, graph.NODE_RADIUS, true);
            turtle.penDown().forward(distance);
            drawArrowHead();
            turtle.penUp();
            moveToDistance(parent, child, graph.NODE_RADIUS + distance, false);
        });

        parents.forEach(parent -> {
            moveToNode(root, parent, true);
            turtle.right(-calculateAngle(root, parent));
            drawArrow.accept(parent);
            turtle.right(calculateAngle(root, parent));
            moveToNode(root, parent, false);
        });
    }

    private void drawArrowHead() {
        turtle.right(30).backward(10).forward(10).left(60).backward(10).forward(10).right(30);
    }

    private void drawTransition() {
        Node root = graph.getRoot();
        List<Node> parents = graph.nodes.stream()
                .filter(parent -> !parent.getChildren().isEmpty())
                .collect(Collectors.toList());

        Consumer<Node> drawTransitions = parent -> {
            parent.getChildren().forEach(child -> {
                moveToDistance(parent, child, graph.NODE_RADIUS, true);
                drawSingleTransition(parent, child);
                moveToDistance(parent, child, graph.NODE_RADIUS, false);
            });
        };

        parents.forEach(parent -> {
            moveToNode(root, parent, true);
            turtle.right(-calculateAngle(root, parent));
            drawTransitions.accept(parent);
            turtle.right(calculateAngle(root, parent));
            moveToNode(root, parent, false);
        });
    }

    private void drawSingleTransition(Node parent, Node child) {
        Optional<Transition> transitionOptional = parent.getTransitions().stream()
                .filter(trans -> trans.toNode() == child)
                .findFirst();
        if (transitionOptional.isPresent()) {
            Transition trans = transitionOptional.get();
            drawTransitionText(trans.text(), calculateDistance(parent, child), calculateAngle(parent, child));
        }
    }

    private void drawTransitionText(String transition, double distance, double angle) {
        int ratio = (int) (distance / (transition.length() * turtle.textSize));
        int transWidth = (int) Math.abs((distance / turtle.textSize) - 3);

        transition = ratio > 0 ? transition : transition.substring(0, transWidth).concat("...");
        double rotate;
        if (angle >= -100 && angle < 100) {
            rotate = -90;
        } else {
            rotate = 90;
        }
        double lineToText = 3;

        turtle.forward((distance - (2 * graph.NODE_RADIUS)) / 2).right(rotate).forward(lineToText);

        turtle.penDown();
        turtle.text(transition);
        turtle.penUp();

        turtle.backward(lineToText).left(rotate).backward((distance - (2 * graph.NODE_RADIUS)) / 2);
    }

    private void drawLabel() {
        Node root = graph.getRoot();
        for (Node node : graph.nodes) {
            double angle = calculateAngle(root, node);
            double distance = calculateDistance(root, node);

            moveToNode(root, node, true);

            turtle.right(-angle - 90).penDown();
            turtle.text(node.getKey().label());
            turtle.penUp().right(angle + 90).backward(distance).right(-angle);
        }
    }

    private int[] generateGradientColors(int numColors) {
        Color startColor = getRandomColor();
        Color endColor = getRandomColor();
        int startRGB = startColor.getRGB();
        int endRGB = endColor.getRGB();
        int startAlpha = (startRGB >> 24) & 0xFF;
        int endAlpha = (endRGB >> 24) & 0xFF;

        return IntStream.range(0, numColors)
                .mapToObj(i -> {
                    float ratio = (float) i / (numColors - 1);
                    int r = (int) (((startRGB >> 16) & 0xFF) + (((endRGB >> 16) & 0xFF) - ((startRGB >> 16) & 0xFF)) * ratio);
                    int g = (int) (((startRGB >> 8) & 0xFF) + (((endRGB >> 8) & 0xFF) - ((startRGB >> 8) & 0xFF)) * ratio);
                    int b = (int) ((startRGB & 0xFF) + ((endRGB & 0xFF) - (startRGB & 0xFF)) * ratio);
                    int a = (int) (startAlpha + (endAlpha - startAlpha) * ratio * 1000);
                    return (a << 24) | (r << 16) | (g << 8) | b;
                })
                .mapToInt(Integer::intValue)
                .toArray();
    }

    private Color getRandomColor() {
        Random random = new Random();
        float hue = random.nextFloat();
        float saturation = 0.2f + random.nextFloat() * 0.6f;
        float brightness = 0.7f + random.nextFloat() * 0.3f;
        return Color.getHSBColor(hue, saturation, brightness);
    }

    private void moveToNode(Node from, Node to, boolean forward) {
        moveToDistance(from, to, calculateDistance(from, to), forward);
    }

    private void moveToDistance(Node from, Node to, double distance, boolean forward) {
        double angle = calculateAngle(from, to);
        if (forward) {
            turtle.right(angle).forward(distance);
        } else {
            turtle.backward(distance).left(angle);
        }
    }

    private double calculateAngle(Node from, Node to) {
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        return Math.atan2(dy, dx) * 180 / Math.PI;
    }

    private double calculateDistance(Node from, Node to) {
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    private void drawCircle(Turtle turtle, double radius) {
        int numSteps = 36;
        double stepAngle = 360.0 / numSteps;
        double stepSize = 2 * Math.PI * radius / numSteps;

        turtle.penUp();
        turtle.forward(radius);
        turtle.left(90);
        turtle.penDown();

        for (int i = 0; i < numSteps; i++) {
            turtle.forward(stepSize);
            turtle.left(stepAngle);
        }
        turtle.penUp();
        turtle.right(90);
        turtle.backward(radius);
    }
}

class Zoomer {

    private final double ZOOM_OUT_FACTOR = 0.7;
    private final double ZOOM_IN_FACTOR = 1.15;

    private Graph graph;
    private int width, height;
    private double panX, panY;
    private double zoomFactor = 1;
    private Turtle turtle;

    public Zoomer(Turtle turtle, Graph graph) {
        this.turtle = turtle;
        this.graph = graph;
        this.width = turtle.width;
        this.height = turtle.height;
    }

    public void setZoomFactor(double zoomFactor) {
        this.zoomFactor = zoomFactor;
    }

    public void setPanX(double panX) {
        this.panX = panX;
    }

    public void setPanY(double panY) {
        this.panY = panY;
    }

    public double calculateZoomOutFactor() {
        if (this.zoomFactor <= 0.15) {
            return this.zoomFactor;
        }

        this.zoomFactor *= this.ZOOM_OUT_FACTOR;
        return this.zoomFactor;
    }

    public double calculateZoomInFactor() {
        if (this.zoomFactor >= 1.6) {
            return this.zoomFactor;
        }
        this.zoomFactor *= this.ZOOM_IN_FACTOR;
        return this.zoomFactor;
    }

    public void applyZoomAndPan() {
        turtle.resetTransform();
        turtle.pan(this.width / 2, this.panY != 0 ? 0 : this.height / 2);
        turtle.zoom(this.zoomFactor);
        turtle.pan(-this.width / 2 + this.panX, this.panY != 0 ? this.panY : -this.height / 2);
    }
}

Clerk.markdown(STR.
""" 
# Titel: Implementierung eines einfachen Layouts zur Visualisierung einer Baumstruktur mit Clerk

<p style="text-align: right;">

**Manuela Djomkam Moukam** 

**Matrikelnummer: 5032714**
</p>

Diese Dokumentation erklärt, wie mithilfe einer schildkrötenähnlichen Zeichenlogik verschiedene Arten von Graphen erstellt und angezeigt werden können.
Der Graph setzt sich zusammen aus Knoten, Kanten und Pfeilen und stellt eine Beziehung zwischen den Knoten dar.
Zur Berechnung der Knotenpositionen im Graphen kommen zwei Algorithmen zum Einsatz, die im Abschnitt [II.1.2 Algorithmen](#algorithmen) erklärt werden.


## I. Szenarien
Die implementierten Szenarien erfüllen alle Anforderungen des Funktionsversprechens, allerdings zeigt die Zoom-Funktion 
optimale Ergebnisse bei einer Aufteilung des Graphen in mindestens 3x3 Regionen (n ≥ 3). 
Der Abschnitt [I.6. Szenario: Kreis-Layout](#bonus) beschreibt ein zusätzliches Szenario, das nicht im Funktionsversprechen enthalten war.

### I.1. Szenario: Einfacher Graph mit Knoten und Kanten 

In diesem Szenario wird ein grundlegender Graph dargestellt. Er besteht aus Kreisen, die als
Knoten fungieren, und Linien, die diese Knoten als Kanten verbinden. Die Struktur ist
hierarchisch aufgebaut, wobei sich die Knoten auf verschiedenen Ebenen befinden und durch
die Kanten in Beziehung gesetzt werden. Die Anordnung ist klar und übersichtlich, ohne
Überlappungen zwischen den Knoten.

```java
\{Text.cutOut("./clerks/Graph/Graph.java", "// SimpleGraph")}
```
 """);

// SimpleGraph
Turtle turtle1 = new Turtle(700, 600);
SimpleGraph simpleGraph = new SimpleGraph(turtle1.width, turtle1.height,GraphType.TREE,GraphDesign.SIMPLE, false);
simpleGraph.buildExampleGraph().computeGraph();

GraphVisualizer gV1 = new GraphVisualizer(turtle1, simpleGraph).drawGraph();
 // SimpleGraph

Clerk.markdown(STR.
""" 
<span style="color: #4EAF60; font-weight: bold;">Dieses Szenario erfüllt die Erwartungen aus dem Funktionsversprechen.</span>
""");
 
Clerk.markdown(STR.
""" 
### I.2. Szenario: Gelabelter Graph (Knoten sind benannt)
Dieses Szenario erweitert den einfachen Graphen um Beschriftungen. Jeder Knoten (Kreis)
enthält nun eine Bezeichnung, typischerweise Buchstaben oder Zahlen. Diese Labels geben
jedem Knoten eine eindeutige Identität und ermöglichen es, spezifische Elemente im
Graphen leichter zu referenzieren und zu verstehen.


```java
\{Text.cutOut("./clerks/Graph/Graph.java", "// LabeledGraph")}
```
 """);

 // LabeledGraph
Turtle turtle2 = new Turtle(900, 500);
LabeledGraph labeledGraph = new LabeledGraph(turtle2.width, turtle2.height, GraphType.TREE,GraphDesign.WITHLABEL, false);
labeledGraph.buildExampleGraph().computeGraph();

GraphVisualizer gV1 = new GraphVisualizer(turtle2, labeledGraph).drawGraph();
 // LabeledGraph

 Clerk.markdown(STR.
 """ 
 <span style="color: #4EAF60; font-weight: bold;">Dieses Szenario erfüllt die Erwartungen an die Funktionalität.</span>
 """);
  

Clerk.markdown(STR.
""" 
### I.3. Szenario: Graph mit Transitionen
Hier werden nicht nur die Knoten, sondern auch die Kanten mit Informationen versehen.
Die Linien zwischen den Knoten tragen nun Beschriftungen, die den Übergang zwischen
den Knoten näher spezifizieren. Hier wird eine Logik implementiert, die sicherstellt, dass der Transitionstext lesbar bleibt und nicht über die Grenzen der Verbindungslinie zwischen den Knoten hinausgeht. 
Bei zu wenig Platz wird der Text gekürzt und mit Auslassungspunkten versehen.

1- Berechnung des Verhältnisses:

 ```java
int ratio = (int) (distance / (transition.length() * turtle.textSize));
```
- Bestimmt das Verhältnis zwischen dem verfügbaren Platz (distance) und der Länge des Textes multipliziert mit der Zeichengröße.
- Ein Wert > 0 bedeutet, dass genug Platz für den gesamten Text vorhanden ist.

2- Berechnung der maximalen Textbreite:

 ```java
int transWidth = (int) Math.abs((distance / turtle.textSize) - 3);
```
- Ermittelt die maximale Anzahl von Zeichen, die in den verfügbaren Platz passen, mit einem kleinen Puffer (3 Zeichen).

3- Anpassung des Textes:

 ```java
transition = ratio > 0 ? transition : transition.substring(0, transWidth).concat("...");
```

- Wenn genug Platz vorhanden ist (ratio > 0), wird der Transitionensatz unverändert gelassen.
- Andernfalls wird der Text auf die berechnete maximale Breite gekürzt und mit "..." ergänzt.


```java
\{Text.cutOut("./clerks/Graph/Graph.java", "// TransitionGraph")}
```
 """);


// TransitionGraph
Turtle turtle3 = new Turtle(1400,800);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE,GraphDesign.WITHTRANSITION, false);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
// TransitionGraph

Clerk.markdown(STR.
""" 
<span style="color: #4EAF60; font-weight: bold;">Dieses Szenario erfüllt die Erwartungen aus dem Funktionsversprechen.</span>
""");
 

Clerk.markdown(STR.
""" 
### I.4. Szenario: Farblicher Graph
In diesem Szenario wird Farbe als zusätzliches visuelles Element eingeführt. Die Knoten
werden mit einem Farbgradienten versehen, der von oben nach unten verläuft um die
visuelle Differenzierung zu verbessern.

Diese farbliche Gestaltung dient mehreren Zwecken:

1. **Visuelle Differenzierung:** Der Farbgradient hilft, Knoten auf verschiedenen Ebenen 
   des Graphen leichter zu unterscheiden.

2. **Hierarchie-Darstellung:** Die Farbabstufung verdeutlicht die hierarchische Struktur 
   des Graphen, wobei jede Ebene eine leicht andere Farbnuance erhält.

Um den Graphen farbig zu gestalten, wird der `isColored`-Parameter beim Erzeugen des Graphen-Objekts auf `true` gesetzt. Der Farbverlauf wird 
algorithmisch generiert, um eine harmonische Farbpalette über den 
gesamten Graphen hinweg zu erstellen.


```java
\{Text.cutOut("./clerks/Graph/Graph.java", "// TransitionGraphColored")}
```
 """);

 // TransitionGraphColored
Turtle turtle3 = new Turtle(1400,800);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE,GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
// TransitionGraphColored

Clerk.markdown(STR.
""" 
<span style="color: #4EAF60; font-weight: bold;">Dieses Szenario erfüllt die Erwartungen aus dem Funktionsversprechen.</span>
""");
 

Clerk.markdown(STR.
""" 
### I.5. Szenario: Zoomfunktion

Das letzte Szenario fügt eine interaktive Komponente hinzu. Es ermöglicht sowohl das Hinein- als auch das Herauszoomen im Graphen (über die JShell) und das fokussierte Zoomen in bestimmte Bereiche des Graphen. 
Dies ist besonders nützlich für große Graphen, die in ihrer Gesamtheit schwer zu überblicken sind. Durch die Zoomfunktion können spezifische Regionen des Graphen detaillierter betrachtet werden. 
Es besteht die Möglichkeit, den Graphen in mehrere Regionen aufzuteilen und in eine bestimmte Region zu zoomen.

#### Beispiel: ZoomOut
Der Zoomfaktor liegt hier bei 0.7 und wird bei jedem Aufruf von *zoomOut()* mit 0.7 multipliziert. Dies bewirkt eine Verkleinerung der Ansicht um 30% pro Zoom-Out-Aktion.
Wenn der zoomFactor bereits 0.15 oder kleiner ist, wird keine weitere Verkleinerung vorgenommen. So ähnlich verhält sich auch die zoomIn()-Funktion.
```java
\{Text.cutOut("./clerks/Graph/Graph.java", "// TransitionGraphZoomOut")}
```
 """);

// TransitionGraphZoomOut
Turtle turtle3 = new Turtle(1300,700);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE,GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.zoomOut();
// TransitionGraphZoomOut

Clerk.markdown(STR.
""" 
#### Beispiel: Graph in 3*3 Regionen aufteilen und in die erste Region zoomen.

Relevant für dieses Szenario sind die Methoden: *divideGraphIntoRegions(int n)* und *zoomToRegion(int m)*. Der Wert n bedeutet,
dass der Graph in n*n Regionen aufgeteilt wird.

#### divideGraphIntoRegions(int n):

- Berechnung der Grenzen des gesamten Graphen.
- Erstellung eines zweidimensionalen Arrays von Region-Objekten (jede Region repräsentiert einen rechteckigen Bereich des Graphen).
- Berechnung der Koordinaten für jede Region basierend auf der Gesamtgröße des Graphen und der Anzahl der gewünschten Unterteilungen.
- Hinzufügung eines Puffers um jede Region zur Sicherstellung der vollständigen Sichtbarkeit von Knoten an den Rändern.

Die Regionen werden in Spalten ausgerichtet. Liegt *n* beispeilweise bei 3 so sind die Regionen 1 bis 3 auf der gleichen Spalte, 4 bis 6
auf der zweiten Spalte und 7 bis 9 auf der Letzten. 

#### zoomToRegion(int m):

- Ermittlung der gewählten Region basierend auf der übergebenen Nummer m.
- Berechnung des erforderlichen Zoomfaktors zur Ausfüllung des gesamten Anzeigebereichs durch die ausgewählte Region.
- Anpassung des Zoomfaktors zur Vermeidung extremer Vergrößerungen.
- Berechnung der notwendigen Verschiebung zur Zentrierung der Region.
- Aufruf von drawGraph() zur Neuzeichnung des Graphen mit der neuen Zoom-Anpassung.


```java
\{Text.cutOut("./clerks/Graph/Graph.java", "// TransitionGraphDivideAndZoom1")}
```
 """);
// TransitionGraphDivideAndZoom1
Turtle turtle3 = new Turtle(1300,700);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE,GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.divideGraphIntoRegions(3).zoomToRegion(1);
// TransitionGraphDivideAndZoom1


Clerk.markdown(STR.
""" 
#### Beispiel: Graph in 3*3 Regionen aufteilen und in die vierte Region zoomen.
 """);
// TransitionGraphDivideAndZoom
Turtle turtle3 = new Turtle(1300,700);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE,GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.divideGraphIntoRegions(3).zoomToRegion(4);
// TransitionGraphDivideAndZoom

Clerk.markdown(STR.
""" 
#### Beispiel: Graph in 3*3 Regionen aufteilen und in die siebte Region zoomen.
 """);
// TransitionGraphDivideAndZoom
Turtle turtle3 = new Turtle(1300,700);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.TREE,GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.divideGraphIntoRegions(3).zoomToRegion(7);
// TransitionGraphDivideAndZoom
Clerk.markdown(STR.
""" 
<span style="color: #4EAF60; font-weight: bold;">Dieses Szenario erfüllt die Erwartungen an die Funktionalität, jedoch werden optimale Ergebnisse erzielt, 
wenn der Graph ab 3x3 Regionen unterteilt wird.</span>
""");
 


Clerk.markdown(STR.
 """ 
<h3 id="bonus">🎉🎉 I.6. Szenario: Kreis-Layout 🎉🎉</h3>

Zusätzlich zu den Baumgraphen ist es auch möglich Graphen mit einem Kreis-Layout zu erstellen. Hierfür muss beim Erstellen des Graphen-Objekts
der Parameter GraphType (GraphType.CIRCLE statt GraphType.TREE) entsprechend angepasst werden: 

```java
\{Text.cutOut("./clerks/Graph/Graph.java", "// TransitionGraphCircle")}
```

""");

// TransitionGraphCircle
Turtle turtle3 = new Turtle(1500,1000);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.CIRCLE,GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
// TransitionGraphCircle



Clerk.markdown(STR.
 """ 
In diesem Szenario greifen auch die Zoomfunktionen.

#### Beispiel: Graph in 4*4 Regionen aufteilen und in die sechszehnte Region zoomen.


```java
\{Text.cutOut("./clerks/Graph/Graph.java", "// TransitionGraphCircleZoom")}
```

 """);
// TransitionGraphCircleZoom
Turtle turtle3 = new Turtle(1500,1000);
TransitionGraph graph3 = new TransitionGraph(turtle3.width, turtle3.height, GraphType.CIRCLE,GraphDesign.WITHTRANSITION, true);
graph3.buildExampleGraph().computeGraph();

GraphVisualizer gV3 = new GraphVisualizer(turtle3, graph3).drawGraph();
gV3.divideGraphIntoRegions(4).zoomToRegion(16);
// TransitionGraphCircleZoom

Clerk.markdown(STR.
 """ 
## II. Codebeschreibung 

Die folgenden Klassen sind für die Erstellung und Visualisierung von Graphen relevant:
Klasse | Bedeutung
-------|----------
`TriFunction` | Ein funktionales Interface für Funktionen mit drei Argumenten und einem Rückgabewert
`NodeKey` | Eine Record-Klasse, die einen Knotenschlüssel mit Label (Knotenbeschriftung) und Level repräsentiert
`Transition` | Eine Record-Klasse, die einen Übergang zwischen zwei Knoten mit Text darstellt
`GraphDesign` | Ein Enum für verschiedene Graphendesigns (SIMPLE, WITHLABEL, WITHTRANSITION)
`GraphType` | Ein Enum für Graphentypen (TREE, CIRCLE)
`Node` | Repräsentiert einen Knoten im Graphen mit Koordinaten, Kindern, Eltern und Übergängen
`Region` | Definiert eine rechteckige Region im Graphen für Zoom-Funktionen
`Graph` | Abstrakte Basisklasse für alle Graphentypen mit grundlegenden Methoden zur Graphenerstellung und -berechnung
`SimpleGraph` | Konkrete Implementierung eines einfachen Graphen ohne Labels oder Übergänge
`LabeledGraph` | Implementierung eines Graphen mit beschrifteten Knoten
`TransitionGraph` | Implementierung eines Graphen mit beschrifteten Knoten und Übergängen
`GraphVisualizer` | Klasse zur Visualisierung von Graphen mit verschiedenen Zeichenmethoden und Zoom-Funktionen
`Zoomer` | Hilfsklasse für Zoom-Operationen in der Graphenvisualisierung

### II.1 Erstellen eines Graphen
 
Um einen Graphen zu erstellen, wird zunächts eine der konkreten Graphenklassen instanziiert: *SimpleGraph, LabeledGraph* oder *TransitionGraph*. 

```java
Turtle turtle1 = new Turtle(1000, 700);
LabeledGraph labeledGraph = new LabeledGraph(turtle1.width, turtle1.height, GraphType.TREE,GraphDesign.WITHLABEL, true);
```
Jede dieser Klassen akzeptiert mehrere Parameter:

1. Breite und Höhe: Abmessungen des Zeichenbereichs
2. GraphType: Baum oder Kreisstruktur (kann TREE oder CIRCLE sein)
3. GraphDesign: Bestimmt den Stil des Graphen (*SIMPLE, WITHLABEL* oder *WITHTRANSITION*)
4. isColored: Ob der Graph farbig sein soll (Boolescher Wert)

### II.1.1 Graphenstrutur

Nach der Erstellung eines Graphobjekts wird die Graphenstruktur wie folgt aufgebaut:

```java
labeledGraph.buildExampleGraph().computeGraph();
```
Während der Methode *buildExampleGraph()* dem Graphen Knoten und Kanten hinzufügt, dient die methode *computeGraph()* dazu,
Knoten-Positionen anhand von Algorithmen zu bestimmen. 
Die Methode *buildExampleGraph()* ist in der Klasse Graph als abstrakte Methode deklariert, da in jeder konkreten Graph-Klasse bestimmt wird, wie die Knoten aufgebaut sind und wie sie aussehen sollen.

<h3 id="algorithmen">II.1.2 Algorithmen</h3>

Hier kommen zwei Algorithmen zum Einsatz, welche jeweils für die Baum -und Kreistruktur verantwortlich sind.

#### <u>Algorithmus: computeTreeNodePositions</u>

**1. Überblick**

Dieser rekursive Algorithmus berechnet die Positionen von Knoten in einer Baumstruktur. Er orientiert sich an dem Reingold-Tilford Algorithm, erklärt hier: [Reingold-Tilford Algorithm](https://rachel53461.wordpress.com/tag/reingold-tilford/).

**2. Parameter**
- `Node node`: Aktuell zu positionierender Knoten
- `double x`: Aktuelle x-Position
- `double level`: Ebene des Knotens im Baum

**3. Ablauf**

y-Koordinaten-Berechnung
   - `node.setY(level * this.LEVEL_HEIGHT)`
   - Setzt Knoten vertikal in gleichen Abständen

x-Koordinaten-Berechnung
   - Für Blattknoten (ohne Kinder):
     - `node.setX(x)`
     - Rückgabe: `x + this.CHILD_SPACING`
   - Für Knoten mit Kindern:
     - Initialisiere `leftX = rightX = x`
     - Für jedes Kind:
       - `rightX = computeTreeNodePositions(child, rightX, level + 1)`
     - Setze x-Position des aktuellen Knotens:
       - `node.setX((leftX + rightX - this.CHILD_SPACING) / 2)`
     - Rückgabe (Rechteste x-Koordinate des gesamten Teilbaums): `rightX`

**4. Besonderheiten**
- Verhindert Überlappungen auf gleicher Ebene.
- Zentriert Elternknoten über ihren Kindern.

#### <u>Algorithmus: computeCircularNodePositions</u>

**1. Überblick**

Dieser Algorithmus erzeugt eine kreisförmige Anordnung der Knoten, wobei jede Ebene des Graphen auf einem größeren Radius positioniert wird.

**2. Parameter**
- `Node root`: Wurzelknoten des Graphen welcher als Startpunkt für die kreisförmige Anordnung dient.

- `double centerX`: Die x-Koordinate des Zentrums des Kreises.
- `double centerY`: Die y-Koordinate des Zentrums des Kreises.
- `double maxRadius`: Der maximale Radius des Kreises.

**3. Ablauf**

Initialisierung:
   - Bestimmung der maximalen Tiefe des Graphen.
   - Positionierung des Wurzelknotens im Zentrum.

Rekursive Positionierung:
   - Berechnung des Winkels für den aktuellen Knoten.
   - Positionierung des Knotens mittels Polarkoordinaten.

Behandlung von Kindknoten:
   - Berechnet Winkelschritte für gleichmäßige Verteilung der Knoten.
   - Erhöhung des Radius für die nächste Ebene.

Kollisionsvermeidung:
   - Berechnung des minimalen Winkelschritts zur Vermeidung von Überlappungen.
   - Anpassung des Radius, falls nötig.

Rekursiver Aufruf:
   - Positionierung jedes Kindknotens mit angepassten Parametern.
   - Schrittweise Erhöhung des Startwinkels für jeden Kindknoten.

Abbruchbedingung:
   - Beenden der Rekursion bei Erreichen eines Blattknotens.


### II.2 Visualizierung eines Graphen

Die Klasse GraphVisualizer bildet das Kernstück der Visualisierungslogik und ist dafür verantwortlich, den Graphen auf dem Bildschirm darzustellen. 
Sie verwendet das übergebene Turtle-Objekt, um die grafischen Elemente zu zeichnen. 

### II.2.1 Überblick

Zu den Hauptfunktionalitäten des GraphVisualizers gehören:

1. **Zeichnen von Knoten und Kanten:** Die Methode `drawGraph()` steuert den gesamten Zeichenprozess und ruft spezialisierte Methoden wie `drawNode()`, `drawArrow()`, und `drawLabel()` auf.

2. **Farbgebung:** Wenn aktiviert generiert die Klasse einen Farbgradienten für die Knoten.

3. **Textpositionierung:** Für beschriftete Graphen und Übergangsgraphen platziert sie Texte an den entsprechenden Stellen.

4. **Zoom-Funktionalität:** Methoden wie `zoomToRegion()`, `zoomIn()`, und `zoomOut()` ermöglichen die Navigation im Graphen.

5. **Regioneneinteilung:** Die Methode divideGraphIntoRegions() unterteilt den Graphen in kleinere Bereiche, um eine detailliertere Analyse zu ermöglichen.

Der GraphVisualizer arbeitet eng mit der Zoomer-Klasse zusammen, um Vergrößerungs- und Verkleinerungsoperationen durchzuführen. 

### II.2.1 drawGraph()-Methode

Die Methode drawGraph() ist die Hauptfunktion der GraphVisualizer-Klasse und koordiniert den gesamten Zeichenprozess des Graphen. 
Im Folgenden wird ihre Funktionsweise näher erläutert:

1. **Initialisierung:**
   - Setzt den Turtle-Zeichner (*turtle.reset()*) zurück.
   - Positioniert den Zeichner je nach Graphentyp (Baum oder Kreis). Der Root-Knoten bei den kreisförmigen Graphen wird in der Mitte des Zeichenbereichs
   positioniert und bei Baumgraphen wird der Root-Knoten im oberen Drittel des Zeichenbereichs plaziert, 
   sodass sich die Baumstruktur nach unten entfalten kann und ausreichend Platz für mehrere Hierarchieebenen zur Verfügung steht. 

2. **Zoom-Anwendung:**
   - Prüft, ob Zoom-Einstellungen vorhanden sind.
   - Wendet gegebenenfalls Zoom und Pan(Translation) über die Zoomer-Klasse an.

3. **Zeichenprozess:**
   - Wählt basierend auf dem GraphDesign (SIMPLE, WITHLABEL, WITHTRANSITION) die entsprechenden Zeichenmethoden aus:
     - `drawNode()`: Zeichnet die Knoten des Graphen.
     - `drawLabel()`: Fügt Beschriftungen zu den Knoten hinzu (bei WITHLABEL und WITHTRANSITION).
     - `drawArrow()`: Zeichnet die Verbindungen zwischen den Knoten.
     - `drawTransition()`: Fügt Übergangstexte zu den Kanten hinzu (nur bei WITHTRANSITION).

Die `drawGraph()`-Methode stellt sicher, dass alle Aspekte des Graphen von der grundlegenden Struktur bis hin zu detaillierten Beschriftungen und Farbgebungen korrekt visualisiert werden.

```java
Turtle turtle = new Turtle(700, 700);
GraphVisualizer gV = new GraphVisualizer(turtle, labeledGraph).drawGraph();
```

Die Klasse Zoomer bietet Methoden zum Ein- und Auszoomen im Graphen. Um bestimmte Bereiche des Graphen genauer zu betrachten, 
kann der Graph in Regionen unterteilt und auf spezifische Bereiche fokussiert gezoomt werden.

 """);
