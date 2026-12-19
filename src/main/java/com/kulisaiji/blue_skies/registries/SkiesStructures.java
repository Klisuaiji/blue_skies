package com.kulisaiji.blue_skies.registries;

import com.kulisaiji.blue_skies.BlueSkies;
import com.kulisaiji.blue_skies.world.structure.StructureAccessHelper;
import com.kulisaiji.blue_skies.data.objects.tags.SkiesStructureTags;
import com.kulisaiji.blue_skies.world.everbright.gen.structures.blinding_dungeon.EverbrightBlindingDungeonPieces;
import com.kulisaiji.blue_skies.world.everbright.gen.structures.blinding_dungeon.EverbrightBlindingDungeonStructure;
import com.kulisaiji.blue_skies.world.everbright.gen.structures.nature_dungeon.NatureDungeonPieces;
import com.kulisaiji.blue_skies.world.everbright.gen.structures.nature_dungeon.NatureDungeonStructure;
import com.kulisaiji.blue_skies.world.everdawn.gen.structures.blinding_dungeon.EverdawnBlindingDungeonPieces;
import com.kulisaiji.blue_skies.world.everdawn.gen.structures.blinding_dungeon.EverdawnBlindingDungeonStructure;
import com.kulisaiji.blue_skies.world.everdawn.gen.structures.poison_dungeon.PoisonDungeonPieces;
import com.kulisaiji.blue_skies.world.everdawn.gen.structures.poison_dungeon.PoisonDungeonStructure;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.CommonLevelAccessor;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Registers the procedural dungeon structures, their piece types and structure keys. */
public class SkiesStructures {
  // ---------------------------------------------------------------------------------------------
  // Structure types. Only the procedural dungeons still need a custom StructureType; gatekeeper
  // houses, the frozen bunker and the villages are plain vanilla minecraft:jigsaw structures
  // declared in data/blue_skies/worldgen/structure and need no code registration at all.
  // ---------------------------------------------------------------------------------------------
  public static final StructureType<NatureDungeonStructure> NATURE_DUNGEON_TYPE =
      () -> NatureDungeonStructure.CODEC;
  public static final StructureType<PoisonDungeonStructure> POISON_DUNGEON_TYPE =
      () -> PoisonDungeonStructure.CODEC;
  public static final StructureType<EverbrightBlindingDungeonStructure>
      EVERBRIGHT_BLINDING_DUNGEON_TYPE = () -> EverbrightBlindingDungeonStructure.CODEC;
  public static final StructureType<EverdawnBlindingDungeonStructure>
      EVERDAWN_BLINDING_DUNGEON_TYPE = () -> EverdawnBlindingDungeonStructure.CODEC;

  // ---------------------------------------------------------------------------------------------
  // Piece types. The ids (blue_skies:<name>) are part of the save format, keep them stable.
  // ---------------------------------------------------------------------------------------------
  public static final StructurePieceType NATURE_DUNGEON_MAIN_PIECE =
      (ctx, nbt) -> new NatureDungeonPieces.Piece(ctx, nbt);
  public static final StructurePieceType NATURE_DUNGEON_GARDEN_PIECE =
      (ctx, nbt) -> new NatureDungeonPieces.GardenPiece(ctx, nbt);
  public static final StructurePieceType NATURE_DUNGEON_STONE_FILL_PIECE =
      (ctx, nbt) -> new NatureDungeonPieces.StoneFillPiece(ctx, nbt);
  public static final StructurePieceType NATURE_DUNGEON_AIR_BUBBLE_PIECE =
      (ctx, nbt) -> new NatureDungeonPieces.AirBubblePiece(ctx, nbt);
  public static final StructurePieceType POISON_DUNGEON_PIECE =
      (ctx, nbt) -> new PoisonDungeonPieces.Piece(ctx, nbt);
  public static final StructurePieceType EVERBRIGHT_BLINDING_DUNGEON_PIECE =
      (ctx, nbt) -> new EverbrightBlindingDungeonPieces.Piece(ctx, nbt);
  public static final StructurePieceType EVERDAWN_BLINDING_DUNGEON_PIECE =
      (ctx, nbt) -> new EverdawnBlindingDungeonPieces.Piece(ctx, nbt);

  // ---------------------------------------------------------------------------------------------
  // Structure keys of the data-driven structures, used by code that has to look them up.
  // ---------------------------------------------------------------------------------------------
  public static final StructureRef<NatureDungeonStructure> NATURE_DUNGEON =
      new StructureRef<>("nature_dungeon");
  public static final StructureRef<PoisonDungeonStructure> POISON_DUNGEON =
      new StructureRef<>("poison_dungeon");
  public static final StructureRef<EverbrightBlindingDungeonStructure>
      EVERBRIGHT_BLINDING_DUNGEON = new StructureRef<>("everbright_blinding_dungeon");
  public static final StructureRef<EverdawnBlindingDungeonStructure>
      EVERDAWN_BLINDING_DUNGEON = new StructureRef<>("everdawn_blinding_dungeon");
  public static final StructureRef<Structure> GATEKEEPER_HOUSE =
      new StructureRef<>(
          "gatekeeper_house_plains", "gatekeeper_house_mountain", "gatekeeper_house_snowy");
  public static final StructureRef<Structure> BLUE_SKIES_VILLAGE =
      new StructureRef<>(
          "village_calming_skies",
          "village_brightlands",
          "village_slushlands",
          "village_shaded_woodlands",
          "village_sunset_maple_forest",
          "village_crystal_dunes");
  public static final StructureRef<Structure> FROZEN_BUNKER = new StructureRef<>("frozen_bunker");

