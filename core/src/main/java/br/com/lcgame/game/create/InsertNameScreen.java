package br.com.lcgame.game.create;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

import br.com.lcgame.GamePanel;

public class InsertNameScreen extends CreateGameScreen {
	
	private GamePanel game;
    private ShapeRenderer shapeRenderer;  // Para desenhar formas geométricas (seletor)

    private int charCol = 0;              // Coluna selecionada no seletor de caracteres
    private int charRow = 0;              // Linha selecionada no seletor de caracteres
    private boolean lowerChars = false;   // Indica se os caracteres são minúsculos

    private List<Character> charList = new ArrayList<>();  // Lista de caracteres digitados no nome
    private String playerName = "";       // Nome atual do jogador
    private int fontSize = 45;            // Tamanho da fonte usada para desenhar os caracteres
    private final int maxNameLength = 12; // Limite máximo de caracteres no nome

    private List<String> characters;      // Lista dos caracteres disponíveis para seleção
    
    public InsertNameScreen(GamePanel game) {
    	this.game = game;
    }

    @Override
    public void show() {
        super.show();
        shapeRenderer = new ShapeRenderer();
        atualizarListaDeCaracteres();
    }

    // Atualiza a lista de caracteres com base na flag de maiúsculas/minúsculas
    private void atualizarListaDeCaracteres() {
        characters = new ArrayList<>();
        if (!lowerChars) {
            for (char c = 'A'; c <= 'Z'; c++) {
                characters.add(String.valueOf(c));
            }
        } else {
            for (char c = 'a'; c <= 'z'; c++) {
                characters.add(String.valueOf(c));
            }
        }
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();

        tratarEntradaDoUsuario();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        desenharTextos();
        font.draw(batch, "Pressione SPACE para confirmar", 50, 115);
        font.draw(batch, "M para maíusculas ou minusculas", 50, 65);

        batch.end();

        desenharSeletor();
    }

    // Trata a entrada do usuário para navegação e inserção de caracteres
    private void tratarEntradaDoUsuario() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            lowerChars = !lowerChars;      // Alterna maiúsculas/minúsculas
            atualizarListaDeCaracteres();
        }

        // Navegação no seletor
        if (Gdx.input.isKeyJustPressed(Input.Keys.D) || Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            charCol = (charCol + 1) % 8;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.A) || Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            charCol = (charCol + 7) % 8;  // Navega para esquerda com wrap-around
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP)) {
            charRow = (charRow + 3) % 4;  // Navega para cima com wrap-around
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.S) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) {
            charRow = (charRow + 1) % 4;  // Navega para baixo com wrap-around
        }

        int charIndex = charCol + (charRow * 8);

        // Insere o caractere selecionado ao apertar ENTER (se não ultrapassar o limite)
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (playerName.length() < maxNameLength && charIndex < characters.size()) {
                charList.add(characters.get(charIndex).charAt(0));
                atualizarNomeDoJogador();
            }
        }

        // Apaga o último caractere ao apertar BACKSPACE
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE)) {
            if (!charList.isEmpty()) {
                charList.remove(charList.size() - 1);
                atualizarNomeDoJogador();
            }
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            // Confirma o nome e vai para a próxima tela
            StringBuilder sb = new StringBuilder();
            for (Character c : charList) {
                sb.append(c);
            }
            playerName = sb.toString();
            game.setScreen(new ConfirmNameScreen(game, playerName));
        }
    }

    // Atualiza a string playerName a partir da lista de caracteres digitados
    private void atualizarNomeDoJogador() {
        StringBuilder sb = new StringBuilder();
        for (Character c : charList) {
            sb.append(c);
        }
        playerName = sb.toString();
    }

    // Desenha as instruções e o nome atual do jogador
    private void desenharTextos() {
        horizontalCenterText("Insira seu nome:", 600);
        horizontalCenterText(playerName, 500);

        int space = 0;
        int startCharX = 315;
        int startCharY = 400;
        int charX = startCharX;
        int charY = startCharY;

        // Desenha os caracteres disponíveis para seleção
        for (int i = 0; i < characters.size(); i++) {
            font.draw(batch, characters.get(i), charX, charY);
            charX += fontSize + space;

            if (i == 7 || i == 15 || i == 23) {
                charY -= fontSize + space;
                charX = startCharX;
            }
        }
    }

    // Desenha o retângulo seletor em volta do caractere selecionado
    private void desenharSeletor() {
        int startCharX = 315 - 16;
        int startCharY = 400 - fontSize + 6;
        int selectorX = startCharX + (fontSize * charCol);
        int selectorY = startCharY - (fontSize * charRow);

        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(selectorX, selectorY, fontSize, fontSize);
        shapeRenderer.end();
    }

    @Override
    public void dispose() {
        font.dispose();
        batch.dispose();
        shapeRenderer.dispose();
    }

}
