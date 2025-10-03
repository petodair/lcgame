package br.com.lcgame.game;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import br.com.lcgame.loader.FontLoader;

public class UI {
	
	private GameScreen screen;
	float alpha = 1.0f;
	
	public UI(GameScreen screen) {
		this.screen = screen;
	}
	
	BitmapFont font = FontLoader.getMaruMonicaFont(16);
	
	public void render(OrthographicCamera camera, SpriteBatch batch, float delta) {
		batch.setProjectionMatrix(camera.combined);
		batch.begin();
		font.draw(batch, 
				"Stamina: " + (int)screen.getPlayer().stamina + "/" + (int)screen.getPlayer().maxStamina, 
				camera.position.x - 190, 
				camera.position.y + 140);
		batch.end();
	}
	
	private void drawCenteredText(SpriteBatch batch, BitmapFont font, String text) {
	    // Mede o tamanho do texto
	    GlyphLayout layout = new GlyphLayout(font, text);
	    
	    float worldWidth = screen.uiViewport.getWorldWidth();
	    float worldHeight = screen.uiViewport.getWorldHeight();
	    
	    //System.out.println("largura :" +screen.uiViewport.getWorldWidth());
	    //System.out.println("altura :" +screen.uiViewport.getWorldHeight());
	    
	    // Calcula posição central
	    float x = (worldWidth - layout.width - 400) / 2f;
	    float y = (worldHeight + layout.height - 300) / 2f;

	    // Desenha
	    font.draw(batch, layout, x, y);
	}

}
