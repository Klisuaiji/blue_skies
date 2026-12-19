package com.kulisaiji.blue_skies.util;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Places the loot containers of Blue Skies structures and attaches their loot tables during world
 * generation.
 */
public class StructureChestUtil {
  private static final Map<String, ChestType> CHEST_TYPE_BY_ID =
      (Map<String, ChestType>)
          Util.make(
              new HashMap(),
              map -> {
                for (ChestType type : ChestType.values()) {
                  map.put(type.getSerializedName(), type);
                }
              });

  /**
   * Places a chest and attaches its loot table.
   *
   * <p>Chunks that are still being generated are {@link
   * net.minecraft.world.level.chunk.ProtoChunk}s, which do not create block entities from block
   * states. Calling {@link RandomizableContainer#setBlockEntityLootTable} there would silently do
   * nothing and leave an empty chest behind, so the container block entity is created and attached
   * manually in that case.
   */
  public static void createChest(
      BlockPos pos,
      ServerLevelAccessor level,
      RandomSource rand,
      Rotation rotation,
      Block block,
      Direction facing,
      ChestType chestType,
      ResourceLocation loot) {
    if (!(block instanceof ChestBlock)) {
      return;
    }

    BlockState state =
        block
            .defaultBlockState()
            .setValue(ChestBlock.FACING, facing)
            .setValue(ChestBlock.TYPE, chestType)
            .rotate(level, pos, rotation);

    placeBlockWithFreshBlockEntity(level, pos, state);
    setLootTable(level, rand, pos, lootKey(loot));
  }

  /**
   * Attaches a loot table to the chest that the structure template already placed, keeping its
   * wood type and rotation. Templates carry dimension-specific chests (starlit, maple, lunar,
   * ...); replacing them with {@link Blocks#CHEST} is what made dungeon loot chests look vanilla.
   *
   * <p>The fallback is only used when a template did not place a chest at {@code pos}.
   */
  public static void attachLootToExistingChest(
      ServerLevelAccessor level,
      RandomSource rand,
      BlockPos pos,
      ResourceLocation loot,
      Block fallbackChest) {
    BlockState state = level.getBlockState(pos);
    if (!(state.getBlock() instanceof ChestBlock) && fallbackChest instanceof ChestBlock) {
      state = fallbackChest.defaultBlockState();
      placeBlockWithFreshBlockEntity(level, pos, state);
    }
    setLootTable(level, rand, pos, lootKey(loot));
  }

  /**
   * Sets the loot table of the container at {@code pos}.
   *
   * <p>While a chunk is generating it is a {@link net.minecraft.world.level.chunk.ProtoChunk},
   * which never instantiates block entities from block states. The container block entity is
   * therefore created and attached to the chunk here, otherwise the chest would stay empty.
   */
  public static void setLootTable(
      ServerLevelAccessor level, RandomSource rand, BlockPos pos, ResourceKey<LootTable> table) {
    BlockEntity blockEntity = level.getBlockEntity(pos);
    if (!(blockEntity instanceof RandomizableContainer)) {
      BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof EntityBlock entityBlock
          && level instanceof WorldGenRegion region) {
        blockEntity = entityBlock.newBlockEntity(pos, state);
        if (blockEntity != null) {
          ChunkAccess chunk = chunkAt(region, pos);
          chunk.setBlockEntity(blockEntity);
        }
      }
    }

    if (blockEntity instanceof RandomizableContainer container) {
      container.setLootTable(table, rand.nextLong());
    } else {
      BlueSkies.LOGGER.warn("Could not attach loot table {} to block at {}", table.location(), pos);
    }
  }

  /**
   * Places a block, dropping any block entity that a structure template left pending at that
   * position.
   *
   * <p>Templates can store a block entity that is replaced by a data marker later on; if that entry
   * is kept, the chunk reports a state/entity mismatch once it is promoted to a full chunk.
   */
  private static void placeBlockWithFreshBlockEntity(
      ServerLevelAccessor level, BlockPos pos, BlockState state) {
    if (level instanceof WorldGenRegion region) {
      ChunkAccess chunk = chunkAt(region, pos);
      chunk.removeBlockEntity(pos);
      chunk.setBlockState(pos, state, false);
      return;
    }

    level.setBlock(pos, state, 3);
  }

  private static ChunkAccess chunkAt(WorldGenRegion region, BlockPos pos) {
    return region.getChunk(
        SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
  }

  public static void createChest(
      BlockPos pos,
      ServerLevelAccessor level,
      RandomSource rand,
      Rotation rotation,
      String blockKey,
      String facingKey,
      String chestTypeKey,
      ResourceLocation loot) {
    createChest(
        pos,
        level,
        rand,
        rotation,
        dimensionChest(ResourceLocation.parse(blockKey)),
        Direction.byName(facingKey),
        getChestType(chestTypeKey),
        loot);
  }

  public static void createChest(
      BlockPos pos,
      ServerLevelAccessor level,
      RandomSource rand,
      Rotation rotation,
      String blockKey,
      String facingKey,
      ResourceLocation loot) {
    createChest(
        pos,
        level,
        rand,
        rotation,
        dimensionChest(ResourceLocation.parse(blockKey)),
        Direction.byName(facingKey),
        ChestType.SINGLE,
        loot);
  }

  /**
   * Places a chest whose block state is already built (facing/type set) and attaches its loot table.
   * The state is rotated with the structure piece before placement.
   */
  public static void createChest(
      BlockPos pos,
      ServerLevelAccessor level,
      RandomSource rand,
      Rotation rotation,
      BlockState state,
      ResourceLocation loot) {
    placeBlockWithFreshBlockEntity(level, pos, state.rotate(level, pos, rotation));
    setLootTable(level, rand, pos, lootKey(loot));
  }

  /** Old templates sometimes mark a plain vanilla chest; use a Blue Skies wood chest instead. */
  private static Block dimensionChest(ResourceLocation id) {
    Block block = BuiltInRegistries.BLOCK.get(id);
    return block == Blocks.CHEST ? SkiesBlocks.starlit_chest : block;
  }

  public static ResourceKey<LootTable> lootKey(ResourceLocation loot) {
    return ResourceKey.create(Registries.LOOT_TABLE, loot);
  }

  public static ChestType getChestType(String name) {
    return CHEST_TYPE_BY_ID.getOrDefault(name, ChestType.SINGLE);
  }
}
