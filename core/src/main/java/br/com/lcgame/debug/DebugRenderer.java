package br.com.lcgame.debug;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

import br.com.lcgame.enemy.Enemy;
import br.com.lcgame.entity.Player;
import br.com.lcgame.game.GameScreen;
import br.com.lcgame.loader.FontLoader;

public class DebugRenderer {

	private final ShapeRenderer shapeRenderer;
	private final BitmapFont font;

	public DebugRenderer() {
		this.shapeRenderer = new ShapeRenderer();
		font = FontLoader.getMaruMonicaFont(16);
	}

	/**
	 * Renderiza caixas de colisão (visual)
	 * 
	 * @param screen
	 * @param camera
	 */
	public void renderCollision(GameScreen screen, OrthographicCamera camera, SpriteBatch batch) {

		// === HITBOXES ===
		shapeRenderer.setProjectionMatrix(camera.combined);
		shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

		// paredes (vermelho)
		shapeRenderer.setColor(Color.RED);
		for (Rectangle wall : screen.getWalls()) {
			shapeRenderer.rect(wall.x, wall.y, wall.width, wall.height);
		}

		// inimigos (azul)
		shapeRenderer.setColor(Color.BLUE);
		for (Enemy enemy : screen.enemies) {
			Rectangle enemyRect = enemy.solidArea;
			shapeRenderer.rect(enemyRect.x, enemyRect.y, enemyRect.width, enemyRect.height);
		}

		// player (verde)
		Player player = screen.getPlayer();
		shapeRenderer.setColor(Color.GREEN);
		Rectangle playerRect = player.solidArea;
		shapeRenderer.rect(playerRect.x, playerRect.y, playerRect.width, playerRect.height);

		// hitbox do ataque (laranja)
		shapeRenderer.setColor(Color.ORANGE);
		if (player.attackHitbox != null) {
			shapeRenderer.rect(player.attackHitbox.x, player.attackHitbox.y, player.attackHitbox.width,
					player.attackHitbox.height);
		}

		shapeRenderer.end();
	}

	public void renderDebug(GameScreen screen, OrthographicCamera camera, SpriteBatch batch) {
		
		// === HUD TEXTO ===
		batch.setProjectionMatrix(camera.combined);
		batch.begin();

		Player player = screen.getPlayer();
		float zoom = camera.zoom;
		font.draw(batch, "FPS: " + Gdx.graphics.getFramesPerSecond(), camera.position.x - 190, camera.position.y + 140);
		font.draw(batch, String.format("Player: (%.0f, %.0f)", player.position.x, player.position.y),
				camera.position.x - 190, camera.position.y + 120);
		font.draw(batch, "Zoom: " + String.format("%.2f", zoom), camera.position.x - 190, camera.position.y + 100);
		font.draw(batch, "Inimigos: " + screen.enemies.size(), camera.position.x - 190, camera.position.y + 80);

		batch.end();
	}

	public void dispose() {
		shapeRenderer.dispose();
		font.dispose();
	}
}