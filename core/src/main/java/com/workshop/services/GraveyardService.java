package com.workshop.services;

import com.workshop.models.gameModels.entities.livings.enemies.Enemy;
import com.workshop.models.gameModels.entities.livings.enemies.enums.EnemyState;
import com.workshop.models.gameModels.entities.livings.mainKnight.enums.ActionState;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GraveyardService {

    private final List<Enemy> deadCorpses;

    public GraveyardService() {
        this.deadCorpses = new ArrayList<>();
    }

    public void collectCorpses(List<Enemy> roomActiveEnemies) {

        Iterator<Enemy> iterator = roomActiveEnemies.iterator();

        while (iterator.hasNext()) {
            Enemy enemy = iterator.next();

            if (enemy.getState() == EnemyState.DEAD) {
                deadCorpses.add(enemy);
                iterator.remove();
            }
        }

    }

    public void respawnAll(List<Enemy> roomActiveEnemies) {
        for (Enemy corpse : deadCorpses) {
            corpse.reAlive();
            roomActiveEnemies.add(corpse);
        }
        deadCorpses.clear();
    }

    public List<Enemy> getDeadCorpses() {
        return deadCorpses;
    }
}
