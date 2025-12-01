import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;


public class TriangulationSwingApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Triangulation Ч простой пример");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);

            TriangulationPanel panel = new TriangulationPanel();
            frame.add(panel, BorderLayout.CENTER);

            JPanel controls = new JPanel();
            JButton triBtn = new JButton("Triangulate");
            JButton clearBtn = new JButton("Clear");
            controls.add(triBtn);
            controls.add(clearBtn);

            triBtn.addActionListener(e -> {
                panel.triangulate();
            });
            clearBtn.addActionListener(e -> panel.clear());

            frame.add(controls, BorderLayout.SOUTH);
            frame.setVisible(true);
        });
    }
}

class TriangulationPanel extends JPanel {
    java.util.List<Point2> points = new ArrayList<>();
    java.util.List<Triangle> triangles = new ArrayList<>();

    TriangulationPanel() {
        setBackground(Color.WHITE);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    points.add(new Point2(e.getX(), e.getY()));
                    triangles.clear();
                    repaint();
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    if (!points.isEmpty()) {
                        points.remove(points.size() - 1);
                        triangles.clear();
                        repaint();
                    }
                }
            }
        });
    }

    void clear() {
        points.clear();
        triangles.clear();
        repaint();
    }

    void triangulate() {
        triangles = Delaunay.simpleDelaunay(points);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setStroke(new BasicStroke(1f));
        for (Triangle t : triangles) {
            int[] xs = {(int) t.a.x, (int) t.b.x, (int) t.c.x};
            int[] ys = {(int) t.a.y, (int) t.b.y, (int) t.c.y};
            g2.setColor(new Color(200, 230, 255, 180));
            g2.fillPolygon(xs, ys, 3);
            g2.setColor(Color.BLUE);
            g2.drawPolygon(xs, ys, 3);
        }


        g2.setColor(Color.RED);
        for (Point2 p : points) {
            g2.fillOval((int) p.x - 3, (int) p.y - 3, 6, 6);
        }

        g2.dispose();
    }
}


class Point2 {
    double x, y;

    Point2(double x, double y) { this.x = x; this.y = y; }
}

class Edge {
    Point2 p1, p2;
    Edge(Point2 a, Point2 b) { p1 = a; p2 = b; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Edge)) return false;
        Edge e = (Edge) o;
        return (e.p1 == p1 && e.p2 == p2) || (e.p1 == p2 && e.p2 == p1);
    }

    @Override
    public int hashCode() {
        int h1 = System.identityHashCode(p1);
        int h2 = System.identityHashCode(p2);
        return h1 ^ h2;
    }
}

class Triangle {
    Point2 a, b, c;
    Circle circum;

    Triangle(Point2 a, Point2 b, Point2 c) {
        this.a = a; this.b = b; this.c = c;
        circum = circumcircle(a, b, c);
    }

    static Circle circumcircle(Point2 p1, Point2 p2, Point2 p3) {
        double A = p2.x - p1.x;
        double B = p2.y - p1.y;
        double C = p3.x - p1.x;
        double D = p3.y - p1.y;
        double E = A*(p1.x + p2.x) + B*(p1.y + p2.y);
        double F = C*(p1.x + p3.x) + D*(p1.y + p3.y);
        double G = 2*(A*(p3.y - p2.y) - B*(p3.x - p2.x));

        if (Math.abs(G) < 1e-12) {
            double minx = Math.min(p1.x, Math.min(p2.x, p3.x));
            double miny = Math.min(p1.y, Math.min(p2.y, p3.y));
            return new Circle(new Point2(minx, miny), 1e6);
        }

        double cx = (D*E - B*F) / G;
        double cy = (A*F - C*E) / G;
        Point2 center = new Point2(cx, cy);
        double r = Math.hypot(center.x - p1.x, center.y - p1.y);
        return new Circle(center, r);
    }

    boolean containsInCircumcircle(Point2 p) {
        double dist = Math.hypot(p.x - circum.center.x, p.y - circum.center.y);
        return dist <= circum.r + 1e-9;
    }
}

class Circle {
    Point2 center; double r;
    Circle(Point2 c, double r) { center = c; this.r = r; }
}


class Delaunay {
    static java.util.List<Triangle> simpleDelaunay(java.util.List<Point2> points) {
        java.util.List<Triangle> triangles = new ArrayList<>();
        if (points.size() < 3) return triangles;

        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (Point2 p : points) {
            if (p.x < minX) minX = p.x;
            if (p.y < minY) minY = p.y;
            if (p.x > maxX) maxX = p.x;
            if (p.y > maxY) maxY = p.y;
        }
        double dx = maxX - minX;
        double dy = maxY - minY;
        double deltaMax = Math.max(dx, dy) * 10;
        Point2 p1 = new Point2(minX - deltaMax, minY - deltaMax);
        Point2 p2 = new Point2(minX + dx/2, maxY + deltaMax);
        Point2 p3 = new Point2(maxX + deltaMax, minY - deltaMax);

        triangles.add(new Triangle(p1, p2, p3));

        for (Point2 point : points) {
            java.util.List<Triangle> bad = new ArrayList<>();
            for (Triangle t : triangles) {
                if (t.containsInCircumcircle(point)) bad.add(t);
            }

            java.util.List<Edge> polygon = new ArrayList<>();
            for (Triangle bt : bad) {
                Edge e1 = new Edge(bt.a, bt.b);
                Edge e2 = new Edge(bt.b, bt.c);
                Edge e3 = new Edge(bt.c, bt.a);
                addEdgeIfUnique(polygon, e1);
                addEdgeIfUnique(polygon, e2);
                addEdgeIfUnique(polygon, e3);
            }

            triangles.removeAll(bad);

            for (Edge e : polygon) {
                triangles.add(new Triangle(e.p1, e.p2, point));
            }
        }

        java.util.List<Triangle> result = new ArrayList<>();
        for (Triangle t : triangles) {
            if (usesVertex(t, p1) || usesVertex(t, p2) || usesVertex(t, p3)) continue;
            result.add(t);
        }
        return result;
    }

    private static boolean usesVertex(Triangle t, Point2 p) {
        return t.a == p || t.b == p || t.c == p;
    }

    private static void addEdgeIfUnique(java.util.List<Edge> edges, Edge e) {
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge ex = it.next();
            if (ex.equals(e)) {
                it.remove();
                return;
            }
        }
        edges.add(e);
    }
}
