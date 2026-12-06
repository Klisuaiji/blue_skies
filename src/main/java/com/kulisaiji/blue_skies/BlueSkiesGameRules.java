package com.kulisaiji.blue_skies;

import net.minecraft.world.level.GameRules;

/**
 * Game rules mirroring the "Game" half of {@link BlueSkiesConfig}. Mod configuration files are
 * static (edited in the config screen / file), while game rules are per-world and can be changed
 * live with {@code /gamerule blue_skies.<name> true|false}.
 *
 * <p>Defaults are intentionally hard-coded rather than read from {@link BlueSkiesConfig}: config
 * values are not loaded while the mod class is being constructed, and calling {@code get()} here
 * throws {@code IllegalStateException}. These defaults match the packaged config defaults.
 */
public final class BlueSkiesGameRules {

  private BlueSkiesGameRules() {}

  public static final GameRules.Key<GameRules.BooleanValue> RULE_ALLOW_STRUCTURE_BREAKING =
      GameRules.register(
          "blue_skies:allowStructureBreaking",
          GameRules.Category.MISC,
          GameRules.BooleanValue.create(false));

  public static final GameRules.Key<GameRules.BooleanValue> RULE_ALLOW_OTHER_TOOLS =
      GameRules.register(
          "blue_skies:allowOtherTools",
          GameRules.Category.MISC,
          GameRules.BooleanValue.create(false));

  public static final GameRules.Key<GameRules.BooleanValue> RULE_ALLOW_OTHER_DIMENSION_PICKAXES =
      GameRules.register(
          "blue_skies:allowOtherDimensionPickaxes",
          GameRules.Category.MISC,
          GameRules.BooleanValue.create(false));

  public static final GameRules.Key<GameRules.BooleanValue> RULE_ALLOW_SWORDS =
      GameRules.register(
          "blue_skies:allowSwords",
          GameRules.Category.MISC,
          GameRules.BooleanValue.create(false));

  public static final GameRules.Key<GameRules.BooleanValue> RULE_ALLOW_AXES =
      GameRules.register(
          "blue_skies:allowAxes",
          GameRules.Category.MISC,
          GameRules.BooleanValue.create(false));

  /** Forces class initialization so the rules are registered before a world is created. */
  public static void register() {}

  public static boolean allowStructureBreaking(GameRules rules) {
    return rules.getBoolean(RULE_ALLOW_STRUCTURE_BREAKING);
  }

  public static boolean allowOtherTools(GameRules rules) {
    return rules.getBoolean(RULE_ALLOW_OTHER_TOOLS);
  }

  public static boolean allowOtherDimensionPickaxes(GameRules rules) {
    return rules.getBoolean(RULE_ALLOW_OTHER_DIMENSION_PICKAXES);
  }

  public static boolean allowSwords(GameRules rules) {
    return rules.getBoolean(RULE_ALLOW_SWORDS);
  }

  public static boolean allowAxes(GameRules rules) {
    return rules.getBoolean(RULE_ALLOW_AXES);
  }
}
