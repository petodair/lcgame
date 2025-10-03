package br.com.lcgame.game.create;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.ScreenUtils;

import br.com.lcgame.GamePanel;

public class ConfirmNameScreen extends CreateGameScreen {

    private final GamePanel game;
    private final String playerName;

    public ConfirmNameScreen(GamePanel game, String playerName) {
        this.game = game;
        this.playerName = playerName;
    }

    @Override
    public void show() {
        super.show(); // garante que o viewport seja atualizado corretamente
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin();

        String message = "Deseja mesmo se chamar \"" + playerName + "\"?";
        centerText(message, GamePanel.SCREEN_HEIGHT / 2f + 40);
        font.draw(batch, "Pressione ENTER para confirmar", 50, GamePanel.SCREEN_HEIGHT / 2f - 10);
        font.draw(batch, "Pressione ESC para voltar", 50, GamePanel.SCREEN_HEIGHT / 2f - 50);

        batch.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            System.out.println("Nome confirmado: " + playerName);
            // Aqui você pode passar para a próxima etapa do jogo
            game.setScreen(new SelectCharacterScreen(game, playerName));
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new InsertNameScreen(game));
        }
    }
}
