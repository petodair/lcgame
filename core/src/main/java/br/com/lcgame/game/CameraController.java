package br.com.lcgame.game;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;

public class CameraController {
    private OrthographicCamera camera;
    private float mapWidth, mapHeight;
    private float tileSize;

    // Zoom
    private float zoom = 1f;
    private float targetZoom = 1f;
    private final float MIN_ZOOM = 0.5f;
    private final float MAX_ZOOM = 2f;
    private final float ZOOM_SPEED = 3f; // velocidade da transição

    public CameraController(OrthographicCamera camera, float mapWidth, float mapHeight, float tileSize) {
        this.camera = camera;
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.tileSize = tileSize;
    }

    public void updateCameraPosition(Vector2 playerPosition, float delta) {
        // Suaviza o zoom (lerp: linear interpolation)
        zoom += (targetZoom - zoom) * ZOOM_SPEED * delta;
        camera.zoom = zoom;

        camera.position.set(playerPosition, 0);

        // Calcula metade da viewport considerando o zoom
        float halfViewportWidth = camera.viewportWidth * 0.5f * camera.zoom;
        float halfViewportHeight = camera.viewportHeight * 0.5f * camera.zoom;

        // Limita a câmera dentro do mapa
        float minX = halfViewportWidth;
        float maxX = mapWidth - halfViewportWidth;
        float minY = halfViewportHeight;
        float maxY = mapHeight - halfViewportHeight;

        camera.position.x = Math.min(Math.max(camera.position.x, minX), maxX);
        camera.position.y = Math.min(Math.max(camera.position.y, minY), maxY);

        camera.update();
    }

    // Ajusta o zoom alvo
    public void changeZoom(float amount) {
        targetZoom += amount;
        if (targetZoom < MIN_ZOOM) targetZoom = MIN_ZOOM;
        if (targetZoom > MAX_ZOOM) targetZoom = MAX_ZOOM;
    }
    
 // Dentro da classe CameraController
    public void resetZoom() {
        targetZoom = 1f; // volta para o zoom padrão
    }

    public float getZoom() {
        return zoom;
    }
}
