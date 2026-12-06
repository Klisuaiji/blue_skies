package com.kulisaiji.blue_skies.mixin;

import net.minecraft.locale.Language;
import net.minecraft.server.commands.LocateCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 1.21.1's {@code /locate structure} renders the raw registry id (e.g. {@code
 * blue_skies:nature_dungeon}) instead of consulting the {@code structure.<namespace>.<path>}
 * language key. Translate our own structure ids into the localized display name.
 *
 * <p>The private seven-argument {@code showLocateResult} overload is the one that assembles the
 * success message. Its descriptor is spelled out so the three {@code showLocateResult} overloads
 * cannot be confused - matching by bare name picked the wrong overload at runtime and produced a
 * fatal "Scanned 0 targets" injection error.
 */
@Mixin(value = LocateCommand.class, remap = false)
public class LocateCommandMixin {
  @ModifyVariable(
      method =
          "showLocateResult(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/core/BlockPos;Lcom/mojang/datafixers/util/Pair;Ljava/lang/String;ZLjava/lang/String;Ljava/time/Duration;)I",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 1)
  private static String blueSkies$localizeStructureName(String elementName) {
    if (elementName != null) {
      int colon = elementName.indexOf(':');
      if (colon > 0 && elementName.substring(0, colon).equals("blue_skies")) {
        String path = elementName.substring(colon + 1).replace('/', '.');
        String key = "structure.blue_skies." + path;
        String translated = Language.getInstance().getOrDefault(key);
        if (translated != null && !translated.equals(key)) {
          return translated;
        }
      }
    }
    return elementName;
  }
}
