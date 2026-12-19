package com.kulisaiji.blue_skies.config;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.function.Function;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

/**
 * A config value paired with a parser that lazily converts it into a usable runtime object and
 * caches the result until the config reloads.
 *
 * <p>Useful when a list of strings has to be resolved into registry entries: parsing happens once
 * instead of on every lookup.
 *
 * @param <O> the raw value stored in the config
 * @param <P> the parsed value returned by {@link #get()}
 */
public final class ConfigValueWrapper<O, P> implements Supplier<P> {
  private static final Multimap<String, ConfigValueWrapper<?, ?>> LISTENERS =
      HashMultimap.create();
  private final ConfigValue<O> configValue;
  private final Function<O, P> parseFunction;
  private P cached;
  private boolean resolved;

  public static <O, P> ConfigValueWrapper<O, P> create(
      ConfigValue<O> configValue,
      Function<O, P> parseFunction,
      IEventBus modEventBus,
      String modID) {
    return new ConfigValueWrapper<>(configValue, parseFunction, modEventBus, modID);
  }

  public static <O> ConfigValueWrapper<O, O> create(
      ConfigValue<O> configValue, IEventBus modEventBus, String modID) {
    return create(configValue, Function.identity(), modEventBus, modID);
  }

  private ConfigValueWrapper(
      ConfigValue<O> configValue,
      Function<O, P> parseFunction,
      IEventBus modEventBus,
      String modID) {
    this.configValue = configValue;
    this.parseFunction = parseFunction;
    if (!LISTENERS.containsKey(modID)) {
      modEventBus.register(ConfigValueWrapper.class);
    }
    LISTENERS.put(modID, this);
  }

  @Override
  public P get() {
    if (!this.resolved) {
      this.cached = this.parseFunction.apply(this.configValue.get());
      this.resolved = true;
    }
    return this.cached;
  }

  public P getDefault() {
    return this.parseFunction.apply(this.configValue.getDefault());
  }

  public ConfigValue<O> getConfigValue() {
    return this.configValue;
  }

  public boolean isResolved() {
    return this.resolved;
  }

  protected void clearCache() {
    this.cached = null;
    this.resolved = false;
  }

  @SubscribeEvent
  protected static void onConfigLoad(final ModConfigEvent.Loading event) {
    LISTENERS.get(event.getConfig().getModId()).forEach(ConfigValueWrapper::clearCache);
  }

  @SubscribeEvent
  protected static void onConfigReload(final ModConfigEvent.Reloading event) {
    LISTENERS.get(event.getConfig().getModId()).forEach(ConfigValueWrapper::clearCache);
  }
}
