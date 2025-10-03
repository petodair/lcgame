package br.com.lcgame.entity;

import java.util.EnumMap;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import br.com.lcgame.game.GameScreen;

public abstract class Entity {

	protected GameScreen gameScreen;
	public Vector2 position = new Vector2();
	public Vector2 velocity = new Vector2();
	public int speed = 1;

	public enum Direction {
		UP, DOWN, LEFT, RIGHT
	}

	public enum State {
		IDLE, WALKING, ATTACKING
	}

	public Direction direction = Direction.DOWN;
	public State state = State.IDLE;
	
	// Ataque
	protected float attackTimer = 0f;
	protected float attackDuration = 0.5f; // tempo da animação do ataque
	public Rectangle attackHitbox;
	
	protected final EntityPhysics physics;

	protected EnumMap<Direction, Animation<TextureRegion>> walkAnimations;
	protected EnumMap<Direction, Animation<TextureRegion>> attackAnimations;
	
	// Estrutura que guarda offsets por direção
	protected EnumMap<Direction, Vector2> attackOffsets = new EnumMap<>(Direction.class);

	protected float stateTime = 0f;

	public Rectangle solidArea;
	public int width = 16; // tamanho do sprite em pixels
	public int height = 16;
	public boolean collisionOn = false;
	public boolean alive = true;

	public float offsetX;
	public float offsetY;

	// ATRIBUTOS DO PERSONAGEM
	public String name;
	public int maxLife;
	public int life;
	public float maxStamina;
	public float stamina;
	public float staminaRecoveryRate;
	public int maxPositiveEnergy;
	public int positiveEnergy;
	public int level;
	public int strength;
	public int energy;
	public int inspiration;
	public int dexterity;
	public int attack;
	public int attackStaminaCost;
	public int defense;
	public int exp;
	public int nextLevelExp;
	public int coin;
	public int flechas;
	public Entity currentWeapon;
	public Entity currentShield;
	public Projectile projectile;
	public int gender;

	public Entity(GameScreen gs) {
		this.gameScreen = gs;
		this.physics = new EntityPhysics(gameScreen);
		// Inicializa a área sólida com largura e altura do sprite, considerando a
		// escala
		solidArea = new Rectangle(position.x, position.y, width * GameScreen.SCALE, height * GameScreen.SCALE);
	}

	public void update(float delta) {

		// Atualiza área de colisão
		solidArea.setPosition(position.x + offsetX, position.y + offsetY);

		if (state == State.ATTACKING) {
	        attackTimer += delta;
	        if (attackTimer >= attackDuration) {
	            state = State.IDLE; // ou WALK se estiver mexendo
	            attackHitbox = null; // remove a hitbox
	            stateTime = 0;
	        }
	    } else {
			stateTime += delta;
		}
		
	}

	/**
	 * Escolhe a animação a ser rodada com base no State e a desenha
	 */
	public void draw(SpriteBatch batch) {
		if (!alive)
			return;

		Animation<TextureRegion> anim;

		if (state == State.ATTACKING) {
			anim = attackAnimations.get(direction);
			stateTime = attackTimer;
		} else {
			anim = walkAnimations.get(direction);
		}
		if (anim == null)
			return;

		TextureRegion currentFrame = anim.getKeyFrame(stateTime, true);

		if (state == State.ATTACKING) {
		    Vector2 offset = attackOffsets.getOrDefault(direction, Vector2.Zero);

		    batch.draw(currentFrame,
		        position.x + (offset.x * GameScreen.SCALE),
		        position.y + (offset.y * GameScreen.SCALE),
		        currentFrame.getRegionWidth() * GameScreen.SCALE,
		        currentFrame.getRegionHeight() * GameScreen.SCALE
		    );
		} else {
		    batch.draw(currentFrame,
		        position.x,
		        position.y,
		        width * GameScreen.SCALE,
		        height * GameScreen.SCALE
		    );
		}
	}

	public void dispose() {

	}

	/**
	 * Define a área de colisão da entidade
	 * @param offsetX deslocamento vertical
	 * @param offsetY deslocamento horizontal
	 * @param width largura
	 * @param height altura
	 */
	public void setCollisionBox(float offsetX, float offsetY, float width, float height) {
		solidArea.setSize(width, height);
		this.offsetX = offsetX;
		this.offsetY = offsetY;
	}
	
	

	public Color getParticleColor() {
		return Color.WHITE; // ou a cor específica do projétil
	}

	public int getParticleSize() {
		return 4;
	}

	public int getParticleSpeed() {
		return 1;
	}

	public int getParticleMaxLife() {
		return 20;
	}
}
