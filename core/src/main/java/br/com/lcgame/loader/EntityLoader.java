package br.com.lcgame.loader;

import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.tiled.TiledMap;

import br.com.lcgame.entity.Player;
import br.com.lcgame.game.GameScreen;

public class EntityLoader {

    private static final float UNIT_SCALE = GameScreen.SCALE;

    public static Player loadPlayer(GameScreen gameScreen, TiledMap map) {
        MapObjects objects = map.getLayers().get("Objects").getObjects();
        MapObject playerSpawn = objects.get("Player");

        Player player = new Player(gameScreen);

        if (playerSpawn != null) {
            float x = playerSpawn.getProperties().get("x", Float.class) * UNIT_SCALE;
            float y = playerSpawn.getProperties().get("y", Float.class) * UNIT_SCALE;
            player.position.set(x, y);
        } else {
            player.position.set(0, 0); // fallback
        }

        return player;
    }

    // No futuro: métodos como `loadNPCs()`, `loadEnemies()` etc.
}
