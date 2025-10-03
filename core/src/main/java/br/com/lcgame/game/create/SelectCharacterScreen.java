package br.com.lcgame.game.create;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;

import br.com.lcgame.GamePanel;
import br.com.lcgame.game.GameScreen;

public class SelectCharacterScreen extends CreateGameScreen {

    private final GamePanel game;
    private final String playerName;

    private int selectedIndex = 0; // 0 = Homem, 1 = Mulher
    private Texture bgMale;
    private Texture bgFemale;

    public SelectCharacterScreen(GamePanel game, String playerName) {
        this.game = game;
        this.playerName = playerName;
    }

    @Override
    public void show() {
        super.show();
        bgMale = new Texture("bg_male.png");
        bgFemale = new Texture("bg_female.png");
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin();

        // Fundo dinâmico
        batch.draw(selectedIndex == 0 ? bgMale : bgFemale, 0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);

        // Título
        centerText("Escolha seu personagem", GamePanel.SCREEN_HEIGHT - 100);

        // Opções
        float optionY = GamePanel.SCREEN_HEIGHT / 2f;
        font.draw(batch, (selectedIndex == 0 ? ">" : "") + " Homem", 100, optionY);
        font.draw(batch, (selectedIndex == 1 ? ">" : "") + " Mulher", 100, optionY - 50);

        // Instruções
        font.draw(batch, "Use A / D para mudar, ENTER para confirmar", 100, 100);

        batch.end();

        // Controle de seleção
        if (Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            selectedIndex = (selectedIndex + 1) % 2; // alterna entre 0 e 1
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selectedIndex = (selectedIndex + 1) % 2;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            String selected = selectedIndex == 0 ? "Homem" : "Mulher";
            System.out.println("Personagem selecionado: " + selected);
            
            game.setScreen(new GameScreen(playerName, selected));
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        bgMale.dispose();
        bgFemale.dispose();
    }
}
