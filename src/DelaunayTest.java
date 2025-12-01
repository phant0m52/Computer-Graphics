import org.junit.jupiter.api.*;
import java.util.*;

public class DelaunayTest {

    private List<Point2> pts;

    @BeforeEach
    void setup() {
        pts = new ArrayList<>();
    }

    // --------------------------------------------
    // 1. МЕНЬШЕ ТРЁХ ТОЧЕК
    // --------------------------------------------
    @Test
    void testLessThanThreePoints() {
        pts.add(new Point2(10, 10));
        pts.add(new Point2(20, 20));

        List<Triangle> tris = Delaunay.simpleDelaunay(pts);

        Assertions.assertTrue(tris.isEmpty(),
                "При < 3 точках триангуляции быть не должно");
    }

    // --------------------------------------------
    // 2. ВСЕ ТОЧКИ НА ОДНОЙ ПРЯМОЙ
    // --------------------------------------------
    @Test
    void testCollinearPoints() {
        pts.add(new Point2(0, 0));
        pts.add(new Point2(50, 50));
        pts.add(new Point2(100, 100));
        pts.add(new Point2(150, 150));

        List<Triangle> tris = Delaunay.simpleDelaunay(pts);

        Assertions.assertTrue(tris.isEmpty(),
                "Коллинеарные точки не должны давать треугольников");
    }

    // --------------------------------------------
    // 3. ДУБЛИКАТЫ ТОЧЕК
    // --------------------------------------------
    @Test
    void testDuplicatePoints() {
        pts.add(new Point2(10, 10));
        pts.add(new Point2(10, 10)); // дубликат
        pts.add(new Point2(100, 10));
        pts.add(new Point2(50, 80));

        List<Triangle> tris = Delaunay.simpleDelaunay(pts);

        Assertions.assertFalse(tris.isEmpty(),
                "Дубликаты не должны ломать триангуляцию");
    }

    // --------------------------------------------
    // 4. ВЫПУКЛЫЙ МНОГОУГОЛЬНИК
    // --------------------------------------------
    @Test
    void testConvexPolygon() {
        pts.add(new Point2(0, 0));
        pts.add(new Point2(100, 0));
        pts.add(new Point2(150, 80));
        pts.add(new Point2(80, 150));
        pts.add(new Point2(0, 100));

        List<Triangle> tris = Delaunay.simpleDelaunay(pts);

        Assertions.assertTrue(tris.size() >= 3,
                "Для выпуклого набора точек должны быть треугольники");
    }

    // --------------------------------------------
    // 5. ВОГНУТАЯ ФИГУРА
    // --------------------------------------------
    @Test
    void testConcaveShape() {
        pts.add(new Point2(0, 0));
        pts.add(new Point2(100, 0));
        pts.add(new Point2(100, 100));
        pts.add(new Point2(50, 50));   // вогнутая точка
        pts.add(new Point2(0, 100));

        List<Triangle> tris = Delaunay.simpleDelaunay(pts);

        Assertions.assertTrue(tris.size() >= 3,
                "Вогнутая фигура должна корректно триангулироваться");
    }

    // --------------------------------------------
    // 6. МНОГО ТОЧЕК ОЧЕНЬ БЛИЗКО
    // --------------------------------------------
    @Test
    void testNearPoints() {
        pts.add(new Point2(100.0001, 100.0001));
        pts.add(new Point2(100.0002, 100.0001));
        pts.add(new Point2(100.0001, 100.0002));
        pts.add(new Point2(100.0002, 100.0002));

        List<Triangle> tris = Delaunay.simpleDelaunay(pts);

        Assertions.assertFalse(tris.isEmpty(),
                "Точки, расположенные очень близко, должны работать без NaN");
    }

    // --------------------------------------------
    // 7. ГИПЕРБОЛЬШИЕ КООРДИНАТЫ (СТРЕСС-ТЕСТ)
    // --------------------------------------------
    @Test
    void testLargeCoordinates() {
        pts.add(new Point2(1e6, 1e6));
        pts.add(new Point2(2e6, 1e6));
        pts.add(new Point2(1e6, 2e6));
        pts.add(new Point2(2e6, 2e6));
        pts.add(new Point2(1.5e6, 1.5e6));

        List<Triangle> tris = Delaunay.simpleDelaunay(pts);

        Assertions.assertFalse(tris.isEmpty(),
                "Большие координаты не должны ломать алгоритм");
    }

    // --------------------------------------------
    // 8. СЛУЧАЙНЫЕ ТОЧКИ – ПРОВЕРКА СТАБИЛЬНОСТИ
    // --------------------------------------------
    @Test
    void testRandomPoints() {
        Random rnd = new Random(0xBEEF);

        for (int i = 0; i < 100; i++) {
            pts.add(new Point2(rnd.nextDouble()*1000, rnd.nextDouble()*1000));
        }

        List<Triangle> tris = Delaunay.simpleDelaunay(pts);

        Assertions.assertTrue(tris.size() >= 50,
                "Случайный набор должен давать множество треугольников");
    }
}
