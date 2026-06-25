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
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.services.MapDataService;
import com.workshop.views.animationManager.EnemyAnimator;
import com.workshop.views.animationManager.KnightAnimator;
import com.workshop.views.animationManager.enums.AnimationMetaData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameView {

    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch batch; // اضافه شدن برای رندر انیمیشن‌های بافت‌دار (Texture)
    private final OrthographicCamera camera;
    private final OrthogonalTiledMapRenderer mapRenderer;

    // تزریق انیماتور شوالیه به لایه‌ی ویو
    private final KnightAnimator knightAnimator;

    private final Map<Enemy, EnemyAnimator> enemyAnimators = new HashMap<>();


    public GameView(TiledMap map) {
        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600); // ابعاد دوربین
        mapRenderer = new OrthogonalTiledMapRenderer(map);

        knightAnimator = new KnightAnimator();
    }

    public void registerEnemy(Enemy enemy, Map<EnemyState, AnimationMetaData> enemyData) {

        EnemyAnimator animator = new EnemyAnimator(enemyData, 0.1f);
        enemyAnimators.put(enemy, animator);
    }

    // متد رندر نهایی و منطبق با امضای فراخوانی در GameScreen
    public void render(HollowKnight knight, List<Enemy> enemies, MapDataService mapData, float delta) {

        // ۱. پاکسازی فریم قبلی صفحه نمایش
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // ۲. تنظیم موقعیت نرم (Lerp) دوربین روی شوالیه
        float targetX = knight.getKnightHitBox().x + (knight.getKnightHitBox().width / 2);
        float targetY = knight.getKnightHitBox().y + (knight.getKnightHitBox().height / 2) + 50;
        camera.position.lerp(new Vector3(targetX, targetY, 0), 0.1f);
        camera.update();

        mapRenderer.setView(camera);

        // ۳. رسم لایه پس‌زمینه نقشه Tiled
        mapRenderer.render(mapData.getBackgroundLayers());

        // ۴. رسم شوالیه (به صورت انیمیشن واقعی)
        batch.setProjectionMatrix(camera.combined);

        batch.begin(); // <--- بوم نقاشی رو باز کن

        knightAnimator.render(batch, knight, delta);
// (فردا که EnemyAnimator رو هم ساختی، فقط همون رو اینجا زیر شوالیه اضافه می‌کنی)

        batch.end();

        // ۵. رسم دشمنان (فعلاً به صورت مستطیل‌های رنگی دیباگ تا زمانی که انیماتور آن‌ها آماده شود)
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (Enemy enemy : enemies) {
            shapeRenderer.setColor(getEnemyColor(enemy));
            shapeRenderer.rect(
                enemy.getEnemyHitBox().x,
                enemy.getEnemyHitBox().y,
                enemy.getEnemyHitBox().width,
                enemy.getEnemyHitBox().height
            );
        }
        shapeRenderer.end();

        // ۶. رسم لایه‌های جلویی و پیش‌زمینه مپ روی موجودات
        mapRenderer.render(mapData.getMainLayers());
        mapRenderer.render(mapData.getForegroundLayers());
    }

    // متد کمکی رنگ دیباگ دشمنان
    private Color getEnemyColor(Enemy enemy) {
        if (enemy instanceof Crawlid) return Color.ORANGE;
        if (enemy instanceof HuskHornhead) return Color.RED;
        if (enemy instanceof Mossfly) return Color.GREEN;
        return Color.PURPLE;
    }

    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose(); // آزاد کردن حافظه موتور رندر متون و عکس‌ها
        mapRenderer.dispose();
        knightAnimator.dispose(); // صدا زدن متد دیسپوز پدر برای جلوگیری از نشت حافظه گرافیک
    }
}
