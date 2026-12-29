package com.garbagemule.MobArena;

import com.garbagemule.MobArena.framework.Arena;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ScoreboardManagerTest {

    private final Arena arena = mock(Arena.class);
    private final Player spectator = mock(Player.class);
    private final Scoreboard original = mock(Scoreboard.class);
    private final Scoreboard board = mock(Scoreboard.class);
    private final Objective kills = mock(Objective.class);
    private ScoreboardManager scoreboard;

    @Before
    public void setup() {
        org.bukkit.scoreboard.ScoreboardManager manager = mock(org.bukkit.scoreboard.ScoreboardManager.class);
        when(manager.getNewScoreboard()).thenReturn(board);
        when(board.registerNewObjective("kills", "ma-kills", "Kills")).thenReturn(kills);
        when(spectator.getScoreboard()).thenReturn(original, board);
        when(spectator.getName()).thenReturn("Visitor");

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getScoreboardManager).thenReturn(manager);
            scoreboard = new ScoreboardManager(arena);
        }
    }

    @Test
    public void joiningMidGameDoesNotCreateAKillEntry() {
        scoreboard.initialize();
        scoreboard.showTo(spectator);

        verify(spectator).setScoreboard(board);
        verify(kills, never()).getScore(anyString());
    }

    @Test
    public void spectatorGetsOriginalBoardBackAfterMultipleGames() {
        when(arena.getSpectators()).thenReturn(Collections.singleton(spectator));
        scoreboard.initialize();
        verify(spectator).setScoreboard(board);
        verify(kills, never()).getScore(anyString());

        scoreboard.initialize();
        scoreboard.removePlayer(spectator);
        verify(spectator).setScoreboard(original);
    }
}
