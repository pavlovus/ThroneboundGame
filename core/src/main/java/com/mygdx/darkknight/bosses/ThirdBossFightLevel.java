package com.mygdx.darkknight.bosses;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.mygdx.darkknight.Assets;
import com.mygdx.darkknight.Bullet;
import com.mygdx.darkknight.GameMap;
import com.mygdx.darkknight.Hero;

import com.mygdx.darkknight.enemies.Enemy;
import com.mygdx.darkknight.levels.FightLevel;

import java.util.ArrayList;
import java.util.List;

public class ThirdBossFightLevel extends FightLevel {
    private Queen queenBoss;
    private boolean bossSpawned;

    public ThirdBossFightLevel(float x, float y, float width, float height, GameMap gameMap, List<Bullet> bullets, List<Enemy> enemiesToAdd) {
        // Додаємо параметри для метеоритів: кулдаун 5.0f, урон 15
        super(x, y, width, height, 5.0f, 15, Assets.meteorWarningTexture, Assets.meteorExplosionTexture);
        this.totalWaves = 1;
        this.bullets = bullets;
        this.gameMap = gameMap;
        this.enemiesToAdd = enemiesToAdd;
        this.currentWaveEnemies = new ArrayList<>();
        this.bossSpawned = false;
    }

    @Override
    public boolean isBossFight() {
        return true;
    }

    @Override
    protected void spawnEnemies(List<Enemy> globalEnemies) {
        if (!bossSpawned) {
            // Спавн у центрі верхньої половини кімнати
            float halfHeight = roomArea.height / 2;
            float bossX = roomArea.x + roomArea.width / 2 - 48; // Центр по X
            float bossY = roomArea.y + roomArea.height - halfHeight / 2 - 48; // Центр верхньої половини по Y

            queenBoss = new Queen(bossX, bossY, gameMap, roomArea, bullets, currentWaveEnemies, enemiesToAdd);
            queenBoss.setUpdatesPerFrame(2);

            // Додаємо боса до списків
            currentWaveEnemies.add(queenBoss);
            globalEnemies.add(queenBoss);

            bossSpawned = true;
        }
    }

    @Override
    protected Enemy createEnemy(Vector2 pos) {
        return null;
    }

    public boolean isLevelComplete() {
        boolean complete = bossSpawned && queenBoss != null && queenBoss.isDead() && currentWaveEnemies.isEmpty();
        return complete;
    }

    public Queen getBoss() {
        return queenBoss;
    }

    public boolean isBossSpawned() {
        return bossSpawned;
    }
}
