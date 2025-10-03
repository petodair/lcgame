package br.com.lcgame.entity;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import br.com.lcgame.enemy.Enemy;
import br.com.lcgame.game.GameScreen;

public class Player extends Entity {
	
	private Set<Enemy> enemiesHitThisAttack = new HashSet<>();
	
	private boolean isDashing = false;
	private float dashTime = 0f;        // quanto tempo o dash ainda dura

	private static final float DASH_DURATION = 0.2f;  // 200ms de dash
	private static final float DASH_SPEED = 8f;       // velocidade do dash
	private static final int DASH_COST = 10;

	public Player(GameScreen gameScreen) {
		super(gameScreen);
		
		initialAttributes();

		// Posição inicial (pode ser sobrescrita pela posição no mapa)
		position.set(100, 100);

		// --- Carregamento dos atlases ---
		TextureAtlas atlas = new TextureAtlas(Gdx.files.internal("atlas/charm.atlas"));
		TextureAtlas attackAtlas = new TextureAtlas(Gdx.files.internal("atlas/charm_attack.atlas"));

		// --- Animações de movimento ---
		walkAnimations = new EnumMap<>(Direction.class);
		walkAnimations.put(Direction.UP,
				new Animation<>(0.2f, atlas.findRegions("charm_walk_up"), Animation.PlayMode.LOOP));
		walkAnimations.put(Direction.DOWN,
				new Animation<>(0.2f, atlas.findRegions("charm_walk_down"), Animation.PlayMode.LOOP));
		walkAnimations.put(Direction.LEFT,
				new Animation<>(0.2f, atlas.findRegions("charm_walk_left"), Animation.PlayMode.LOOP));
		walkAnimations.put(Direction.RIGHT,
				new Animation<>(0.2f, atlas.findRegions("charm_walk_right"), Animation.PlayMode.LOOP));

		// --- Animações de ataque ---
		attackAnimations = new EnumMap<>(Direction.class);
		attackAnimations.put(Direction.UP,
				new Animation<>(0.2f, attackAtlas.findRegions("charm_attack_up"), Animation.PlayMode.NORMAL));
		attackAnimations.put(Direction.DOWN,
				new Animation<>(0.2f, attackAtlas.findRegions("charm_attack_down"), Animation.PlayMode.NORMAL));
		attackAnimations.put(Direction.LEFT,
				new Animation<>(0.2f, attackAtlas.findRegions("charm_attack_left"), Animation.PlayMode.NORMAL));
		attackAnimations.put(Direction.RIGHT,
				new Animation<>(0.2f, attackAtlas.findRegions("charm_attack_right"), Animation.PlayMode.NORMAL));

		// --- Offsets de ataque (ajuste fino) ---
		attackOffsets.put(Direction.UP, new Vector2(0, 0));
		attackOffsets.put(Direction.DOWN, new Vector2(0, -16));
		attackOffsets.put(Direction.LEFT, new Vector2(-16, 0));
		attackOffsets.put(Direction.RIGHT, new Vector2(0, 0));

		// --- Atributos do player ---
		speed = 2;

		/*
         * offsetX: 2 → recuo horizontal para centralizar a colisão.
         * offsetY: 0 → base do sprite.
         * width: 12 → menor que 16 px para não cobrir ombros/braços.
         * height: 4 → apenas os "pés".
         */
		setCollisionBox(2 * GameScreen.SCALE, 0, 12 * GameScreen.SCALE, 4 * GameScreen.SCALE);

	}
	
	public void initialAttributes() {
		maxLife = 30;
		life = maxLife;
		maxStamina = 30;
		stamina = maxStamina;
		staminaRecoveryRate = 5f;
		attackStaminaCost = 10;
	}

	// ========================
    // Ciclo de atualização
    // ========================
	@Override
	public void update(float delta) {
		velocity.set(0, 0);

		handleAttributes(delta);
		handleInput();
	    handleMovement(delta);

		super.update(delta);
	}
	
