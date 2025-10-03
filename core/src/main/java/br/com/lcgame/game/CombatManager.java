package br.com.lcgame.game;

import br.com.lcgame.entity.Entity.State;
import br.com.lcgame.enemy.Enemy;
import br.com.lcgame.entity.Player;

public class CombatManager {

	/**
	 * Classe responsável por gerenciar a lógica de combate
	 * como causar dano quando o player atingir o inimigo
	 * 
	 * @author Peterson Odair
	 * @version 1.0
	 */
    private final GameScreen screen;

    public CombatManager(GameScreen screen) {
        this.screen = screen;
    }

    public void update(float delta) {
        Player player = screen.getPlayer();

        // dano aos inimigos
        if (player.state == State.ATTACKING && player.attackHitbox != null) {
            for (Enemy enemy : screen.enemies) {
                if (enemy.alive && !player.hasHitEnemy(enemy) &&
                        enemy.solidArea.overlaps(player.attackHitbox)) {
                    enemy.takeDamage(10);
                    player.registerHit(enemy);
                    System.out.println(enemy.name + " recebeu dano!");
                }
            }
        }
    }
}
