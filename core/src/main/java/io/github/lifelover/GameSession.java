package io.github.lifelover;

import com.badlogic.gdx.utils.TimeUtils;

import java.util.ArrayList;

import io.github.lifelover.GameSettings;
import io.github.lifelover.GameState;
import io.github.lifelover.MemoryManager;

public class GameSession {
    long nextTrashSpawnTime;
    long sessionStartTime;
    long pauseStartTime;

    private int score;
    int destructedTrashNumber;

    public GameState state = GameState.PLAYING;

    public GameSession() {
    }

    public void startGame() {
        sessionStartTime = TimeUtils.millis();
        nextTrashSpawnTime = sessionStartTime + (long) (GameSettings.STARTING_TRASH_APPEARANCE_COOL_DOWN
            * getTrashPeriodCoolDown());
    }

    public void pauseGame() {
        state = GameState.PAUSED;
        pauseStartTime = TimeUtils.millis();
    }

    public void resumeGame() {
        state = GameState.PLAYING;
        sessionStartTime += TimeUtils.millis() - pauseStartTime;
    }

    public void destructionRegistration() {
        destructedTrashNumber += 1;
        score += 100; // очки начисляются только за взрыв мусора
    }

    public int getScore() {
        return score;
    }

    public boolean shouldSpawnTrash() {
        if (nextTrashSpawnTime <= TimeUtils.millis()) {
            nextTrashSpawnTime = TimeUtils.millis() + (long) (GameSettings.STARTING_TRASH_APPEARANCE_COOL_DOWN
                * getTrashPeriodCoolDown());
            return true;
        }
        return false;
    }

    private float getTrashPeriodCoolDown() {
        return (float) Math.exp(-0.001 * (TimeUtils.millis() - sessionStartTime + 1) / 1000);
    }

    public void resetScore() {
        score = 0;
        destructedTrashNumber = 0;
    }

    public void endGame() {
        state = GameState.END; // обновлять счёт больше не нужно — он уже посчитан взрывами
        ArrayList<Integer> recordsTable = MemoryManager.loadRecordsTable();
        if (recordsTable == null) {
            recordsTable = new ArrayList<>();
        }
        int foundIdx = 0;
        for (; foundIdx < recordsTable.size(); foundIdx++) {
            if (recordsTable.get(foundIdx) < getScore()) break;
        }
        recordsTable.add(foundIdx, getScore());
        MemoryManager.saveTableOfRecords(recordsTable);
    }
}

