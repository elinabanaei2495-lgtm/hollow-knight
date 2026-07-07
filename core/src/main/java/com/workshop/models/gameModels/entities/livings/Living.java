package com.workshop.models.gameModels.entities.livings;

import com.badlogic.gdx.math.Vector2;
import com.workshop.models.gameModels.entities.Entity;

public abstract class Living extends Entity {
    protected int hp;
    protected final int firstHp;

    public Living(int firstHp, Vector2 position) {
        super(position);
        this.firstHp = firstHp;
        hp=firstHp;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public void decreaseHp(int decreasingHp) {
        this.hp -= decreasingHp;
    }

    public void increaseHp(int increasingHp) {
        this.hp += increasingHp;
    }
}
