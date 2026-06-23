package com.workshop.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector3;
import com.workshop.models.gameModels.Game;
import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.forgottenCrossroadEnemies.Crawlid;
import com.workshop.models.gameModels.entities.livings.enemies.generalEnemies.HuskHornhead;
import com.workshop.models.gameModels.entities.livings.enemies.greenPathEnemies.Mossfly;
import com.workshop.models.gameModels.entities.livings.mainKnight.HollowKnight;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.MovementState;

public class GameView {

    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private OrthogonalTiledMapRenderer mapRenderer; // رندر کننده نقشه Tiled

    public GameView(TiledMap map) {
        shapeRenderer = new ShapeRenderer();
        camera = new OrthographicCamera();
        // سایز دوربین رو با توجه به ابعاد مپ و بازیت تنظیم کن
        camera.setToOrtho(false, 800, 600);

        // ساخت رندر کننده مپ
        mapRenderer = new OrthogonalTiledMapRenderer(map);
    }

    public void render(Game game) {

        // ۱. پاکسازی صفحه
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // ۲. به‌روزرسانی دوربین
        HollowKnight knight = game.getHollowKnight();

        // تنظیم موقعیت دوربین روی شوالیه با آفست (اگه میخوای پایین صفحه باشه، Y رو کمتر کن)
        // مثلا اگه میخوای شوالیه کمی پایین‌تر از مرکز دوربین باشه:
        float targetX = knight.getKnightHitBox().x + (knight.getKnightHitBox().width / 2);
        float targetY = knight.getKnightHitBox().y + (knight.getKnightHitBox().height / 2) + 50;

        camera.position.lerp(new Vector3(targetX, targetY, 0), 0.1f); // lerp باعث میشه دوربین نرم حرکت کنه
        camera.update();

        mapRenderer.setView(camera);
        mapRenderer.setView(camera);

        // ۳. دسترسی به سرویس نقشه (برای کدنویسی تمیزتر)
        var mapData = game.getCurrRoom().getMapDataService();

        // ۴. رسم لایه پس‌زمینه (Background)
        mapRenderer.render(mapData.getBackgroundLayers());

        // ۵. رسم موجودات (شوالیه و دشمنان)
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // رسم شوالیه
        shapeRenderer.setColor(getKnightDebugColor(knight));
        shapeRenderer.rect(
            knight.getKnightHitBox().x,
            knight.getKnightHitBox().y,
            knight.getKnightHitBox().width,
            knight.getKnightHitBox().height
        );

        // رسم دشمنان
        if (game.getCurrRoom() != null) {
            for (Enemy enemy : game.getCurrRoom().getEnemies()) {
                shapeRenderer.setColor(getEnemyColor(enemy));
                shapeRenderer.rect(
                    enemy.getEnemyHitBox().x,
                    enemy.getEnemyHitBox().y,
                    enemy.getEnemyHitBox().width,
                    enemy.getEnemyHitBox().height
                );
            }
        }
        shapeRenderer.end();

        // ۶. رسم لایه‌های اصلی (Main) - این لایه‌ها روی شوالیه قرار می‌گیرند
        mapRenderer.render(mapData.getMainLayers());

        // ۷. رسم پیش‌زمینه (Foreground) - این لایه‌ها بالاترین لایه‌ها هستند
        mapRenderer.render(mapData.getForegroundLayers());
    }

    // متد کمکی برای رنگ دشمنان (برای تمیزی بیشتر)
    private Color getEnemyColor(Enemy enemy) {
        if (enemy instanceof Crawlid) return Color.ORANGE;
        if (enemy instanceof HuskHornhead) return Color.RED;
        if (enemy instanceof Mossfly) return Color.GREEN;
        return Color.PURPLE;
    }

    /**
     * تغییر رنگ شوالیه بر اساس ماشین وضعیت (State Machine)
     */
    private Color getKnightDebugColor(HollowKnight knight) {
        // اولویت با اکشن‌هاست (مثلا اگر داره دش میکنه مهمتر از پریدنه)
        if (knight.getActionState() == ActionState.DASH) {
            return Color.YELLOW; // زمان دش زرد میشه
        }
        if (knight.getActionState() == ActionState.ATTACK) {
            return Color.WHITE; // زمان حمله سفید میشه
        }
        if (knight.getActionState() == ActionState.HIT) {
            return Color.RED; // موقع دمیج خوردن قرمز میشه
        }
        if (knight.getActionState() == ActionState.DEAD) {
            return Color.BLACK; // وقتی مرد سیاه میشه
        }

        // اگر اکشن خاصی نداشت، رنگ رو بر اساس حرکتش میدیم
        switch (knight.getMovementState()) {
            case JUMP:
            case DOUBLE_JUMP:
                return Color.MAGENTA; // موقع پرش صورتی میشه
            case FALL:
                return Color.BLUE; // موقع افتادن آبی تیره میشه
            case WALK:
            case RUN:
                return Color.CYAN; // موقع راه رفتن آبی فیروزه‌ای میشه
            case IDLE:
            default:
                return Color.GRAY; // در حالت ایستاده خاکستری میشه
        }
    }

    public void dispose() {
        shapeRenderer.dispose();
        mapRenderer.dispose();
    }
}