	// ========================
	// Input
	// ========================
	private void handleInput() {
	    if (Gdx.input.isKeyPressed(Input.Keys.W)) velocity.y += 1;
	    if (Gdx.input.isKeyPressed(Input.Keys.S)) velocity.y -= 1;
	    if (Gdx.input.isKeyPressed(Input.Keys.A)) velocity.x -= 1;
	    if (Gdx.input.isKeyPressed(Input.Keys.D)) velocity.x += 1;
	    
	    if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && !isDashing && stamina >= DASH_COST) {
	        isDashing = true;
	        dashTime = DASH_DURATION;
	        stamina -= DASH_COST;
	    }
	    
	    // Ataque só inicia se não estiver atacando já
	    if (Gdx.input.isKeyPressed(Input.Keys.ENTER) && state != State.ATTACKING && stamina >= attackStaminaCost) {
	        handleAttack(); 
	    }
	}
	
	// ========================
	// Movimento
	// ========================
	private void handleMovement(float delta) {
	    boolean moving = velocity.len2() > 0;

	    if (moving && state != State.ATTACKING) {
	        velocity.nor().scl(speed);
	        
	        if (isDashing) {
		        dashTime -= delta;
		        if (dashTime > 0) {
		            // move mais rápido na direção atual
		            velocity.nor().scl(DASH_SPEED);
		        } else {
		            isDashing = false;
		        }
		    }
	        
	        physics.tryMove(this, velocity);

	        // Atualiza direção
	        if (Math.abs(velocity.y) >= Math.abs(velocity.x)) {
	            direction = (velocity.y > 0) ? Direction.UP : Direction.DOWN;
	        } else {
	            direction = (velocity.x > 0) ? Direction.RIGHT : Direction.LEFT;
	        }

	    } else if (state == State.ATTACKING) {
	        // Mantém animação de ataque mesmo parado
	    } else {
	        stateTime = 0; // Reinicia animação se parado
	    }
	    
	}
	
	// ========================
	// Ataque
	// ========================
	private void handleAttack() {
	    state = State.ATTACKING;
	    attackTimer = 0f;
	    stamina -= attackStaminaCost;
	    startAttack();
	}
	
	private void handleAttributes(float delta) {
		if (life <= 0) {
			life = 0;
		}
		if (stamina <= 0) {
			stamina = 0;
		}
		if (stamina < maxStamina) {
		    stamina += staminaRecoveryRate * delta;
		    if (stamina > maxStamina) {
		        stamina = maxStamina;
		    }
		}
	}
	
	/**
	 * Lógica de ataque
	 */
	private void startAttack() {
	    state = State.ATTACKING;
	    attackTimer = 0;
	    enemiesHitThisAttack.clear(); // limpa antes de cada ataque

	    float x = position.x;
	    float y = position.y;

	    switch (direction) {
	        case UP:
	            attackHitbox = new Rectangle(x, y + height, 16 * GameScreen.SCALE, 20 * GameScreen.SCALE);
	            break;
	        case DOWN:
	            attackHitbox = new Rectangle(x, y - 10 * GameScreen.SCALE, 16 * GameScreen.SCALE, 16 * GameScreen.SCALE);
	            break;
	        case LEFT:
	            attackHitbox = new Rectangle(x - 10 * GameScreen.SCALE, y, 16 * GameScreen.SCALE, 16 * GameScreen.SCALE);
	            break;
	        case RIGHT:
	            attackHitbox = new Rectangle(x + width, y, 20 * GameScreen.SCALE, 16 * GameScreen.SCALE);
	            break;
	    }
	}

	/**
	 * Checa se o inimigo já está na lista
	 * de inimigos atingidos pelo ataque
	 */
	public boolean hasHitEnemy(Enemy e) {
	    return enemiesHitThisAttack.contains(e);
	}

	/**
	 * Adiciona o inimigo na lista de
	 * inimigos atingidos pelo ataque
	 */
	public void registerHit(Enemy e) {
	    enemiesHitThisAttack.add(e);
	}
	
	/**
	 * Corrige a posição do centro do player,
	 * pois naturalmente a sprite começa a ser 
	 * desenhada do canto superior
	 * @return
	 */
	public Vector2 getCenter() {
	    return new Vector2(
	        position.x + (width * GameScreen.SCALE) / 2f,
	        position.y + (height * GameScreen.SCALE) / 2f
	    );
	}


}
