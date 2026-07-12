package com.workshop.services;

import com.badlogic.gdx.maps.MapGroupLayer;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapImageLayer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.workshop.models.gameModels.worlds.DoorData;
import com.workshop.models.gameModels.worlds.SolidBlock;
import com.workshop.models.gameModels.worlds.SpawnPointData;

import java.util.HashMap;
import java.util.Map;

public class MapDataService {

    private final Array<SolidBlock> solidBlocks = new Array<>();
    private final Array<SpawnPointData> spawnPoints = new Array<>();
    private final Array<DoorData> exitDoors = new Array<>();
    private Vector2 initialKnightSpawn = null;
    private Rectangle meetZoteZone = null;

    private int[] backgroundLayers;
    private int[] foregroundLayers;
    private int[] mainLayers;
    private final TiledMap tiledMap;

    public MapDataService(TiledMap tiledMap) {
        this.tiledMap = tiledMap;


        Map<String, Vector2> tempDoorPoints = new HashMap<>();

        extractPoints(tiledMap, tempDoorPoints);
        extractZonesAndDoors(tiledMap, tempDoorPoints);

        categorizeGraphicLayers(tiledMap);
    }


    private String getObjectType(MapObject object) {
        if (object.getProperties().containsKey("type")) {
            return object.getProperties().get("type", String.class);
        }
        if (object.getProperties().containsKey("class")) {
            return object.getProperties().get("class", String.class);
        }
        return null;
    }


    private String getObjectName(MapObject object) {
        if (object.getName() != null) {
            return object.getName();
        }
        if (object.getProperties().containsKey("name")) {
            return object.getProperties().get("name", String.class);
        }
        return null;
    }


    private Rectangle getObjectBounds(MapObject object) {
        if (object instanceof RectangleMapObject) {
            return ((RectangleMapObject) object).getRectangle();
        }

        if (object.getProperties().containsKey("x") && object.getProperties().containsKey("y")) {
            float x = object.getProperties().get("x", Float.class);
            float y = object.getProperties().get("y", Float.class);
            float width = object.getProperties().containsKey("width") ?
                object.getProperties().get("width", Float.class) : 0f;
            float height = object.getProperties().containsKey("height") ?
                object.getProperties().get("height", Float.class) : 0f;
            return new Rectangle(x, y, width, height);
        }

        return null;
    }



    private void extractPoints(TiledMap tiledMap, Map<String, Vector2> tempDoorPoints) {
        for (MapLayer layer : tiledMap.getLayers()) {
            for (MapObject object : layer.getObjects()) {
                String type = getObjectType(object);
                if (type == null) continue;

                if ("spawningPoint".equals(type)) {
                    float x = object.getProperties().get("x", Float.class);
                    float y = object.getProperties().get("y", Float.class);

                    String creatureType = object.getProperties().get("creatureToSpawn", String.class);
                    if ("HollowKnight".equals(creatureType)) {
                        initialKnightSpawn = new Vector2(x, y);
                    } else {
                        spawnPoints.add(new SpawnPointData(x, y, creatureType));
                    }
                }
                else if ("doorPoint".equals(type)) {
                    float x = object.getProperties().get("x", Float.class);
                    float y = object.getProperties().get("y", Float.class);

                    String doorName = object.getProperties().get("doorName", String.class);
                    tempDoorPoints.put(doorName, new Vector2(x, y));
                }
            }
        }
    }

    private void extractZonesAndDoors(TiledMap tiledMap, Map<String, Vector2> tempDoorPoints) {
        for (MapLayer layer : tiledMap.getLayers()) {
            for (MapObject object : layer.getObjects()) {
                String type = getObjectType(object);
                if (type == null) continue;

                Rectangle rect = getObjectBounds(object);
                if (rect == null) continue;

                if ("solid".equals(type)) {
                    boolean isDeadly = object.getProperties().containsKey("deadly") ?
                        object.getProperties().get("deadly", Boolean.class) : false;
                    solidBlocks.add(new SolidBlock(rect.x, rect.y, rect.width, rect.height, isDeadly));
                }
                else if ("meetZote".equals(type)) {
                    meetZoteZone = new Rectangle(rect.x, rect.y, rect.width, rect.height);
                }
                else if ("door".equals(type)) {
                    String name = getObjectName(object);

                    String targetRoomId = object.getProperties().containsKey("targetRoomId") ?
                        object.getProperties().get("targetRoomId", String.class) : null;

                    String targetWorldName = object.getProperties().containsKey("targetWorldName") ?
                        object.getProperties().get("targetWorldName", String.class) : null;

                    String targetDoorName = object.getProperties().containsKey("targetDoorName") ?
                        object.getProperties().get("targetDoorName", String.class) : null;

                    Vector2 doorSpawnPoint = tempDoorPoints.get(name);

                    if (doorSpawnPoint == null && targetRoomId != null) {
                        doorSpawnPoint = new Vector2(0, 0);
                    }

                    exitDoors.add(new DoorData(
                        rect.x, rect.y, rect.width, rect.height,
                        name, targetWorldName, targetRoomId, targetDoorName,
                        doorSpawnPoint
                    ));

                }
            }
        }
    }


    private void categorizeGraphicLayers(TiledMap tiledMap) {
        IntArray bgIndices = new IntArray();
        IntArray fgIndices = new IntArray();
        IntArray mainIndices = new IntArray();

        for (int i = 0; i < tiledMap.getLayers().getCount(); i++) {
            MapLayer layer = tiledMap.getLayers().get(i);


            boolean isRenderable = layer instanceof TiledMapTileLayer
                || layer instanceof TiledMapImageLayer
                || layer instanceof MapGroupLayer;
            if (!isRenderable) continue;

            String layerName = layer.getName();

            if (layerName.startsWith("Foreground")) {
                fgIndices.add(i);
            } else if (layerName.startsWith("Main")) {
                mainIndices.add(i);
            } else {

                bgIndices.add(i);
            }
        }

        backgroundLayers = bgIndices.toArray();
        foregroundLayers = fgIndices.toArray();
        mainLayers = mainIndices.toArray();
    }


    public DoorData getDoorByName(String doorName) {
        for (DoorData door : exitDoors) {
            if (door.name != null && door.name.equals(doorName)) {
                return door;
            }
        }
        return null;
    }

    public Array<SolidBlock> getSolidBlocks() { return solidBlocks; }
    public Array<SpawnPointData> getSpawnPoints() { return spawnPoints; }
    public Array<DoorData> getExitDoors() { return exitDoors; }
    public Vector2 getInitialKnightSpawn() { return initialKnightSpawn; }
    public Rectangle getMeetZoteZone() { return meetZoteZone; }

    public int[] getBackgroundLayers() { return backgroundLayers; }
    public int[] getForegroundLayers() { return foregroundLayers; }
    public int[] getMainLayers() { return mainLayers; }
    public TiledMap getTiledMap() { return tiledMap; }
}
