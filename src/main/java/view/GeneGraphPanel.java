package view;

import interface_adapter.visualize_genes.GeneGraphViewModel.Edge;
import interface_adapter.visualize_genes.GeneGraphViewModel.Node;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.ToolTipManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Read-only network canvas with a bounded spring layout and an independent camera. */
public final class GeneGraphPanel extends JPanel {
    private static final Color ACCENT = new Color(179, 161, 237);
    private static final Color INK = new Color(193, 193, 202);
    private static final Color MUTED = new Color(123, 123, 134);
    private final Consumer<String> onSelect;
    private final Timer animation;
    private List<Node> nodes = List.of();
    private List<Edge> edges = List.of();
    private ForceDirectedLayout layout = new ForceDirectedLayout(nodes, edges);
    private String selectedId;
    private String draggingId;
    private String hoveredId;
    private String hoveredEdgeId;
    private Point2D.Double dragOffset;
    private Point pressPoint;
    private Point lastPanPoint;
    private boolean movedDuringPress;
    private boolean motionEnabled = true;
    private boolean cameraInitialized;
    private int lastWidth;
    private int lastHeight;
    private double scale = 1;
    private double targetScale = 1;
    private double offsetX;
    private double offsetY;
    private Point zoomScreenAnchor;
    private Point2D.Double zoomWorldAnchor;

