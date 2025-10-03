package br.com.lcgame.game.create;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import br.com.lcgame.GamePanel;
import br.com.lcgame.loader.FontLoader;

public abstract class CreateGameScreen extends ScreenAdapter {
	
    protected Viewport viewport;            // A janela do jogo (proporção e redimensionamento)
    protected SpriteBatch batch;            // Responsável por desenhar sprites na GPU
    protected BitmapFont font;              // Fonte bitmap para textos
    protected GlyphLayout layout;
    
    @Override
    public void show() {
    	viewport = new FitViewport(GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
        batch = new SpriteBatch();
        layout = new GlyphLayout();
        font = FontLoader.getMaruMonicaFont(45);
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }
    
    protected void centerText(String text, float y) {
        layout.setText(font, text);
        float x = (GamePanel.SCREEN_WIDTH - layout.width) / 2f;
        font.draw(batch, layout, x, y);
    }

    protected void horizontalCenterText(String text, float y) {
        layout.setText(font, text);
        float x = (GamePanel.SCREEN_WIDTH - layout.width) / 2f;
        font.draw(batch, layout, x, y);
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }

}
