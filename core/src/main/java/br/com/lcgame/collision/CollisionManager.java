package br.com.lcgame.collision;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

public class CollisionManager {
	public static List<Rectangle> loadCollisionObjects(MapObjects objects, float unitScale) {
        List<Rectangle> walls = new ArrayList<>();

        for (MapObject obj : objects) {
            if (obj instanceof RectangleMapObject) {
                Rectangle base = ((RectangleMapObject) obj).getRectangle();
                Rectangle rect = new Rectangle(
                    base.x * unitScale,
                    base.y * unitScale,
                    base.width * unitScale,
                    base.height * unitScale
                );
                walls.add(rect);

            } else if (obj instanceof PolygonMapObject) {
                Polygon polygon = new Polygon(((PolygonMapObject) obj).getPolygon().getVertices());
                polygon.setPosition(
                    ((PolygonMapObject) obj).getPolygon().getX() * unitScale,
                    ((PolygonMapObject) obj).getPolygon().getY() * unitScale
                );
                polygon.setScale(unitScale, unitScale);
                walls.add(polygon.getBoundingRectangle());
            }
        }

        return walls;
    }
}