    public GeneGraphPanel(Consumer<String> onSelect) {
        this.onSelect = onSelect;
        setName("graph.canvas");
        setBackground(new Color(30, 30, 30));
        setPreferredSize(new Dimension(620, 480));
        setMinimumSize(new Dimension(240, 220));
        getAccessibleContext().setAccessibleName("Gene relationship graph");
        getAccessibleContext().setAccessibleDescription(
                "Select a gene in the nearby selector to read its relationships. Drag a node to arrange it, "
                        + "drag empty space to pan, or use the mouse wheel to zoom.");
        ToolTipManager.sharedInstance().registerComponent(this);
        animation = new Timer(16, event -> animateFrame());
        animation.setCoalesce(true);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent event) {
                if (event.getButton() != MouseEvent.BUTTON1) { return; }
                finishZoom();
                pressPoint = event.getPoint();
                movedDuringPress = false;
                draggingId = nodeAt(event.getPoint());
                if (draggingId != null) {
                    setSelectedNode(draggingId);
                    onSelect.accept(draggingId);
                    Point2D.Double pointer = toWorld(event.getPoint());
                    Point2D.Double position = layout.position(draggingId);
                    dragOffset = new Point2D.Double(pointer.x - position.x, pointer.y - position.y);
                    layout.pin(draggingId);
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
                else { lastPanPoint = event.getPoint(); }
            }
            @Override public void mouseDragged(MouseEvent event) {
                if (pressPoint == null) { return; }
                if (pressPoint.distance(event.getPoint()) > 3) { movedDuringPress = true; }
                if (draggingId != null) {
                    Point2D.Double pointer = toWorld(event.getPoint());
                    layout.move(draggingId, new Point2D.Double(pointer.x - dragOffset.x, pointer.y - dragOffset.y));
                    if (motionEnabled) { layout.reheat(); updateAnimation(); }
                }
                else if (lastPanPoint != null) {
                    offsetX += event.getX() - lastPanPoint.x;
                    offsetY += event.getY() - lastPanPoint.y;
                    lastPanPoint = event.getPoint();
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                }
                repaint();
            }
            @Override public void mouseReleased(MouseEvent event) {
                if (pressPoint == null) { return; }
                if (draggingId == null && !movedDuringPress) { clearSelection(); }
                if (draggingId != null && movedDuringPress && motionEnabled) { layout.reheat(); }
                draggingId = null;
                layout.pin(null);
                lastPanPoint = null;
                pressPoint = null;
                updateHover(event.getPoint());
                updateAnimation();
            }
            @Override public void mouseMoved(MouseEvent event) { updateHover(event.getPoint()); }
            @Override public void mouseExited(MouseEvent event) {
                hoveredId = null;
                hoveredEdgeId = null;
                repaint();
            }
            @Override public void mouseWheelMoved(MouseWheelEvent event) {
                zoomAt(Math.pow(1.11, -event.getPreciseWheelRotation()), event.getPoint());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) {
                if (!cameraInitialized) { fitToView(); }
                else {
                    finishZoom();
                    offsetX += (getWidth() - lastWidth) / 2.0;
                    offsetY += (getHeight() - lastHeight) / 2.0;
                    lastWidth = getWidth();
                    lastHeight = getHeight();
                    repaint();
                }
            }
        });
        addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) { updateAnimation(); }
        });
    }

    public void setGraph(List<Node> nodes, List<Edge> edges) {
        animation.stop();
        this.nodes = List.copyOf(nodes);
        this.edges = List.copyOf(edges);
        selectedId = null;
        draggingId = null;
        hoveredId = null;
        hoveredEdgeId = null;
        pressPoint = null;
        lastPanPoint = null;
        resetLayout();
    }

    public void setSelectedNode(String id) {
        selectedId = layout.contains(id) ? id : null;
        repaint();
    }

    public void clearSelection() {
        setSelectedNode(null);
        onSelect.accept(null);
    }

    public void setMotionEnabled(boolean enabled) {
        motionEnabled = enabled;
        if (enabled) { layout.reheat(); }
        updateAnimation();
    }

    public boolean isMotionEnabled() { return motionEnabled; }

    public void resetLayout() {
        layout = new ForceDirectedLayout(nodes, edges);
        // Warm-up gives headless previews the same useful initial layout as the desktop.
        for (int iteration = 0; iteration < 180 && layout.isMoving(); iteration++) { layout.step(); }
        fitToView();
        updateAnimation();
        repaint();
    }

    public void fitToView() {
        if (getWidth() <= 0 || getHeight() <= 0) { cameraInitialized = false; return; }
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (Node node : nodes) {
            Point2D.Double point = layout.position(node.getId());
            minX = Math.min(minX, point.x);
            maxX = Math.max(maxX, point.x);
            minY = Math.min(minY, point.y);
            maxY = Math.max(maxY, point.y);
        }
        for (Edge edge : edges) {
            if (edge.getSourceId().equals(edge.getTargetId())) {
                minY = Math.min(minY, layout.position(edge.getSourceId()).y - 58);
            }
        }
        if (nodes.isEmpty()) { minX = -80; maxX = 80; minY = -80; maxY = 80; }
        scale = Math.max(.08, Math.min(2.0, Math.min(Math.max(1, getWidth() - 160) / Math.max(160, maxX - minX),
                Math.max(1, getHeight() - 130) / Math.max(160, maxY - minY))));
        targetScale = scale;
        zoomScreenAnchor = null;
        zoomWorldAnchor = null;
        offsetX = getWidth() / 2.0 - (minX + maxX) * scale / 2;
        offsetY = getHeight() / 2.0 - (minY + maxY) * scale / 2;
        lastWidth = getWidth();
        lastHeight = getHeight();
        cameraInitialized = true;
        repaint();
    }

    public void zoom(double factor) { zoomAt(factor, new Point(getWidth() / 2, getHeight() / 2)); }

    private void zoomAt(double factor, Point center) {
        if (!Double.isFinite(factor) || factor <= 0 || nodes.isEmpty()) { return; }
        zoomWorldAnchor = toWorld(center);
        zoomScreenAnchor = center;
        targetScale = Math.max(.08, Math.min(5.0, targetScale * factor));
        if (!canAnimate()) { finishZoom(); }
        updateAnimation();
        repaint();
    }

    private void applyZoom(double next) {
        scale = next;
        if (zoomScreenAnchor != null) {
            offsetX = zoomScreenAnchor.x - zoomWorldAnchor.x * scale;
            offsetY = zoomScreenAnchor.y - zoomWorldAnchor.y * scale;
        }
    }

    private void finishZoom() {
        applyZoom(targetScale);
        zoomScreenAnchor = null;
        zoomWorldAnchor = null;
    }
    private boolean canAnimate() { return !GraphicsEnvironment.isHeadless() && isShowing(); }
    private void updateAnimation() {
        boolean active = motionEnabled && layout.isMoving() || Math.abs(targetScale - scale) > .0005;
        if (canAnimate() && active) { animation.start(); }
        else { animation.stop(); }
    }
    private void animateFrame() {
        if (!canAnimate()) { animation.stop(); return; }
        if (motionEnabled && layout.isMoving()) { layout.step(); }
        double difference = targetScale - scale;
        if (Math.abs(difference) > .0005) { applyZoom(scale + difference * .24); }
        else if (zoomScreenAnchor != null) { finishZoom(); }
        repaint();
        updateAnimation();
    }

    @Override public void addNotify() {
        super.addNotify();
        if (!cameraInitialized) { fitToView(); }
        updateAnimation();
    }
    @Override public void removeNotify() {
        animation.stop();
        super.removeNotify();
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D painter = (Graphics2D) graphics.create();
        painter.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        painter.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (nodes.isEmpty()) {
            painter.setColor(MUTED);
            painter.setFont(getFont().deriveFont(Font.PLAIN, 14f));
            String text = "No genes to display";
            painter.drawString(text, Math.max(12, (getWidth() - painter.getFontMetrics().stringWidth(text)) / 2),
                    Math.max(28, getHeight() / 2));
        }
        else {
            for (Edge edge : edges) { drawEdge(painter, edge); }
            for (Node node : nodes) { drawNode(painter, node); }
            if (hoveredEdgeId != null) {
                edges.stream().filter(edge -> edge.getId().equals(hoveredEdgeId)).findFirst()
                        .ifPresent(edge -> drawEdgeLabel(painter, edge));
            }
        }
        painter.dispose();
    }

    private void drawNode(Graphics2D painter, Node node) {
        Point2D.Double point = toScreen(layout.position(node.getId()));
        boolean selected = node.getId().equals(selectedId);
        boolean hovered = node.getId().equals(hoveredId);
        boolean neighbor = selectedId != null && edges.stream()
                .anyMatch(edge -> edge.touches(selectedId) && edge.touches(node.getId()));
        double radius = selected ? 8.5 : hovered ? 7 : nodeRadius();
        if (selected || hovered) {
            painter.setColor(new Color(179, 161, 237, selected ? 28 : 14));
            painter.fill(new Ellipse2D.Double(point.x - radius - 6, point.y - radius - 6,
                    (radius + 6) * 2, (radius + 6) * 2));
        }
        painter.setColor(selected || hovered ? ACCENT : neighbor ? new Color(151, 142, 180)
                : selectedId == null ? new Color(151, 151, 162) : new Color(76, 76, 85));
        painter.fill(new Ellipse2D.Double(point.x - radius, point.y - radius, radius * 2, radius * 2));
        painter.setFont(getFont().deriveFont(selected ? Font.BOLD : Font.PLAIN, selected ? 12f : 11f));
        FontMetrics metrics = painter.getFontMetrics();
        String label = shorten(node.getLabel(), metrics, selected ? 180 : 134);
        painter.setColor(selected ? new Color(224, 218, 244) : hovered || neighbor ? INK
                : selectedId == null ? MUTED : new Color(91, 91, 99));
        painter.drawString(label, (float) (point.x - metrics.stringWidth(label) / 2.0),
                (float) (point.y + radius + metrics.getAscent() + 6));
    }

    private void drawEdge(Graphics2D painter, Edge edge) {
        boolean active = selectedId != null && edge.touches(selectedId);
        boolean hovered = edge.getId().equals(hoveredEdgeId);
        painter.setColor(hovered ? ACCENT : active ? new Color(107, 96, 139)
                : selectedId == null ? new Color(65, 65, 72) : new Color(46, 46, 51));
        painter.setStroke(new BasicStroke(hovered ? 1.5f : active ? 1.25f : .85f));
        EdgeGeometry curve = geometry(edge);
        painter.draw(curve.shape);
        if (edge.isDirected()) {
            double angle = Math.atan2(curve.end.y - curve.tangent.y, curve.end.x - curve.tangent.x);
            Path2D arrow = new Path2D.Double();
            arrow.moveTo(curve.end.x, curve.end.y);
            arrow.lineTo(curve.end.x - 6 * Math.cos(angle - .45), curve.end.y - 6 * Math.sin(angle - .45));
            arrow.lineTo(curve.end.x - 6 * Math.cos(angle + .45), curve.end.y - 6 * Math.sin(angle + .45));
            arrow.closePath();
            painter.fill(arrow);
        }
    }

    private void drawEdgeLabel(Graphics2D painter, Edge edge) {
        EdgeGeometry curve = geometry(edge);
        painter.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        FontMetrics metrics = painter.getFontMetrics();
        String text = shorten(edge.getLabel(), metrics, 230);
        int width = metrics.stringWidth(text);
        painter.setColor(new Color(44, 42, 49));
        painter.fill(new RoundRectangle2D.Double(curve.label.x - width / 2.0 - 7,
                curve.label.y - metrics.getAscent() - 4, width + 14, metrics.getHeight() + 8, 7, 7));
        painter.setColor(new Color(214, 204, 238));
        painter.drawString(text, (float) (curve.label.x - width / 2.0), (float) curve.label.y);
    }

    /** Parallel edges share a canonical normal, including reversed directed edges. */
    private EdgeGeometry geometry(Edge edge) {
        Point2D.Double source = toScreen(layout.position(edge.getSourceId()));
        Point2D.Double target = toScreen(layout.position(edge.getTargetId()));
        List<Edge> siblings = edges.stream().filter(other -> samePair(edge, other)).collect(Collectors.toList());
        int index = siblings.indexOf(edge);
        double radius = nodeRadius() + 2;
        if (edge.getSourceId().equals(edge.getTargetId())) {
            double height = (38 + index * 21) * Math.sqrt(scale);
            Point2D.Double start = new Point2D.Double(source.x - radius * .7, source.y - radius * .7);
            Point2D.Double end = new Point2D.Double(source.x + radius * .7, source.y - radius * .7);
            Point2D.Double control1 = new Point2D.Double(source.x - height, source.y - height);
            Point2D.Double control2 = new Point2D.Double(source.x + height, source.y - height);
            return new EdgeGeometry(new CubicCurve2D.Double(start.x, start.y, control1.x, control1.y,
                    control2.x, control2.y, end.x, end.y), end, control2,
                    new Point2D.Double(source.x, source.y - height * .76));
        }
        double dx = target.x - source.x;
        double dy = target.y - source.y;
        double length = Math.max(1, Math.hypot(dx, dy));
        double direction = edge.getSourceId().compareTo(edge.getTargetId()) < 0 ? 1 : -1;
        double bend = (index - (siblings.size() - 1) / 2.0) * 38 * Math.sqrt(scale) * direction;
        Point2D.Double control = new Point2D.Double((source.x + target.x) / 2 - dy / length * bend,
                (source.y + target.y) / 2 + dx / length * bend);
        Point2D.Double start = boundary(source, control, radius);
        Point2D.Double end = boundary(target, control, radius);
        Point2D.Double label = new Point2D.Double((start.x + 2 * control.x + end.x) / 4,
                (start.y + 2 * control.y + end.y) / 4 - 5);
        return new EdgeGeometry(new QuadCurve2D.Double(start.x, start.y, control.x, control.y, end.x, end.y),
                end, control, label);
    }

    private static boolean samePair(Edge first, Edge second) {
        return first.getSourceId().equals(second.getSourceId()) && first.getTargetId().equals(second.getTargetId())
                || first.getSourceId().equals(second.getTargetId()) && first.getTargetId().equals(second.getSourceId());
    }
    private static Point2D.Double boundary(Point2D.Double center, Point2D.Double toward, double radius) {
        double dx = toward.x - center.x;
        double dy = toward.y - center.y;
        double length = Math.max(.1, Math.hypot(dx, dy));
        return new Point2D.Double(center.x + dx / length * radius, center.y + dy / length * radius);
    }
    private double nodeRadius() { return Math.max(4.5, Math.min(6.8, 5.4 * Math.sqrt(scale))); }
    private String nodeAt(Point point) {
        for (int index = nodes.size() - 1; index >= 0; index--) {
            Node node = nodes.get(index);
            if (toScreen(layout.position(node.getId())).distance(point) <= Math.max(10, nodeRadius() + 3)) {
                return node.getId();
            }
        }
        return null;
    }
    private String edgeAt(Point point) {
        for (Edge edge : edges) {
            if (new BasicStroke(8).createStrokedShape(geometry(edge).shape).contains(point)) { return edge.getId(); }
        }
        return null;
    }
    private Point2D.Double toWorld(Point point) {
        return new Point2D.Double((point.x - offsetX) / scale, (point.y - offsetY) / scale);
    }
    private Point2D.Double toScreen(Point2D.Double point) {
        return new Point2D.Double(point.x * scale + offsetX, point.y * scale + offsetY);
    }
    private void updateHover(Point point) {
        hoveredId = nodeAt(point);
        hoveredEdgeId = hoveredId == null ? edgeAt(point) : null;
        setCursor(Cursor.getPredefinedCursor(hoveredId == null ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
        repaint();
    }
    @Override public String getToolTipText(MouseEvent event) {
        String id = nodeAt(event.getPoint());
        if (id != null) {
            Node node = nodes.stream().filter(value -> value.getId().equals(id)).findFirst().orElseThrow();
            return plainTooltip(node.getLabel() + " (" + node.getId() + ") — " + node.getDescription());
        }
        String edgeId = edgeAt(event.getPoint());
        if (edgeId != null) {
            Edge edge = edges.stream().filter(value -> value.getId().equals(edgeId)).findFirst().orElseThrow();
            return plainTooltip(edge.getLabel() + " — " + edge.getSourceId()
                    + (edge.isDirected() ? " → " : " — ") + edge.getTargetId());
        }
        return null;
    }
    private static String plainTooltip(String text) { return " " + text; }
    private static String shorten(String text, FontMetrics metrics, int maxWidth) {
        if (metrics.stringWidth(text) <= maxWidth) { return text; }
        int end = text.length();
        while (end > 0 && metrics.stringWidth(text.substring(0, end) + "…") > maxWidth) { end--; }
        return text.substring(0, end) + "…";
    }

    private static final class EdgeGeometry {
        private final Shape shape;
        private final Point2D.Double end;
        private final Point2D.Double tangent;
        private final Point2D.Double label;
        private EdgeGeometry(Shape shape, Point2D.Double end, Point2D.Double tangent, Point2D.Double label) {
            this.shape = shape;
            this.end = end;
            this.tangent = tangent;
            this.label = label;
        }
    }
}
