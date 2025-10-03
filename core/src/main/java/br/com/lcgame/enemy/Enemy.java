package br.com.lcgame.enemy;

import java.util.Random;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import br.com.lcgame.entity.Entity;
import br.com.lcgame.entity.Projectile;
import br.com.lcgame.game.GameScreen;

public abstract class Enemy extends Entity {

    protected int maxLife;
    protected int life;
    protected int attack;
    protected int defense;
    protected int exp;

    protected int actionLockCounter = 0;
    protected int shotAvailableCounter = 0;

    protected Projectile projectile; // Classe para o projétil (você pode criar uma classe base para projéteis)
    protected Random random = new Random();
    
    

    public Enemy(GameScreen gs) {
        super(gs);
        // Você pode inicializar valores default aqui, se quiser
    }

    /**
     * Define a movimentação ou ações do inimigo.
     * Deve ser chamado no update para decidir a direção e ataque.
     */
    protected void setAction() {
        actionLockCounter++;
        if (actionLockCounter >= 120) {
            int i = random.nextInt(100) + 1;
            if (i <= 25) direction = Direction.UP;
            else if (i <= 50) direction = Direction.DOWN;
            else if (i <= 75) direction = Direction.LEFT;
            else direction = Direction.RIGHT;
            actionLockCounter = 0;
        }
        
        shotAvailableCounter++;
        int shootChance = random.nextInt(100) + 1;
        if (shootChance > 99 && projectile != null && !projectile.alive && shotAvailableCounter >= 30) {
            shoot();
            shotAvailableCounter = 0;
        }
    }

    /**
     * Método para disparar o projétil na direção atual.
     * Você deve implementar ou sobrescrever esse método nas subclasses.
     */
    protected void shoot() {
        if (projectile != null) {
            projectile.set(position.x, position.y, direction, this);
            gameScreen.addProjectile(projectile); // Você precisa criar esse método no GameScreen
        }
    }

    /**
     * Reação ao receber dano, pode ser sobrescrita para efeitos especiais.
     */
    public abstract void takeDamage(int damage);

    /**
     * Método chamado para gerar drops quando o inimigo morrer.
     * Deve ser implementado em subclasses para definir itens específicos.
     */
    public abstract void checkDrop();

    @Override
    public void update(float delta) {
        setAction();
        super.update(delta);
    }

    @Override
    public void draw(SpriteBatch batch) {
        super.draw(batch);
    }
}

