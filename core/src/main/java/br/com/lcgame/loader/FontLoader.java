package br.com.lcgame.loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

public class FontLoader {
	
	private static BitmapFont font;
	private static FreeTypeFontGenerator generator;
	private static FreeTypeFontParameter parameter;
	
	public static BitmapFont getDeafultFont() {
		return new BitmapFont();
	}
	
	public static BitmapFont getMaruMonicaFont(int size) {
		generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/x12y16pxMaruMonica.ttf"));
		parameter = new FreeTypeFontParameter();
		parameter.size = size;
		font = generator.generateFont(parameter);
        generator.dispose();
        return font;
	}

}
