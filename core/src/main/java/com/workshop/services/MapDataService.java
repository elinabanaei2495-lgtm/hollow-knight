package com.workshop.services;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.workshop.models.gameModels.worlds.SolidBlock;
import com.workshop.models.gameModels.worlds.SpawnPointData;

public class MapDataService {

    private final Array<SolidBlock> solidBlocks;
    private int[] backgroundLayers;
    private int[] foregroundLayers;
    private int[] mainLayers;
    private final Array<SpawnPointData> spawnPoints; // اضافه شد
    // ... بقیه متغیرها ...

    public MapDataService(TiledMap tiledMap) {
        this.solidBlocks = new Array<>();
        this.spawnPoints = new Array<>(); // اضافه شد
        extractSolidBlocks(tiledMap);
        extractSpawnPoints(tiledMap); // اضافه شد
        categorizeGraphicLayers(tiledMap);
    }

    private void extractSpawnPoints(TiledMap tiledMap) {
        // فرض می‌کنیم نقطه‌ها رو تو لایه‌ای به اسم "Spawns" یا همون "Objects" ساختی
        // اسم لایه رو با توجه به مپ خودت تنظیم کن
        MapLayer layer = tiledMap.getLayers().get("Objects");
        if (layer == null) return;

        for (MapObject object : layer.getObjects()) {
            // چک می‌کنیم آیا این آبجکت اون متغیر اختصاصی تو رو داره یا نه
            if (object.getProperties().containsKey("creatureToSpawn")) {
                String creatureType = object.getProperties().get("creatureToSpawn", String.class);

                // گرفتن مختصات X و Y آبجکت نقطه
                float x = object.getProperties().get("x", Float.class);
                float y = object.getProperties().get("y", Float.class);

                spawnPoints.add(new SpawnPointData(x, y, creatureType));
            }
        }
    }

    // Getter برای نقاط اسپاون
    public Array<SpawnPointData> getSpawnPoints() {
        return spawnPoints;
    }

    // به جای دریافت String مسیر فایل، خود نقشه لود شده را دریافت می‌کند

    private void extractSolidBlocks(TiledMap tiledMap) {
        MapLayer layer = tiledMap.getLayers().get("Objects");
        if (layer == null) return;

        for (MapObject object : layer.getObjects()) {
            if (object instanceof RectangleMapObject) {
                Rectangle rect = ((RectangleMapObject) object).getRectangle();

                boolean isDeadly = false;
                if (object.getProperties().containsKey("deadly")) {
                    isDeadly = object.getProperties().get("deadly", Boolean.class);
                }

                solidBlocks.add(new SolidBlock(rect.x, rect.y, rect.width, rect.height, isDeadly));
            }
        }
    }

    private void categorizeGraphicLayers(TiledMap tiledMap) {
        IntArray bgIndices = new IntArray();
        IntArray fgIndices = new IntArray();
        IntArray mainIndices = new IntArray();

        for (int i = 0; i < tiledMap.getLayers().getCount(); i++) {
            String layerName = tiledMap.getLayers().get(i).getName();

            if (layerName.equals("Objects")) continue;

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
            mainLayers=mainIndices.toArray();
    }

        // --- Getter ها ---
        public Array<SolidBlock> getSolidBlocks () {
            return solidBlocks;
        }

        public int[] getBackgroundLayers () {
            return backgroundLayers;
        }

        public int[] getForegroundLayers () {
            return foregroundLayers;
        }

    public int[] getMainLayers() {
        return mainLayers;
    }

}

