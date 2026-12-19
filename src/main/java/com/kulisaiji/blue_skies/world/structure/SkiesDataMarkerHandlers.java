package com.kulisaiji.blue_skies.world.structure;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.data.providers.SkiesLootProv;
import com.kulisaiji.blue_skies.entities.passive.ShadeMonitorEntity;
import com.kulisaiji.blue_skies.entities.villager.GatekeeperEntity;
import com.kulisaiji.blue_skies.registries.SkiesBlocks;
import com.kulisaiji.blue_skies.registries.SkiesEntityTypes;
import com.kulisaiji.blue_skies.registries.SkiesVillagers;
import com.kulisaiji.blue_skies.util.StructureChestUtil;
import com.kulisaiji.blue_skies.world.general_features.structures.GatekeeperHouses;
import com.kulisaiji.blue_skies.world.general_features.structures.GatekeeperPortalBuilder;
import com.kulisaiji.blue_skies.world.general_features.structures.villages.SkiesVillageBiomes;
import com.kulisaiji.blue_skies.world.general_features.structures.villages.SkiesVillageProfessions;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Data marker handlers for the vanilla jigsaw structures (gatekeeper houses, frozen bunker and
 * villages).
 *
 * <p>Vanilla {@code minecraft:jigsaw} creates plain {@code PoolElementStructurePiece}s, so these
 * handlers run from {@link SkiesDataPoolElement} after the template has been placed. The handler is
 * chosen from the template path ({@code gatekeeper/…}, {@code bunker/…}, {@code village/…}).
 */
public final class SkiesDataMarkerHandlers {
  private static final Map<String, EntityType<?>> VILLAGE_SPAWNS =
      Map.of(
          "golem", EntityType.IRON_GOLEM,
          "azulfo", SkiesEntityTypes.AZULFO,
          "ram", SkiesEntityTypes.STARDUST_RAM,
          "monitor", SkiesEntityTypes.SHADE_MONITOR,
          "camel", SkiesEntityTypes.CRYSTAL_CAMEL);

  private SkiesDataMarkerHandlers() {}

  public static void handle(
      @Nullable ResourceLocation templateId,
      String key,
      BlockPos pos,
      ServerLevelAccessor level,
      RandomSource rand,
      Rotation rotation) {
    if (templateId == null) {
      return;
    }
    String path = templateId.getPath();
    if (path.startsWith("gatekeeper/")) {
      handleGatekeeper(templateId, key, pos, level, rand, rotation);
    } else if (path.startsWith("bunker/")) {
      handleBunker(key, pos, level, rand, rotation);
    } else if (path.startsWith("village/")) {
      handleVillage(key, pos, level, rand, rotation);
    }
  }

  // -------------------------------------------------------------------------------------------
  // Gatekeeper house
  // -------------------------------------------------------------------------------------------
  private static void handleGatekeeper(
      ResourceLocation templateId,
      String key,
      BlockPos pos,
      ServerLevelAccessor level,
      RandomSource rand,
      Rotation rotation) {
    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    if (key.equals("gatekeeper")) {
      GatekeeperEntity entity = createEntity(SkiesEntityTypes.GATEKEEPER, level, pos, rotation);
      if (entity != null) {
        boolean everdawn = GatekeeperHouses.isEverdawn(templateId);
        entity.setPortalEverdawn(everdawn);
        entity.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
        entity.homePos = pos;
        level.addFreshEntity(entity);
        GatekeeperPortalBuilder.build(
            level, pos, Direction.fromYRot(entity.getYRot()), everdawn, rand);
      }
    } else if (key.equals("shade_monitor")) {
      ShadeMonitorEntity entity =
          createEntity(SkiesEntityTypes.SHADE_MONITOR, level, pos, rotation);
      if (entity != null) {
        entity.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
        level.addFreshEntity(entity);
      }
    }

    if (key.startsWith("barrel")) {
      String[] data = key.split("-");
      if (data.length > 2) {
        Direction facing = directionOrNorth(data[1]);
        level.setBlock(
            pos,
            Blocks.BARREL
                .defaultBlockState()
                .setValue(BarrelBlock.FACING, facing)
                .rotate(level, pos, rotation),
            2);
        StructureChestUtil.setLootTable(
            level,
            rand,
            pos,
            StructureChestUtil.lootKey(SkiesLootProv.GATEKEEPER_LOOT[Integer.parseInt(data[2])]));
      }
    } else if (key.startsWith("chest")) {
      String[] data = key.split("-");
      if (data.length > 4) {
        StructureChestUtil.createChest(
            pos,
            level,
            rand,
            rotation,
            data[1],
            data[2],
            data[3],
            SkiesLootProv.GATEKEEPER_LOOT[Integer.parseInt(data[4])]);
      }
    }
  }

