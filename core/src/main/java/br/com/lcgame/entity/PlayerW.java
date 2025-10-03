package br.com.lcgame.entity;

import java.util.EnumMap;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;

import br.com.lcgame.game.GameScreen;

public class PlayerW extends Player {

	public PlayerW(GameScreen gameScreen) {
		super(gameScreen);

		TextureAtlas atlas = new TextureAtlas(Gdx.files.internal("atlas/charw.atlas"));
		
		walkAnimations = new EnumMap<>(Direction.class);
		
		walkAnimations.put(Direction.UP,    new Animation<>(0.2f, atlas.findRegions("charw_walk_up"), Animation.PlayMode.LOOP));
		walkAnimations.put(Direction.DOWN,  new Animation<>(0.2f, atlas.findRegions("charw_walk_down"), Animation.PlayMode.LOOP));
		walkAnimations.put(Direction.LEFT,  new Animation<>(0.2f, atlas.findRegions("charw_walk_left"), Animation.PlayMode.LOOP));
		walkAnimations.put(Direction.RIGHT, new Animation<>(0.2f, atlas.findRegions("charw_walk_right"), Animation.PlayMode.LOOP));
	}

}
