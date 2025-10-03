package br.com.lcgame.game;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import br.com.lcgame.collision.CollisionManager;
import br.com.lcgame.debug.DebugRenderer;
import br.com.lcgame.enemy.Enemy;
import br.com.lcgame.entity.Player;
import br.com.lcgame.entity.PlayerM;
import br.com.lcgame.entity.PlayerW;
import br.com.lcgame.entity.Projectile;
import br.com.lcgame.loader.MapLoader;
import br.com.lcgame.world.WorldEntitySpawner;

public class GameScreen extends ScreenAdapter {

	// Constantes visuais
    public static final int V_WIDTH = 400;
    public static final int V_HEIGHT = 300;
    public static final int SCALE = 3;
    private static final float UNIT_SCALE = SCALE;
    public static final int TILE_SIZE = 16;

    // Renderização
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;

    // Câmera
    private CameraController cameraController;
    
    // Mundo
    private OrthographicCamera worldCamera;
    public Viewport worldViewport;

    // UI/HUD
    private OrthographicCamera uiCamera;
    public Viewport uiViewport;
    private UI ui;
    private boolean debugMode = false;

    // Mundo
    private TiledMap map;
    private OrthogonalTiledMapRenderer renderer;
    private float mapWidthInPixels, mapHeightInPixels;
    private List<Rectangle> walls;

    // Entidades
    private Player player;
    public List<Enemy> enemies = new ArrayList<>();

    // Dependências
    private final String selectedChar;

    // Auxiliares
    private CombatManager combatManager;
    private DebugRenderer debugRenderer;

	// Construtor da tela
	public GameScreen(String playerName, String selectedChar) {
		super();
		this.selectedChar = selectedChar;
	}

	// Chamado quando a tela é exibida pela primeira vez
	@Override
	public void show() {
		carregarMapa();
		inicializarCamera();
		carregarObjetosColisao();

		batch = new SpriteBatch();
		ui = new UI(this);
		shapeRenderer = new ShapeRenderer();
		combatManager = new CombatManager(this);
		debugRenderer = new DebugRenderer();

		cameraController = new CameraController(worldCamera, mapWidthInPixels, mapHeightInPixels, TILE_SIZE * UNIT_SCALE);

		// Spawner de entidades do mundo (inimigos, NPCs, etc.)
		WorldEntitySpawner spawner = new WorldEntitySpawner(this);
		spawner.spawnAll();
	}

	/** Carrega o mapa Tiled e inicializa player, inimigos e colisões */
	private void carregarMapa() {
		MapLoader mapLoader = new MapLoader("maps/azulia.tmx", UNIT_SCALE);
		map = mapLoader.getMap();
		renderer = new OrthogonalTiledMapRenderer(map, UNIT_SCALE);

		// guarda tamanho do mapa
		mapWidthInPixels = mapLoader.getMapWidthInPixels();
		mapHeightInPixels = mapLoader.getMapHeightInPixels();
		walls = mapLoader.getWalls();

		// instancia o player conforme escolha do jogador
		player = selectedChar.equals("Homem") ? new PlayerM(this) : new PlayerW(this);
		player.position.set(mapLoader.getPlayerSpawn().x, mapLoader.getPlayerSpawn().y);
	}

	/** Configura câmera e viewport (para manter proporção da tela) */
	private void inicializarCamera() {
		// Mundo (segue o player, zoom etc.)
	    worldCamera = new OrthographicCamera();
	    worldViewport = new FitViewport(V_WIDTH, V_HEIGHT, worldCamera);
	    worldViewport.apply();

	    // UI (fixa na tela, sem zoom)
	    uiCamera = new OrthographicCamera();
	    uiViewport = new FitViewport(V_WIDTH, V_HEIGHT, uiCamera);
	    uiViewport.apply();
	}

	/** Lê objetos da camada "Collision" do mapa e cria hitboxes */
	private void carregarObjetosColisao() {
		walls = CollisionManager.loadCollisionObjects(map.getLayers().get("Collision").getObjects(), SCALE);
	}

	// Verifica se uma área testada colide com alguma parede
	public boolean checkCollisionAt(Rectangle testArea) {
		for (Rectangle wall : walls) {
			if (wall.overlaps(testArea))
				return true;
		}
		return false;
	}

	// Loop de renderização principal
	@Override
	public void render(float delta) {

		// Limpa tela (fundo preto)
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		// Atualiza lógica
		update(delta);

		// Atualiza inimigos
		for (Enemy enemy : enemies) {
			enemy.update(delta);
		}

		// Renderiza mapa e entidades
		renderMapa();
		renderEntidades();

		// Renderiza debug (colisões, hitboxes)
		if(debugMode) {
			debugRenderer.renderCollision(this, worldCamera, batch);
			debugRenderer.renderDebug(this, uiCamera, batch);
		} else {
			ui.render(uiCamera, batch, delta);
		}
	}

	/** Atualiza player e posição da câmera */
	private void update(float delta) {
		player.update(delta);

		combatManager.update(delta);
		
		if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
		    debugMode = !debugMode;
		}

		// Controla zoom alvo
		if (Gdx.input.isKeyPressed(Input.Keys.Q)) {
			cameraController.changeZoom(0.02f);
		}
		if (Gdx.input.isKeyPressed(Input.Keys.E)) {
			cameraController.changeZoom(-0.02f);
		}

		// Reset do zoom (volta para 1.0 suavemente)
		if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
			cameraController.resetZoom();
		}

		cameraController.updateCameraPosition(player.getCenter(),delta);
	}

	/** Adiciona projéteis na cena (ainda não implementado) */
	public void addProjectile(Projectile p) {
		// lógica para adicionar projéteis no jogo
	}

	/** Desenha o mapa */
	private void renderMapa() {
		worldViewport.apply();
		renderer.setView(worldCamera);
		renderer.render();
	}

	/** Desenha entidades (player, inimigos, debug de colisão com texto) */
	private void renderEntidades() {
		batch.setProjectionMatrix(worldCamera.combined);
		batch.begin();

		player.draw(batch);

		for (Enemy enemy : enemies) {
			enemy.draw(batch);
		}

		batch.end();
	}

	/** Ajusta viewport em caso de resize da tela */
	@Override
	public void resize(int width, int height) {
		worldViewport.update(width, height);
	    uiViewport.update(width, height);
	}
	
	public TiledMap getMap() {
		return map;
	}

	public List<Rectangle> getWalls(){
		return this.walls;
	}
	
	public OrthographicCamera getCamera() {
		return this.worldCamera;
	}

	public Player getPlayer() {
		return player;
	}

	// Libera recursos quando a tela não for mais usada
	@Override
	public void dispose() {
		batch.dispose();
		player.dispose();
		map.dispose();
		renderer.dispose();
		debugRenderer.dispose();
		shapeRenderer.dispose();
	}
}
