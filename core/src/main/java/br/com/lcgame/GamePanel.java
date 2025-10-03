package br.com.lcgame;

import com.badlogic.gdx.Game;

import br.com.lcgame.game.create.InsertNameScreen;

/** A classe GAME é responsável por manipular múltiplas telas, menu, opções
 * jogo, etc */
public class GamePanel extends Game {
	
	public static int SCREEN_WIDTH = 960;
	public static int SCREEN_HEIGHT = 720;
	public KeyHandle keyHandle;

    @Override
    public void create() {
       //setScreen(new GameScreen(this,"Viajante","Homem"));
    	setScreen(new InsertNameScreen(this));
    }

    @Override
    public void render() {
    	super.render();
    }

    @Override
    public void dispose() {
    }
}