  // -------------------------------------------------------------------------------------------
  // Frozen bunker
  // -------------------------------------------------------------------------------------------
  private static void handleBunker(
      String key, BlockPos pos, ServerLevelAccessor level, RandomSource rand, Rotation rotation) {
    if (key.equals("spawner")) {
      level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
      level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), 3);
      if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
        spawner.setEntityId(SkiesEntityTypes.ARMORED_FROST_SPIRIT, rand);
      }
    } else if (key.startsWith("chest") && key.contains("-")) {
      level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
      String facing = key.split("-")[1];
      boolean isRare = rand.nextFloat() < 0.25F;
      ResourceLocation loot = isRare ? SkiesLootProv.BUNKER_RARE : SkiesLootProv.BUNKER;
      BlockState state =
          (isRare ? SkiesBlocks.starlit_chest : SkiesBlocks.bluebright_chest)
              .defaultBlockState()
              .setValue(ChestBlock.FACING, directionOrNorth(facing));
      StructureChestUtil.createChest(pos, level, rand, rotation, state, loot);
    }
  }

  // -------------------------------------------------------------------------------------------
  // Villages
  // -------------------------------------------------------------------------------------------
  private static void handleVillage(
      String key, BlockPos pos, ServerLevelAccessor level, RandomSource rand, Rotation rotation) {
    EntityType<?> spawnType = VILLAGE_SPAWNS.get(key);
    if (spawnType != null) {
      spawnEntity(spawnType, pos, level, rand, rotation, null);
    } else if (key.equals("cod")) {
      spawnEntity(
          EntityType.COD,
          pos,
          level,
          rand,
          rotation,
          cod -> {
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
            cod.setPersistenceRequired();
          });
    } else if (key.contains("villager")) {
      spawnEntity(
          EntityType.VILLAGER,
          pos,
          level,
          rand,
          rotation,
          villager -> {
            String[] data = key.split("-");
            if (data.length > 1) {
              villager.setVillagerData(
                  villager
                      .getVillagerData()
                      .setType(
                          BuiltInRegistries.VILLAGER_TYPE
                              .getOptional(BlueSkies.locate(data[1]))
                              .orElseGet(() -> SkiesVillagers.CALMING_SKIES)));
            }

            if (rand.nextFloat() < 0.1F) {
              if (rand.nextBoolean()) {
                villager.setVillagerData(
                    villager.getVillagerData().setProfession(VillagerProfession.NITWIT));
              } else {
                villager.setBaby(true);
              }
            }
          });
    } else if (key.startsWith("chest")) {
      level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
      String[] data = key.split("-");
      ResourceLocation lootTable = BuiltInLootTables.VILLAGE_PLAINS_HOUSE.location();
      if (data.length > 2) {
        SkiesVillageProfessions profession = SkiesVillageProfessions.from(data[2]);
        if (profession != null) {
          if (data[1].equals("bright")) {
            lootTable = SkiesLootProv.VILLAGE_EVERBRIGHT_PROFESSIONS.get(profession);
          } else if (data[1].equals("dawn")) {
            lootTable = SkiesLootProv.VILLAGE_EVERDAWN_PROFESSIONS.get(profession);
          }
        }
      } else if (data.length > 1) {
        SkiesVillageBiomes biome = SkiesVillageBiomes.from(data[1]);
        if (biome != null) {
          lootTable = SkiesLootProv.VILLAGE_BIOME_CHESTS.get(biome);
        }
      }

      StructureChestUtil.setLootTable(
          level, rand, pos.below(), StructureChestUtil.lootKey(lootTable));
    }
  }

  private static Direction directionOrNorth(String name) {
    Direction direction = Direction.byName(name);
    if (direction == null) {
      BlueSkies.LOGGER.warn("Unknown marker facing '{}'; falling back to north", name);
      return Direction.NORTH;
    }
    return direction;
  }

  @Nullable
  private static <T extends Entity> T createEntity(
      EntityType<T> entityType, ServerLevelAccessor level, BlockPos pos, Rotation rotation) {
    T entity = entityType.create(level.getLevel());
    if (entity == null) {
      BlueSkies.LOGGER.warn("Could not create marker entity {}", entityType);
      return null;
    }
    entity.moveTo(
        pos.getX() + 0.5,
        pos.getY() + 0.5,
        pos.getZ() + 0.5,
        rotation.rotate(Direction.SOUTH).toYRot(),
        0.0F);
    return entity;
  }

  private static <T extends Entity> void spawnEntity(
      EntityType<T> entityType,
      BlockPos pos,
      ServerLevelAccessor level,
      RandomSource rand,
      Rotation rotation,
      @Nullable Consumer<T> modifyEntity) {
    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    T entity = createEntity(entityType, level, pos, rotation);
    if (entity == null) {
      return;
    }
    if (modifyEntity != null) {
      modifyEntity.accept(entity);
    }

    if (entity instanceof Mob mob) {
      mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
    }

    level.addFreshEntity(entity);
  }
}
