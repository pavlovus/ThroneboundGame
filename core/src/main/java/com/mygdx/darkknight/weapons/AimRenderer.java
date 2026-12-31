package com.mygdx.darkknight.weapons;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;
import com.mygdx.darkknight.GameMap;
import com.mygdx.darkknight.enemies.Enemy;

import java.util.List;

/**
 * Малює на підлозі, куди дістане удар. Траєкторії рахуються тими самими кроками й тими самими
 * прямокутниками, що й справжні снаряди, тож лінія закінчується там, де снаряд і справді зникне.
 */
public class AimRenderer {
    private static final Color IDLE = new Color(0.93f, 0.9f, 0.78f, 1f);
    private static final Color ON_TARGET = new Color(1f, 0.42f, 0.2f, 1f);
    private static final float FILL_ALPHA = 0.2f;
    private static final float EDGE_ALPHA = 0.6f;
    private static final float EDGE_WIDTH = 1.4f;

    private final ShapeRenderer shapes;
    private final GameMap map;
    private final List<Enemy> enemies;
    private final Rectangle probe = new Rectangle();
    private boolean hitsEnemy;

    public AimRenderer(ShapeRenderer shapes, GameMap map, List<Enemy> enemies) {
        this.shapes = shapes;
        this.map = map;
        this.enemies = enemies;
    }

    /** Відстань, яку снаряд пролетить до стіни або до кінця свого життя. */
    public float trace(float x, float y, float angle, float width, float height, float speed, float maxDistance) {
        float step = speed / 60f;
        float dx = MathUtils.cosDeg(angle) * step;
        float dy = MathUtils.sinDeg(angle) * step;
        float distance = 0;
        hitsEnemy = false;
        probe.set(x - width / 2f, y - height / 2f, width, height);
        while (distance + step <= maxDistance) {
            probe.x += dx;
            probe.y += dy;
            if (map.isCellBlocked(probe) || !map.contains(probe)) break;
            distance += step;
            if (!hitsEnemy) hitsEnemy = overlapsEnemy(probe);
        }
        return distance;
    }

    /** Смуга польоту снаряда; burst > 0 - наприкінці ще й вибух такого діаметра. */
    public void lane(float x, float y, float angle, float width, float height, float speed, float maxDistance, float burst) {
        float length = trace(x, y, angle, width, height, speed, maxDistance);
        float endX = x + MathUtils.cosDeg(angle) * length;
        float endY = y + MathUtils.sinDeg(angle) * length;
        if (burst > 0 && !hitsEnemy) {
            probe.set(endX - burst / 2f, endY - burst / 2f, burst, burst);
            hitsEnemy = overlapsEnemy(probe);
        }

        float thickness = Math.min(width, height);
        float sideX = -MathUtils.sinDeg(angle) * thickness / 2f;
        float sideY = MathUtils.cosDeg(angle) * thickness / 2f;
        color(FILL_ALPHA);
        shapes.rectLine(x, y, endX, endY, thickness);
        color(EDGE_ALPHA);
        shapes.rectLine(x + sideX, y + sideY, endX + sideX, endY + sideY, EDGE_WIDTH);
        shapes.rectLine(x - sideX, y - sideY, endX - sideX, endY - sideY, EDGE_WIDTH);
        if (burst > 0) {
            sectorShape(endX, endY, 0, 360, burst * 0.6f);
        } else {
            shapes.rectLine(endX + sideX, endY + sideY, endX - sideX, endY - sideY, EDGE_WIDTH * 2);
        }
    }

    /** Помах зброєю: сектор із центром у героя. */
    public void sector(float x, float y, float startAngle, float sweep, float radius) {
        hitsEnemy = false;
        Polygon area = new Polygon(sectorVertices(x, y, startAngle, sweep, radius));
        for (Enemy enemy : enemies) {
            if (sweep >= 360) {
                float nearestX = MathUtils.clamp(x, enemy.getX(), enemy.getX() + enemy.getWidth());
                float nearestY = MathUtils.clamp(y, enemy.getY(), enemy.getY() + enemy.getHeight());
                hitsEnemy |= (nearestX - x) * (nearestX - x) + (nearestY - y) * (nearestY - y) < radius * radius;
            } else {
                hitsEnemy |= Intersector.overlapConvexPolygons(area, enemy.getBoundingPolygon());
            }
        }
        sectorShape(x, y, startAngle, sweep, radius);
    }

    private void sectorShape(float x, float y, float startAngle, float sweep, float radius) {
        int segments = Math.max(12, (int) (sweep / 9));
        color(FILL_ALPHA);
        shapes.arc(x, y, radius, startAngle, sweep, segments);
        color(EDGE_ALPHA);
        float previousX = x + MathUtils.cosDeg(startAngle) * radius;
        float previousY = y + MathUtils.sinDeg(startAngle) * radius;
        for (int i = 1; i <= segments; i++) {
            float angle = startAngle + sweep * i / segments;
            float nextX = x + MathUtils.cosDeg(angle) * radius;
            float nextY = y + MathUtils.sinDeg(angle) * radius;
            shapes.rectLine(previousX, previousY, nextX, nextY, EDGE_WIDTH);
            previousX = nextX;
            previousY = nextY;
        }
    }

    /** Кільце під ворогом, у якого влучить швидкий удар без прицілювання. */
    public void targetRing(Enemy enemy) {
        float radius = Math.max(enemy.getWidth(), enemy.getHeight()) * 0.62f;
        hitsEnemy = true;
        color(0.55f);
        float previousX = enemy.getCenterX() + radius;
        float previousY = enemy.getCenterY();
        for (int i = 1; i <= 32; i++) {
            float nextX = enemy.getCenterX() + MathUtils.cosDeg(i * 11.25f) * radius;
            float nextY = enemy.getCenterY() + MathUtils.sinDeg(i * 11.25f) * radius;
            if (i % 8 != 0 && i % 8 != 1) shapes.rectLine(previousX, previousY, nextX, nextY, EDGE_WIDTH);
            previousX = nextX;
            previousY = nextY;
        }
    }

    private static float[] sectorVertices(float x, float y, float startAngle, float sweep, float radius) {
        int segments = 8;
        float[] vertices = new float[(segments + 2) * 2];
        vertices[0] = x;
        vertices[1] = y;
        for (int i = 0; i <= segments; i++) {
            float angle = startAngle + Math.min(sweep, 180) * i / segments;
            vertices[2 + i * 2] = x + MathUtils.cosDeg(angle) * radius;
            vertices[3 + i * 2] = y + MathUtils.sinDeg(angle) * radius;
        }
        return vertices;
    }

    private boolean overlapsEnemy(Rectangle area) {
        for (Enemy enemy : enemies) {
            if (area.x < enemy.getX() + enemy.getWidth() && area.x + area.width > enemy.getX()
                && area.y < enemy.getY() + enemy.getHeight() && area.y + area.height > enemy.getY()) return true;
        }
        return false;
    }

    private void color(float alpha) {
        Color base = hitsEnemy ? ON_TARGET : IDLE;
        shapes.setColor(base.r, base.g, base.b, alpha);
    }

    boolean lastShapeHitsEnemy() {
        return hitsEnemy;
    }
}