  static {
    // The gatekeeper hut variants only generate in the dimension that matches their portal
    // flavour (the other structures are biome-bound already).
    StructureAccessHelper.addValidDimensions(
        ResourceKey.create(Registries.STRUCTURE, BlueSkies.locate("gatekeeper_house_plains")),
        List.of(SkiesDimensions.everdawnKey()));
    StructureAccessHelper.addValidDimensions(
        ResourceKey.create(Registries.STRUCTURE, BlueSkies.locate("gatekeeper_house_mountain")),
        List.of(SkiesDimensions.everdawnKey()));
    StructureAccessHelper.addValidDimensions(
        ResourceKey.create(Registries.STRUCTURE, BlueSkies.locate("gatekeeper_house_snowy")),
        List.of(SkiesDimensions.everbrightKey()));
  }

  /** Registers the custom dungeon {@link StructureType}s (called from {@code SkiesRegistry}). */
  public static void initTypes(RegisterEvent event) {
    event.register(
        Registries.STRUCTURE_TYPE, BlueSkies.locate("nature_dungeon"), () -> NATURE_DUNGEON_TYPE);
    event.register(
        Registries.STRUCTURE_TYPE, BlueSkies.locate("poison_dungeon"), () -> POISON_DUNGEON_TYPE);
    event.register(
        Registries.STRUCTURE_TYPE,
        BlueSkies.locate("everbright_blinding_dungeon"),
        () -> EVERBRIGHT_BLINDING_DUNGEON_TYPE);
    event.register(
        Registries.STRUCTURE_TYPE,
        BlueSkies.locate("everdawn_blinding_dungeon"),
        () -> EVERDAWN_BLINDING_DUNGEON_TYPE);
  }

  /** Registers the dungeon {@link StructurePieceType}s (called from {@code SkiesRegistry}). */
  public static void initPieces(RegisterEvent event) {
    event.register(
        Registries.STRUCTURE_PIECE,
        BlueSkies.locate("nature_dungeon_main"),
        () -> NATURE_DUNGEON_MAIN_PIECE);
    event.register(
        Registries.STRUCTURE_PIECE,
        BlueSkies.locate("nature_dungeon_garden"),
        () -> NATURE_DUNGEON_GARDEN_PIECE);
    event.register(
        Registries.STRUCTURE_PIECE,
        BlueSkies.locate("nature_dungeon_stone_fill"),
        () -> NATURE_DUNGEON_STONE_FILL_PIECE);
    event.register(
        Registries.STRUCTURE_PIECE,
        BlueSkies.locate("nature_dungeon_air_bubble"),
        () -> NATURE_DUNGEON_AIR_BUBBLE_PIECE);
    event.register(
        Registries.STRUCTURE_PIECE, BlueSkies.locate("poison_dungeon"), () -> POISON_DUNGEON_PIECE);
    event.register(
        Registries.STRUCTURE_PIECE,
        BlueSkies.locate("everbright_blinding_dungeon"),
        () -> EVERBRIGHT_BLINDING_DUNGEON_PIECE);
    event.register(
        Registries.STRUCTURE_PIECE,
        BlueSkies.locate("everdawn_blinding_dungeon"),
        () -> EVERDAWN_BLINDING_DUNGEON_PIECE);
  }

  /**
   * Holds the resource key(s) of a structure (a structure set entry may list several variants) and
   * resolves the structure from the registry on demand. Replaces the old gel registrar pointer for
   * runtime lookups.
   */
  public static final class StructureRef<S extends Structure> {
    private final ResourceKey<Structure> key;
    private final List<ResourceKey<Structure>> allKeys;

    public StructureRef(String path, String... additionalPaths) {
      List<ResourceKey<Structure>> keys = new ArrayList<>();
      keys.add(ResourceKey.create(Registries.STRUCTURE, BlueSkies.locate(path)));
      for (String additional : additionalPaths) {
        keys.add(ResourceKey.create(Registries.STRUCTURE, BlueSkies.locate(additional)));
      }
      this.allKeys = List.copyOf(keys);
      this.key = keys.get(0);
    }

    /** The representative (or only) structure key. */
    public ResourceKey<Structure> getKey() {
      return this.key;
    }

    public ResourceLocation getRegistryName() {
      return this.key.location();
    }

    public List<ResourceKey<Structure>> getAllKeys() {
      return this.allKeys;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public S get(RegistryAccess registryAccess) {
      return (S) registryAccess.registryOrThrow(Registries.STRUCTURE).get(this.key);
    }

    @Nullable
    public S get(CommonLevelAccessor level) {
      return this.get(level.registryAccess());
    }

    /** Returns this ref so legacy {@code getStructure()} call sites keep working. */
    public StructureRef<S> getStructure() {
      return this;
    }
  }
}
