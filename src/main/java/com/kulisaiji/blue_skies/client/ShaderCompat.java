package com.kulisaiji.blue_skies.client;

import java.lang.reflect.Method;

/**
 * Detects whether a shader pack is currently in charge of the sky.
 *
 * <p>Blue Skies draws the Everbright and Everdawn skies itself: a vertex-buffer sky dome, a custom
 * sunrise fan, the star layer and its own rain and snow. That path assumes the vanilla sky shader
 * chain, so a shader pack (Iris, Oculus, OptiFine) that replaces the sky pipeline ends up missing,
 * doubled or with the custom fog applied twice.
 *
 * <p>Instead of refusing to run, the dimensions hand the sky back to the shader pack whenever one
 * is active: {@code renderSky}/{@code renderSnowAndRain} return false and vanilla-plus-shader
 * drawing takes over. No hard dependency is compiled in; both integrations are looked up by name
 * and every failure is treated as "no shader pack".
 */
public final class ShaderCompat {
  private static Boolean irisActive;
  private static boolean irisResolved;
  private static Boolean optifineActive;
  private static boolean optifineResolved;

  private ShaderCompat() {}

  /** @return whether a shader pack is currently rendering the world */
  public static boolean isShaderPackActive() {
    return isIrisShaderPackInUse() || isOptifineShaderPackInUse();
  }

  private static boolean isIrisShaderPackInUse() {
    if (irisResolved) {
      return irisActive;
    }
    irisResolved = true;
    irisActive = false;

    try {
      Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
      Method getInstance = api.getMethod("getInstance");
      Object instance = getInstance.invoke(null);
      Method inUse = api.getMethod("isShaderPackInUse");
      Object result = inUse.invoke(instance);
      irisActive = result instanceof Boolean && (Boolean) result;
    } catch (Throwable ignored) {
      // Iris is not installed, or its API moved on. Treat as "no shader pack".
    }

    return irisActive;
  }

  private static boolean isOptifineShaderPackInUse() {
    if (optifineResolved) {
      return optifineActive;
    }
    optifineResolved = true;
    optifineActive = false;

    try {
      Class<?> shaders = Class.forName("net.optifine.shaders.Shaders");
      Method active = shaders.getMethod("shaderPackLoaded");
      Object result = active.invoke(null);
      optifineActive = result instanceof Boolean && (Boolean) result;
    } catch (Throwable ignored) {
      optifineActive = IncompatHandler.Optifine.shadersLoaded;
    }

    return optifineActive;
  }
}
