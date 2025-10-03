package br.com.lcgame.world;

import com.badlogic.gdx.math.Vector2;

import br.com.lcgame.enemy.EN_Blueberdito;
import br.com.lcgame.game.GameScreen;

public class WorldEntitySpawner {

    private final GameScreen gameScreen;

    public WorldEntitySpawner(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
    }

    public void spawnEnemies() {
        EN_Blueberdito enemy1 = new EN_Blueberdito(gameScreen);
        enemy1.position.set(tileToWorld(13,23));
        //gameScreen.enemies.add(enemy1); // ou gameScreen.spawnEntity(enemy1);

        EN_Blueberdito enemy2 = new EN_Blueberdito(gameScreen);
        enemy2.position.set(tileToWorld(15,23));
        //gameScreen.enemies.add(enemy2);
    }
    
    public Vector2 tileToWorld(int tileX, int tileY) {
    	// Se o mapa tem, por exemplo, 30 tiles de altura
    	int mapTileHeight = gameScreen.getMap().getProperties().get("height", Integer.class);

    	// Corrige o eixo Y invertido (Tiled -> LibGDX)
    	tileY = mapTileHeight - tileY - 1;
        return new Vector2(
            tileX * GameScreen.TILE_SIZE * GameScreen.SCALE,
            tileY * GameScreen.TILE_SIZE * GameScreen.SCALE
        );
    }

    public void spawnNPCs() {
        // Exemplo futuro: adicionar NPCs
    }

    public void spawnObjects() {
        // Exemplo futuro: adicionar objetos coletáveis ou interativos
    }

    public void spawnAll() {
        spawnEnemies();
        spawnNPCs();
        spawnObjects();
    }
}
