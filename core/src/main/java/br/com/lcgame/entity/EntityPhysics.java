package br.com.lcgame.entity;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import br.com.lcgame.enemy.Enemy;
import br.com.lcgame.game.GameScreen;

public class EntityPhysics {

    private final GameScreen gameScreen;

    public EntityPhysics(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
    }

    public boolean tryMove(Entity entity, Vector2 velocity) {
        if (velocity.isZero()) return false;

        boolean moved = false;

        // Tenta mover no eixo X
        if (velocity.x != 0) {
            float newX = entity.position.x + velocity.x;

            Rectangle futureAreaX = new Rectangle(
                newX + entity.offsetX,
                entity.position.y + entity.offsetY,
                entity.solidArea.width,
                entity.solidArea.height
            );

            if (!gameScreen.checkCollisionAt(futureAreaX) && !collidesWithEntities(entity, futureAreaX)) {
                entity.position.x = newX;
                moved = true;
            }
        }

        // Tenta mover no eixo Y
        if (velocity.y != 0) {
            float newY = entity.position.y + velocity.y;

            Rectangle futureAreaY = new Rectangle(
                entity.position.x + entity.offsetX,
                newY + entity.offsetY,
                entity.solidArea.width,
                entity.solidArea.height
            );

            if (!gameScreen.checkCollisionAt(futureAreaY) && !collidesWithEntities(entity, futureAreaY)) {
                entity.position.y = newY;
                moved = true;
            }
        }

        return moved;
    }

    
    private boolean collidesWithEntities(Entity self, Rectangle futureArea) {
        for (Enemy other : gameScreen.enemies) {
            if (other == self || !other.alive) continue;

            Rectangle otherBounds = new Rectangle(
                other.position.x + other.offsetX,
                other.position.y + other.offsetY,
                other.solidArea.width,
                other.solidArea.height
            );

            if (futureArea.overlaps(otherBounds)) {
                return true;
            }
        }

        // Opcional: se quiser impedir colisão com o player também
        if (self != gameScreen.getPlayer()) {
            Entity player = gameScreen.getPlayer();
            Rectangle playerBounds = new Rectangle(
                player.position.x + player.offsetX,
                player.position.y + player.offsetY,
                player.solidArea.width,
                player.solidArea.height
            );

            if (futureArea.overlaps(playerBounds)) {
                return true;
            }
        }

        return false;
    }

}
