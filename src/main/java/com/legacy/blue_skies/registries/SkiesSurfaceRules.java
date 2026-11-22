package com.legacy.blue_skies.registries;

import com.legacy.blue_skies.BlueSkies;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.SurfaceRules.Context;
import net.minecraft.world.level.levelgen.SurfaceRules.RuleSource;
import net.minecraft.world.level.levelgen.SurfaceRules.SurfaceRule;
import net.minecraft.world.level.levelgen.SurfaceSystem;
import java.lang.reflect.Field;

/**
 * Custom surface rules for Blue Skies dimensions.
 *
 * In 1.21.1, SurfaceRules.Condition, Context fields (system, randomState, blockX, blockZ)
 * and SurfaceSystem.surfaceNoise are all package-private. Since we cannot access them
 * directly, we use reflection to read the needed values.
 *
 * The custom RandomConditionSource was removed because SurfaceRules.Condition is
 * package-private and cannot be implemented from outside the package. Callers that
 * previously used randomBoolean() should use SurfaceRules.noise() or build conditions
 * via the public API instead.
 */
public class SkiesSurfaceRules extends SurfaceRules {

   // Reflection field handles (cached)
   private static Field CONTEXT_SYSTEM_FIELD;
   private static Field CONTEXT_RANDOM_STATE_FIELD;
   private static Field CONTEXT_BLOCK_X_FIELD;
   private static Field CONTEXT_BLOCK_Z_FIELD;
   private static Field SURFACE_SYSTEM_SURFACE_NOISE_FIELD;

   private static Field getContextField(String name) {
      try {
         Field f = Context.class.getDeclaredField(name);
         f.setAccessible(true);
         return f;
      } catch (Exception e) {
         throw new RuntimeException("Failed to access SurfaceRules.Context." + name, e);
      }
   }

   private static SurfaceSystem getSystem(Context context) {
      if (CONTEXT_SYSTEM_FIELD == null) CONTEXT_SYSTEM_FIELD = getContextField("system");
      try {
         return (SurfaceSystem) CONTEXT_SYSTEM_FIELD.get(context);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private static RandomState getRandomState(Context context) {
      if (CONTEXT_RANDOM_STATE_FIELD == null) CONTEXT_RANDOM_STATE_FIELD = getContextField("randomState");
      try {
         return (RandomState) CONTEXT_RANDOM_STATE_FIELD.get(context);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private static int getBlockX(Context context) {
      if (CONTEXT_BLOCK_X_FIELD == null) CONTEXT_BLOCK_X_FIELD = getContextField("blockX");
      try {
         return CONTEXT_BLOCK_X_FIELD.getInt(context);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private static int getBlockZ(Context context) {
      if (CONTEXT_BLOCK_Z_FIELD == null) CONTEXT_BLOCK_Z_FIELD = getContextField("blockZ");
      try {
         return CONTEXT_BLOCK_Z_FIELD.getInt(context);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private static double getSurfaceNoise(SurfaceSystem system, int x, int z) {
      if (SURFACE_SYSTEM_SURFACE_NOISE_FIELD == null) {
         try {
            SURFACE_SYSTEM_SURFACE_NOISE_FIELD = SurfaceSystem.class.getDeclaredField("surfaceNoise");
            SURFACE_SYSTEM_SURFACE_NOISE_FIELD.setAccessible(true);
         } catch (Exception e) {
            throw new RuntimeException("Failed to access SurfaceSystem.surfaceNoise", e);
         }
      }
      try {
         Object surfaceNoise = SURFACE_SYSTEM_SURFACE_NOISE_FIELD.get(system);
         // surfaceNoise is a NormalNoise; call getValue(double, double, double)
         return (double) surfaceNoise.getClass().getMethod("getValue", double.class, double.class, double.class)
               .invoke(surfaceNoise, (double) x, 0.0, (double) z);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   public enum CrystalRoughness implements RuleSource {
      INSTANCE;

      public static final KeyDispatchDataCodec<CrystalRoughness> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

      public KeyDispatchDataCodec<? extends RuleSource> codec() {
         return CODEC;
      }

      public SurfaceRule apply(Context context) {
         return (x, y, z) -> this.getBlocks(x, y, z, context);
      }

      protected BlockState getBlocks(int x, int y, int z, Context context) {
         double noise = getSurfaceNoise(getSystem(context), x, z);
         RandomSource rand = getRandomState(context).getOrCreateRandomFactory(BlueSkies.locate("roughs_crystallization")).at(x, 0, z);
         return !(noise > (1.0 + rand.nextInt(2)) / 8.25) && (!(noise < 0.0) || !(noise > -0.18181818181818182) || !rand.nextBoolean())
            ? SkiesBlocks.lunar_grass_block.defaultBlockState()
            : SkiesBlocks.crystal_sand.defaultBlockState();
      }
   }

   public enum ReservoirMuddiness implements RuleSource {
      INSTANCE;

      public static final KeyDispatchDataCodec<ReservoirMuddiness> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));

      public KeyDispatchDataCodec<? extends RuleSource> codec() {
         return CODEC;
      }

      public SurfaceRule apply(Context context) {
         return (x, y, z) -> this.getBlocks(x, y, z, context);
      }

      protected BlockState getBlocks(int x, int y, int z, Context context) {
         double noise = getSurfaceNoise(getSystem(context), x, z);
         RandomSource rand = getRandomState(context).getOrCreateRandomFactory(BlueSkies.locate("reservoir_mud")).at(x, 0, z);
         double mudRange = 0.55;
         if (noise < mudRange / 8.25 && noise > -mudRange / 8.25 && rand.nextFloat() < 0.8F) {
            return SkiesBlocks.lunar_mud.defaultBlockState();
         } else {
            return noise < (mudRange + 0.7F) / 8.25 && noise > -(mudRange + 0.7F) / 8.25 && rand.nextBoolean()
               ? SkiesBlocks.coarse_lunar_dirt.defaultBlockState()
               : SkiesBlocks.lunar_grass_block.defaultBlockState();
         }
      }
   }
}
