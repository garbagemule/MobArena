package com.garbagemule.MobArena;

import com.garbagemule.MobArena.framework.Arena;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ArenaListenerBucketTest {

    private final Arena arena = mock(Arena.class);
    private final Player player = mock(Player.class);
    private final Block clicked = mock(Block.class);
    private final Block adjacent = mock(Block.class);
    private final MemoryConfiguration settings = new MemoryConfiguration();

    public ArenaListenerBucketTest() {
        when(arena.getSettings()).thenReturn(settings);
        when(arena.inArena(player)).thenReturn(true);
        when(arena.isRunning()).thenReturn(true);
        when(clicked.getRelative(BlockFace.UP)).thenReturn(adjacent);
    }

    @Test
    public void preventsWaterloggingWithoutRemovingTheBlockAbove() {
        when(clicked.getBlockData()).thenReturn(mock(Waterlogged.class));
        PlayerBucketEmptyEvent event = emptyBucket(clicked);

        assertTrue(event.isCancelled());
        verify(arena, never()).addBlock(any());
    }

    @Test
    public void leavesWaterloggedBlocksAloneInUnprotectedArenas() {
        settings.set("protect", false);
        when(clicked.getBlockData()).thenReturn(mock(Waterlogged.class));
        PlayerBucketEmptyEvent event = emptyBucket(clicked);

        assertFalse(event.isCancelled());
        verify(arena, never()).addBlock(any());
    }

    @Test
    public void tracksWaterPlacedNextToWaterloggedStairs() {
        when(clicked.getBlockData()).thenReturn(mock(Waterlogged.class));
        PlayerBucketEmptyEvent event = emptyBucket(adjacent);

        assertFalse(event.isCancelled());
        verify(arena).addBlock(adjacent);
    }

    @Test
    public void ignoresCancelledPlacements() {
        PlayerBucketEmptyEvent event = new PlayerBucketEmptyEvent(
            player, adjacent, clicked, BlockFace.UP, Material.WATER_BUCKET, new ItemStack(Material.BUCKET)
        );
        event.setCancelled(true);
        new ArenaListener(arena, null).onPlayerBucketEmpty(event);

        verify(arena, never()).addBlock(any());
    }

    @Test
    public void cancellingBeforeTheArenaStartsLeavesAdjacentBlocksIntact() {
        when(arena.isRunning()).thenReturn(false);
        PlayerBucketEmptyEvent event = emptyBucket(clicked);

        assertTrue(event.isCancelled());
        verify(adjacent, never()).setType(Material.AIR);
    }

    private PlayerBucketEmptyEvent emptyBucket(Block target) {
        PlayerBucketEmptyEvent event = new PlayerBucketEmptyEvent(
            player, target, clicked, BlockFace.UP, Material.WATER_BUCKET, new ItemStack(Material.BUCKET)
        );
        new ArenaListener(arena, null).onPlayerBucketEmpty(event);
        return event;
    }
}
