package br.com.lcgame.loader;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.PolygonMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

public class MapLoader {

    private final TiledMap map;
    private final float unitScale;

    private final float mapWidthInPixels;
    private final float mapHeightInPixels;

    private final List<Rectangle> walls = new ArrayList<>();
    private final Rectangle playerSpawn;

    public MapLoader(String mapPath, float unitScale) {
        this.unitScale = unitScale;
        this.map = new TmxMapLoader().load(mapPath);

        int tileWidth = map.getProperties().get("tilewidth", Integer.class);
        int tileHeight = map.getProperties().get("tileheight", Integer.class);
        int mapWidth = map.getProperties().get("width", Integer.class);
        int mapHeight = map.getProperties().get("height", Integer.class);

        this.mapWidthInPixels = mapWidth * tileWidth * unitScale;
        this.mapHeightInPixels = mapHeight * tileHeight * unitScale;

        this.playerSpawn = loadPlayerSpawn();
        loadCollisionObjects();
    }

    private Rectangle loadPlayerSpawn() {
        MapObject playerObj = map.getLayers().get("Objects").getObjects().get("Player");
        if (playerObj != null) {
            float x = playerObj.getProperties().get("x", Float.class) * unitScale;
            float y = playerObj.getProperties().get("y", Float.class) * unitScale;
            return new Rectangle(x, y, 0, 0);
        }
        return new Rectangle(0, 0, 0, 0);
    }

    private void loadCollisionObjects() {
        MapObjects objects = map.getLayers().get("Collision").getObjects();

        for (MapObject obj : objects) {
            if (obj instanceof RectangleMapObject) {
                Rectangle r = ((RectangleMapObject) obj).getRectangle();
                walls.add(new Rectangle(
                    r.x * unitScale,
                    r.y * unitScale,
                    r.width * unitScale,
                    r.height * unitScale
                ));
            } else if (obj instanceof PolygonMapObject) {
                Polygon poly = new Polygon(((PolygonMapObject) obj).getPolygon().getVertices());
                poly.setPosition(
                    ((PolygonMapObject) obj).getPolygon().getX() * unitScale,
                    ((PolygonMapObject) obj).getPolygon().getY() * unitScale
                );
                poly.setScale(unitScale, unitScale);
                walls.add(poly.getBoundingRectangle());
            }
        }
    }

    public TiledMap getMap() {
        return map;
    }

    public List<Rectangle> getWalls() {
        return walls;
    }

    public Rectangle getPlayerSpawn() {
        return playerSpawn;
    }

    public float getMapWidthInPixels() {
        return mapWidthInPixels;
    }

    public float getMapHeightInPixels() {
        return mapHeightInPixels;
    }
}