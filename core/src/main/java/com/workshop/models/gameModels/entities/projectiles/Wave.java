package com.workshop.models.gameModels.entities.projectiles;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.livings.enums.Direction;

public class Wave extends Projectile {

    // شتاب ثابت موج (میزان افزایش سرعت در هر ثانیه)
    private final float acceleration;

    public Wave(Vector2 position, Direction direction) {
        // فراخوانی سازنده کلاس پدر (Projectile)
        // سرعت اولیه: ۱۵۰، دمیج: ۲ (برای فاز دوم باس)، مال دشمنه: false، ابعاد هیت‌باکس: ۴۰ در ۵۰
        super(position, (direction == Direction.RIGHT) ? 150f : -150f, // سرعت اولیه متناسب با جهت
            2,
            false,
            200f,
            150f
        );

        // شتاب هم باید در همون جهتی باشه که موج داره حرکت می‌کنه
        this.acceleration = (direction == Direction.RIGHT) ? 300f : -300f;
    }

    @Override
    public void applyMovement(float delta) {
        // ۱. اول تغییرات رو روی سرعت اعمال می‌کنیم (V = V0 + a*t)
        velocity += acceleration * delta;

        // ۲. حالا متد پدر رو صدا می‌زنیم تا این سرعتِ جدید رو روی مکان (position.x) اعمال کنه
        super.applyMovement(delta);
    }
}
