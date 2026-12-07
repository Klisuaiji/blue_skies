package com.kulisaiji.blue_skies.mixin;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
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
  private static final Pattern ID_PATTERN = Pattern.compile("blue_skies:[a-z0-9_/]+");
  @ModifyVariable(
      method =
          "showLocateResult(Lnet/minecraft/commands/CommandSourceStack;Lnet/minecraft/core/BlockPos;Lcom/mojang/datafixers/util/Pair;Ljava/lang/String;ZLjava/lang/String;Ljava/time/Duration;)I",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 1)
  private static String blueSkies$localizeStructureName(String elementName) {
    if (elementName == null || elementName.isEmpty()) {
      return elementName;
    }

    // A structure tag is rendered as "#namespace:tag (namespace:structure)". Localize the raw
    // registry ids inside that string too, so tag lookups stay readable.
    Matcher matcher = ID_PATTERN.matcher(elementName);
    StringBuilder builder = new StringBuilder();
    while (matcher.find()) {
      String id = matcher.group();
      matcher.appendReplacement(builder, Matcher.quoteReplacement(blueSkies$name(id)));
    }

    matcher.appendTail(builder);
    return builder.toString();
  }

  private static String blueSkies$name(String id) {
    int colon = id.indexOf(':');
    if (colon <= 0 || !id.substring(0, colon).equals("blue_skies")) {
      return id;
    }

    String key = "structure.blue_skies." + id.substring(colon + 1).replace('/', '.');
    String translated = Language.getInstance().getOrDefault(key);
    return translated != null && !translated.equals(key) ? translated : id;
  }
}
