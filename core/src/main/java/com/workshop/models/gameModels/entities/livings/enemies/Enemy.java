package com.workshop.models.gameModels.entities.livings.enemies;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.workshop.models.enums.EventType;
import com.workshop.models.gameModels.entities.Moveable;
import com.workshop.models.gameModels.entities.livings.CombatLiving;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.services.eventManagers.EventManager;

public abstract class Enemy extends CombatLiving implements Moveable {

    protected EnemyState state = EnemyState.NORMAL_MOVING;
    protected Vector2 velocity = new Vector2();
    protected Rectangle enemyHitBox;

    protected float dyingTimer = 0f;
    protected float dyingDuration = 0.5f;

    // حذف وابستگی به Room در کانستراکتور (معماری تمیزتر)
    public Enemy(int firstHp, Vector2 position) {
        super(firstHp, position);
        // یک سایز پیش‌فرض. هر کلاس فرزند (مثل Crawlid) می‌تواند در سازنده‌اش این سایز را تغییر دهد
        this.enemyHitBox = new Rectangle(position.x, position.y, 150, 70);
    }

    @Override
    public void attack() {
        if (state == EnemyState.HIT || state == EnemyState.DEAD || state == EnemyState.DYING) {
            return;
        }
        state = EnemyState.ATTACKING;
        attackTimer = 0.4f;

        if (velocity.x != 0) {
            velocity.x = -Math.signum(velocity.x) * 100f;
        }
    }

    @Override
    public void updateAttack(float delta) {
        if (state != EnemyState.ATTACKING) return;
        attackTimer -= delta;
        if (attackTimer <= 0f) {
            state = EnemyState.NORMAL_MOVING;
        }
    }

    @Override
    public void takeDamage(int damage) {
        // اگر در حال مرگ هست، دیگه دمیج جدید نخوره
        if (state == EnemyState.HIT || state == EnemyState.DEAD || state == EnemyState.DYING) return;

        startHitFlash(); // شروع چشمک زدن اسپرایت بعد از ضربه خوردن
        decreaseHp(damage);
        EventManager.getInstance().notify(EventType.TAKE_DAMAGE, null);

        if (getHp() <= 0) {
            startDying(); // آغاز فرآیند مرگ به جای مرگِ درجا
            return;
        }

        state = EnemyState.HIT;
        hitTimer = 0.4f;
        hasHitted();
    }

    // متد جدید و سراسری برای شروع مرگ
    protected void startDying() {
        state = EnemyState.DYING;
        velocity.set(0, 0); // توقف کامل حرکت
        dyingTimer = dyingDuration;
    }

    @Override
    protected void updateHit(float delta) {
        if (state != EnemyState.HIT) return;
        hitTimer -= delta;
        if (hitTimer <= 0f) {
            state = EnemyState.NORMAL_MOVING;
        }
    }

    // این متد نهایی (final) است تا منطقِ اصلی آپدیت در کل دشمنان یکپارچه بماند
    public void update(float delta) {
        if (state == EnemyState.DEAD) return;

        // اگر در حال مرگ است، فقط تایمرِ مرگ را آپدیت کن و از متد خارج شو
        if (state == EnemyState.DYING) {
            updateDying(delta);
            return;
        }

        // این دو خط فقط زمانی اجرا میشن که دشمن زنده باشه و در حال مرگ نباشه
        enemyAI(delta);
        updateCombat(delta);

        // 🌟 اصلاح بسیار مهم:
        // فقط مختصات آپدیت می‌شود تا عرض و ارتفاعی که در فرزندان تنظیم کردیم دست‌نخورده بماند
        enemyHitBox.setPosition(position.x, position.y);
    }

    // متد جدید برای هندل کردن زمان مرگ
    protected void updateDying(float delta) {
        updateHitFlash(delta); // چشمک زدن در لحظه مرگ هم ادامه پیدا می‌کند
        dyingTimer -= delta;
        if (dyingTimer <= 0f) {
            state = EnemyState.DEAD; // مرگ قطعی! حالا GraveyardService جنازه رو جمع می‌کنه
        }
    }

    @Override
    public void hasHitted() {
        //go back
    }

    public void collideWithKnight(Vector2 knightPosition) {
        // دشمنِ در حال مرگ نباید به شوالیه دمیج بزنه!
        if (state == EnemyState.HIT || state == EnemyState.DEAD || state == EnemyState.ATTACKING || state == EnemyState.DYING) {
            return;
        }
        state = EnemyState.ATTACKING;
        attackTimer = 0.4f;
    }

    public boolean isFacingRight(){
        return velocity.x >= 0;
    }

    protected abstract void normalMoving();
    protected abstract void enemyAI(float delta);
    protected abstract void beforeAttacking();

    public Rectangle getEnemyHitBox() { return enemyHitBox; }
    public Vector2 getVelocity() { return velocity; }
    public EnemyState getState() { return state; }

    // متد reAlive برای زنده شدن مجدد در سرویس قبرستان
    public void reAlive(){
        this.hp = firstHp;
        this.state = EnemyState.NORMAL_MOVING;
        this.dyingTimer = 0f;
    }
}
