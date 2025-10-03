package br.com.lcgame.enemy;

import java.util.EnumMap;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import br.com.lcgame.game.GameScreen;

public class EN_Blueberdito extends Enemy {

	private float actionTimer = 0;
	// private float shotCooldown = 2f; // tempo em segundos entre tiros
	// private float shotTimer = 0;
	private boolean chasingPlayer = true;
	private float chaseTimer = 0;
	private final float maxChaseTime = 40f; // persegue por 5 segundos após ser atacado

	public EN_Blueberdito(GameScreen gameScreen) {
		super(gameScreen);

		name = "Blueberdito";
		speed = 1;
		maxLife = 4;
		life = maxLife;
		attack = 5;
		defense = 0;
		exp = 3;

		setCollisionBox(1 * GameScreen.SCALE, 1 * GameScreen.SCALE, 15 * GameScreen.SCALE, 14 * GameScreen.SCALE);

		loadTextures();
	}

	private void loadTextures() {
		TextureAtlas atlas = new TextureAtlas(Gdx.files.internal("atlas/blueberdito.atlas"));

		walkAnimations = new EnumMap<>(Direction.class);

		walkAnimations.put(Direction.UP,
				new Animation<>(0.2f, atlas.findRegions("blueberdito_up"), Animation.PlayMode.LOOP));
		walkAnimations.put(Direction.DOWN,
				new Animation<>(0.2f, atlas.findRegions("blueberdito_down"), Animation.PlayMode.LOOP));
		walkAnimations.put(Direction.LEFT,
				new Animation<>(0.2f, atlas.findRegions("blueberdito_left"), Animation.PlayMode.LOOP));
		walkAnimations.put(Direction.RIGHT,
				new Animation<>(0.2f, atlas.findRegions("blueberdito_right"), Animation.PlayMode.LOOP));
	}

	@Override
	protected void setAction() {
		actionLockCounter++;
		if (actionLockCounter >= 120) {
			int i = random.nextInt(100) + 1;
			if (i <= 25)
				direction = Direction.UP;
			else if (i <= 50)
				direction = Direction.DOWN;
			else if (i <= 75)
				direction = Direction.LEFT;
			else
				direction = Direction.RIGHT;
			actionLockCounter = 0;
		}
	}

	@Override
	public void checkDrop() {
		int i = random.nextInt(100) + 1;
		if (i < 50) {
			// dropItem(new com.yourgame.object.GoldenCoin(gameScreen));
		} else if (i < 75) {
			// dropItem(new com.yourgame.object.CascaBlueberdito(gameScreen));
		}
		// Pode adicionar outros drops aqui
	}

	@Override
	public void update(float delta) {
		if (chasingPlayer) {
			chaseTimer += delta;

			Vector2 playerPos = gameScreen.getPlayer().position;
			Vector2 toPlayer = new Vector2(playerPos).sub(position);

			// Atualiza a direção corretamente enquanto segue o player
			if (Math.abs(toPlayer.x) > Math.abs(toPlayer.y)) {
				direction = toPlayer.x > 0 ? Direction.RIGHT : Direction.LEFT;
			} else {
				direction = toPlayer.y > 0 ? Direction.UP : Direction.DOWN;
			}

			velocity.set(toPlayer).nor().scl(speed);

			if (chaseTimer >= maxChaseTime) {
				chasingPlayer = false;
				velocity.setZero();
			}
		} else {
			actionTimer += delta;
			if (actionTimer >= 2f) {
				int dir = MathUtils.random(3);
				switch (dir) {
					case 0: direction = Direction.UP; break;
					case 1: direction = Direction.DOWN; break;
					case 2: direction = Direction.LEFT; break;
					case 3: direction = Direction.RIGHT; break;
				}
				velocity.setZero();
				switch (direction) {
					case UP: velocity.y = speed; break;
					case DOWN: velocity.y = -speed; break;
					case LEFT: velocity.x = -speed; break;
					case RIGHT: velocity.x = speed; break;
				}
				actionTimer = 0;
			}
		}

		physics.tryMove(this, velocity);
		super.update(delta); // <- CHAME AQUI, no final
	}


	@Override
	public void takeDamage(int damage) {
		life -= damage;
		if (life <= 0) {
			//alive = false;
			// drop, animação de morte etc.
		}

		// Ativar modo de perseguição
		chasingPlayer = true;
		chaseTimer = 0;
	}

}
