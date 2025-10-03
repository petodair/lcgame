package br.com.lcgame.entity;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

import br.com.lcgame.game.GameScreen;

public abstract class Projectile extends Entity {

    protected Entity user;
    protected int maxLife = 60;
    protected int life = maxLife;
    protected int attack = 1;
    protected int useCost = 1;
    
    protected Texture sprite;
    protected float projectileSpeed = 2f;
    public boolean active = false;
    protected boolean colidiu;

    public Projectile(GameScreen gameScreen) {
        super(gameScreen);

        // Projétil é menor
        solidArea = new Rectangle(position.x, position.y, 8 * GameScreen.SCALE, 8 * GameScreen.SCALE);
    }

    public void set(float x, float y, Direction direction, Entity user) {
        this.position.set(x, y);
        this.direction = direction;
        this.user = user;
        this.alive = true;
        this.life = maxLife;
        this.velocity.set(0, 0);
        this.active = true;

        // Atualiza a área de colisão
        solidArea.setPosition(x, y);
    }

    @Override
    public void update(float delta) {
        if (!alive) return;

        switch (direction) {
            case UP:    velocity.set(0, projectileSpeed); break;
            case DOWN:  velocity.set(0, -projectileSpeed); break;
            case LEFT:  velocity.set(-projectileSpeed, 0); break;
            case RIGHT: velocity.set(projectileSpeed, 0); break;
        }
        
        if(colidiu) {
            alive = false;
            // Gera partículas chamando o ParticleSystem do GameScreen
            //gameScreen.getParticleSystem().generateParticles(this, position.x, position.y);
        }

        position.add(velocity);
        solidArea.setPosition(position.x, position.y);

        // Aqui futuramente: checar colisão com o player ou inimigos
        // Por enquanto só controlamos o tempo de vida
        life--;
        if (life <= 0) {
            alive = false;
        }
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (!alive || sprite == null) return;

        batch.draw(sprite, position.x, position.y,
                solidArea.width, solidArea.height);
    }

    public void setSprite(Texture texture) {
        this.sprite = texture;
    }

    public boolean isAlive() {
        return alive;
    }

    public int getAttack() {
        return attack;
    }

    public Entity getUser() {
        return user;
    }

    public void deactivate() {
        alive = false;
    }
}
