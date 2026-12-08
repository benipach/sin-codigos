package com.sincodigos.mapa;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;

// Carga el mapa hecho en Tiled (.tmx), lo dibuja y responde preguntas sobre él:
// ¿este rectángulo choca con una pared? ¿dónde están los objetos de cada capa?
// Convención del mapa: la capa de tiles "paredes" es sólida; las capas de objetos
// "inicio", "enemigos", "puertas", "armas", "spawns", "accesos" y "misiones" dicen
// dónde va cada cosa.
public class Mapa {
    private static final String CAPA_PAREDES = "paredes";

    private final TiledMap mapaTiled;
    private final OrthogonalTiledMapRenderer renderizador;
    private final TiledMapTileLayer capaParedes;
    private final int anchoEnTiles;
    private final int altoEnTiles;
    private final int tamanioTile;

    public Mapa(String rutaMapa, SpriteBatch batch) {

        // Filtro Nearest para que el pixel art no se vea borroso al escalar.
        TmxMapLoader.Parameters parametros = new TmxMapLoader.Parameters();
        parametros.generateMipMaps = false;
        parametros.textureMinFilter = Texture.TextureFilter.Nearest;
        parametros.textureMagFilter = Texture.TextureFilter.Nearest;

        mapaTiled = new TmxMapLoader().load(rutaMapa, parametros);
        renderizador = new OrthogonalTiledMapRenderer(mapaTiled, batch);
        capaParedes = (TiledMapTileLayer) mapaTiled.getLayers().get(CAPA_PAREDES);

        anchoEnTiles = capaParedes.getWidth();
        altoEnTiles = capaParedes.getHeight();
        tamanioTile = (int) capaParedes.getTileWidth();
    }

    public void dibujar(OrthographicCamera camara) {
        renderizador.setView(camara);
        renderizador.render();
    }

    // Revisa todos los tiles que toca el rectángulo. Fuera del mapa cuenta como pared.
    public boolean colisionaConParedes(Rectangle limites) {

        int tileInicialX = (int) Math.floor(limites.x / tamanioTile);
        int tileFinalX = (int) Math.floor((limites.x + limites.width - 0.01f) / tamanioTile);
        int tileInicialY = (int) Math.floor(limites.y / tamanioTile);
        int tileFinalY = (int) Math.floor((limites.y + limites.height - 0.01f) / tamanioTile);

        for (int tileX = tileInicialX; tileX <= tileFinalX; tileX++) {
            for (int tileY = tileInicialY; tileY <= tileFinalY; tileY++) {
                if (tileX < 0 || tileY < 0 || tileX >= anchoEnTiles || tileY >= altoEnTiles) {
                    return true;
                }
                if (capaParedes.getCell(tileX, tileY) != null) {
                    return true;
                }
            }
        }
        return false;
    }

    // Devuelve los rectángulos dibujados en una capa de objetos de Tiled.
    public List<Rectangle> getRectangulos(String nombreCapa) {

        List<Rectangle> rectangulos = new ArrayList<>();
        MapLayer capa = mapaTiled.getLayers().get(nombreCapa);
        if (capa == null) {
            return rectangulos;
        }

        for (RectangleMapObject objeto : capa.getObjects().getByType(RectangleMapObject.class)) {
            rectangulos.add(objeto.getRectangle());
        }
        return rectangulos;
    }

    // Igual que getRectangulos, pero devuelve el objeto entero para poder leer su nombre.
    public List<RectangleMapObject> getObjetos(String nombreCapa) {

        List<RectangleMapObject> objetos = new ArrayList<>();
        MapLayer capa = mapaTiled.getLayers().get(nombreCapa);
        if (capa == null) {
            return objetos;
        }

        for (RectangleMapObject objeto : capa.getObjects().getByType(RectangleMapObject.class)) {
            objetos.add(objeto);
        }
        return objetos;
    }

    public float getAnchoEnPixeles() {
        return anchoEnTiles * tamanioTile;
    }

    public float getAltoEnPixeles() {
        return altoEnTiles * tamanioTile;
    }

    public void dispose() {
        renderizador.dispose();
        mapaTiled.dispose();
    }
}
