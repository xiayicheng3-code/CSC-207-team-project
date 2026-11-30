package view;

import interface_adapter.visualize_genes.GeneGraphViewModel.Edge;
import interface_adapter.visualize_genes.GeneGraphViewModel.Node;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Bounded spring simulation for display positions; graph records are never changed. */
final class ForceDirectedLayout {
    private final Map<String, Body> bodies = new LinkedHashMap<>();
    private final List<Body[]> springs = new ArrayList<>();
    private String pinnedId;
    private double heat = 1;
    private int remaining = 600;
    private int quietFrames;

    ForceDirectedLayout(List<Node> nodes, List<Edge> edges) {
        for (int index = 0; index < nodes.size(); index++) {
            Node node = nodes.get(index);
            double angle = index * 2.3999632297 + .38;
            double radius = nodes.size() == 1 ? 0 : Math.sqrt(index + .5) * 31;
            bodies.put(node.getId(), new Body(node.getId(), radius * Math.cos(angle), radius * Math.sin(angle)));
        }
        Set<String> linkedPairs = new HashSet<>();
        for (Edge edge : edges) {
            if (edge.getSourceId().equals(edge.getTargetId())) { continue; }
            String first = edge.getSourceId().compareTo(edge.getTargetId()) < 0
                    ? edge.getSourceId() : edge.getTargetId();
            String second = first.equals(edge.getSourceId()) ? edge.getTargetId() : edge.getSourceId();
            if (linkedPairs.add(first.length() + ":" + first + second)) {
                springs.add(new Body[] {bodies.get(first), bodies.get(second)});
            }
        }
        if (nodes.size() < 2) { remaining = 0; }
    }

    Point2D.Double position(String id) { return bodies.get(id).point; }
    boolean contains(String id) { return bodies.containsKey(id); }
    boolean isMoving() { return remaining > 0; }
    void pin(String id) { pinnedId = id; }
    void move(String id, Point2D.Double point) {
        Body body = bodies.get(id);
        body.point.setLocation(point);
        body.vx = 0;
        body.vy = 0;
    }
    void reheat() {
        if (bodies.size() < 2) { return; }
        heat = .65;
        remaining = 360;
        quietFrames = 0;
    }

    boolean step() {
        if (!isMoving()) { return false; }
        List<Body> ordered = new ArrayList<>(bodies.values());
        for (Body body : ordered) {
            body.fx = -body.point.x * .0018;
            body.fy = -body.point.y * .0018;
        }
        for (int first = 0; first < ordered.size(); first++) {
            for (int second = first + 1; second < ordered.size(); second++) {
                Body a = ordered.get(first);
                Body b = ordered.get(second);
                double dx = a.point.x - b.point.x;
                double dy = a.point.y - b.point.y;
                if (Math.abs(dx) + Math.abs(dy) < .01) { dx = .1; dy = .1; }
                double length = Math.hypot(dx, dy);
                double force = Math.min(5, 2600 / Math.max(625, length * length));
                double fx = force * dx / length;
                double fy = force * dy / length;
                a.fx += fx; a.fy += fy;
                b.fx -= fx; b.fy -= fy;
            }
        }
        for (Body[] spring : springs) {
            Body a = spring[0];
            Body b = spring[1];
            double dx = b.point.x - a.point.x;
            double dy = b.point.y - a.point.y;
            double distance = Math.max(.1, Math.hypot(dx, dy));
            double force = (distance - 98) * .018;
            double fx = force * dx / distance;
            double fy = force * dy / distance;
            a.fx += fx; a.fy += fy;
            b.fx -= fx; b.fy -= fy;
        }
        double fastest = 0;
        for (Body body : ordered) {
            if (body.id.equals(pinnedId)) { body.vx = 0; body.vy = 0; continue; }
            body.vx = (body.vx + body.fx * heat) * .82;
            body.vy = (body.vy + body.fy * heat) * .82;
            double speed = Math.hypot(body.vx, body.vy);
            if (speed > 9) { body.vx *= 9 / speed; body.vy *= 9 / speed; }
            body.point.x = Math.max(-4000, Math.min(4000, body.point.x + body.vx));
            body.point.y = Math.max(-4000, Math.min(4000, body.point.y + body.vy));
            fastest = Math.max(fastest, Math.hypot(body.vx, body.vy));
        }
        heat *= .994;
        quietFrames = fastest < .025 ? quietFrames + 1 : 0;
        remaining--;
        if (quietFrames >= 22) { remaining = 0; }
        return isMoving();
    }

    private static final class Body {
        private final String id;
        private final Point2D.Double point;
        private double vx;
        private double vy;
        private double fx;
        private double fy;
        private Body(String id, double x, double y) {
            this.id = id;
            point = new Point2D.Double(x, y);
        }
    }
}
