package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector3;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.services.MapDataService;
import com.workshop.views.animationManager.EnemyAnimator;
import com.workshop.views.animationManager.KnightAnimator;
import com.workshop.views.animationManager.enums.AnimationMetaData;

import java.util.HashMap;
import java.util.Map;

public class GameView {

    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    private OrthogonalTiledMapRenderer mapRenderer;
    private TiledMap currentActiveMap; // برای تشخیص تغییر اتاق

    private final KnightAnimator knightAnimator;
    private final Map<Enemy, EnemyAnimator> enemyAnimators = new HashMap<>();

    public GameView() {
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);

        knightAnimator = new KnightAnimator();
    }

    public void registerEnemy(Enemy enemy, Map<EnemyState, AnimationMetaData> enemyData) {
        EnemyAnimator animator = new EnemyAnimator(enemyData, 0.1f);
        enemyAnimators.put(enemy, animator);
    }

    public void render(HollowKnight knight, Room room, float delta) {

        MapDataService mapData = room.getMapDataService();
        TiledMap roomMap = mapData.getTiledMap(); // باید این Getter رو به سرویس اضافه کنی

        // ۱. بررسی تغییر اتاق (جابه‌جایی بین درها)
        if (this.currentActiveMap != roomMap) {
            this.currentActiveMap = roomMap;

            if (mapRenderer == null) {
                mapRenderer = new OrthogonalTiledMapRenderer(currentActiveMap);
            } else {
                // اگر رندر از قبل وجود داره، فقط مپش رو عوض می‌کنیم (بهینه‌سازی عالی برای RAM)
                mapRenderer.setMap(currentActiveMap);
            }
        }

        // ۲. پاکسازی صفحه
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // ۳. تنظیم دوربین روی شوالیه
        float targetX = knight.getKnightHitBox().x + (knight.getKnightHitBox().width / 2);
        float targetY = knight.getKnightHitBox().y + (knight.getKnightHitBox().height / 2) + 50;
        camera.position.lerp(new Vector3(targetX, targetY, 0), 0.1f);
        camera.update();

        mapRenderer.setView(camera);

        // ۴. رسم پس‌زمینه
        mapRenderer.render(mapData.getBackgroundLayers());

        // ۵. رسم انیمیشن‌ها (شوالیه + زنده‌ها + مرده‌ها)
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // رسم جنازه‌ها (اول رسم میشن تا بیفتن زیر پای بقیه)
        for (Enemy corpse : room.getGraveyardService().getDeadCorpses()) {
            if (enemyAnimators.containsKey(corpse)) {
                enemyAnimators.get(corpse).render(batch, corpse, delta);
            }
        }

        // رسم دشمنان زنده
        for (Enemy enemy : room.getActiveEnemies()) {
            if (enemyAnimators.containsKey(enemy)) {
                enemyAnimators.get(enemy).render(batch, enemy, delta);
            } else {
                // دیباگ: اگر دشمنی رجیستر نشده بود، یه مستطیل قرمز بکش
                // (چون الان داخل begin بچ هستیم، بهتره بعد از batch.end مستطیل‌ها رو بکشیم)
            }
        }

        // رسم شوالیه (روی همه قرار می‌گیره)
        knightAnimator.render(batch, knight, delta);

        batch.end();

        // ۶. رسم مستطیل‌های دیباگ برای دشمنانی که انیمیشن ندارند
        drawDebugShapes(room);

        // ۷. رسم پیش‌زمینه (درخت‌ها و موانعی که جلوی شوالیه هستند)
        mapRenderer.render(mapData.getMainLayers());
        mapRenderer.render(mapData.getForegroundLayers());
    }

    private void drawDebugShapes(Room room) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        for (Enemy enemy : room.getActiveEnemies()) {
            if (!enemyAnimators.containsKey(enemy)) {
                shapeRenderer.setColor(Color.RED);
                shapeRenderer.rect(enemy.getEnemyHitBox().x, enemy.getEnemyHitBox().y,
                    enemy.getEnemyHitBox().width, enemy.getEnemyHitBox().height);
            }
        }

        shapeRenderer.end();
    }

    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        if (mapRenderer != null) mapRenderer.dispose();
        knightAnimator.dispose();
    }
}
