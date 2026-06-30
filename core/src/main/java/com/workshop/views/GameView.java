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
import com.workshop.models.gameModels.entities.livings.enemies.forgottenCrossroadEnemies.Crawlid;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.HuskHornhead;
import com.workshop.models.gameModels.entities.livings.enemies.greenPathEnemies.Mossfly;
import com.workshop.models.gameModels.entities.livings.falseKnight.FalseKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.worlds.Room;
import com.workshop.services.MapDataService;
import com.workshop.views.animationManager.EnemyAnimator;
import com.workshop.views.animationManager.FalseKnightAnimator;
import com.workshop.views.animationManager.KnightAnimator;
import com.workshop.views.animationManager.enums.AnimationMetaData;
import com.workshop.views.animationManager.enums.CrawlidAnimationData;
import com.workshop.views.animationManager.enums.HuskHornHeadAnimationData;
import com.workshop.views.animationManager.enums.MossflyAnimationData;

import java.util.HashMap;
import java.util.Map;

public class GameView {

    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;

    private OrthogonalTiledMapRenderer mapRenderer;
    private TiledMap currentActiveMap; // برای تشخیص تغییر اتاق

    private final KnightAnimator knightAnimator;
    private final FalseKnightAnimator falseKnightAnimator;
    private final Map<Enemy, EnemyAnimator> enemyAnimators = new HashMap<>();

    public GameView() {
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);
        falseKnightAnimator = new FalseKnightAnimator();

        knightAnimator = new KnightAnimator();
    }

    public void registerEnemy(Enemy enemy, Map<EnemyState, AnimationMetaData> enemyData) {
        EnemyAnimator animator = new EnemyAnimator(enemyData, 0.1f);
        enemyAnimators.put(enemy, animator);
    }

    // این متد رو داخل GameView اضافه کن
    private void autoRegisterEnemy(Enemy enemy) {
        Map<EnemyState, AnimationMetaData> animData = new HashMap<>();

        if (enemy instanceof Crawlid) {
            animData.put(EnemyState.NORMAL_MOVING, CrawlidAnimationData.NORMAL_MOVING);
            animData.put(EnemyState.MOVING_TOWARD_KNIGHT, CrawlidAnimationData.MOVING_TOWARD_KNIGHT);
            animData.put(EnemyState.ATTACKING, CrawlidAnimationData.ATTACKING);
            animData.put(EnemyState.HIT, CrawlidAnimationData.HIT);

            // هم در حال مرگ و هم جسدِ روی زمین از یک انیمیشن استفاده می‌کنند
            animData.put(EnemyState.DYING, CrawlidAnimationData.DEAD);
            animData.put(EnemyState.DEAD, CrawlidAnimationData.DEAD);
        }
        else if (enemy instanceof HuskHornhead) {
            animData.put(EnemyState.NORMAL_MOVING, HuskHornHeadAnimationData.NORMAL_MOVING);
            animData.put(EnemyState.MOVING_TOWARD_KNIGHT, HuskHornHeadAnimationData.MOVING_TOWARD_KNIGHT);
            animData.put(EnemyState.ATTACKING,HuskHornHeadAnimationData.ATTACKING);
            animData.put(EnemyState.HIT, HuskHornHeadAnimationData.HIT);

            // هم در حال مرگ و هم جسدِ روی زمین از یک انیمیشن استفاده می‌کنند
            animData.put(EnemyState.DYING, HuskHornHeadAnimationData.DEAD);
            animData.put(EnemyState.DEAD, HuskHornHeadAnimationData.DEAD);
        }
        else if (enemy instanceof Mossfly) {
            animData.put(EnemyState.NORMAL_MOVING, MossflyAnimationData.NORMAL_MOVING);
            animData.put(EnemyState.MOVING_TOWARD_KNIGHT, MossflyAnimationData.MOVING_TOWARD_KNIGHT);
            animData.put(EnemyState.ATTACKING,MossflyAnimationData.ATTACKING);
            animData.put(EnemyState.HIT, MossflyAnimationData.HIT);

            // هم در حال مرگ و هم جسدِ روی زمین از یک انیمیشن استفاده می‌کنند
            animData.put(EnemyState.DYING, MossflyAnimationData.DEAD);
            animData.put(EnemyState.DEAD,MossflyAnimationData.DEAD);
        }

        // اگر دیتایی برای این دشمن پیدا شد، اون رو رجیستر کن
        if (!animData.isEmpty()) {
            registerEnemy(enemy, animData);
        }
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

        for (Enemy corpse : room.getGraveyardService().getDeadCorpses()) {
            if (!enemyAnimators.containsKey(corpse)) {
                autoRegisterEnemy(corpse); // ثبت خودکار در صورت نیاز
            }
            if (enemyAnimators.containsKey(corpse)) {
                enemyAnimators.get(corpse).render(batch, corpse, delta);
            }
        }

        // رسم دشمنان زنده
        for (Enemy enemy : room.getActiveEnemies()) {
            // جادوی اصلی اینجاست: اگر انیمیشن نداشت، درجا براش بساز!
            if (!enemyAnimators.containsKey(enemy)) {
                autoRegisterEnemy(enemy);
            }

            if (enemyAnimators.containsKey(enemy)) {
                enemyAnimators.get(enemy).render(batch, enemy, delta);
            }
        }

        FalseKnight boss = room.getFalseKnight();
        if (boss != null) {
            falseKnightAnimator.render(batch, boss, delta);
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

    // 🌟 این متد اضافه شد تا مشکل کوری دوربین و صفحه آبی حل شود
    public void resize(int width, int height) {
        // آپدیت کردن ابعاد دوربین بر اساس سایز جدید پنجره
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        if (mapRenderer != null) mapRenderer.dispose();
        knightAnimator.dispose();
    }
}
