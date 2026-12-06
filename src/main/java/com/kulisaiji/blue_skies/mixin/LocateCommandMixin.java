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
 */
@Mixin(value = LocateCommand.class, remap = false)
public class LocateCommandMixin {
  /**
   * The private {@code showLocateResult(...)} overload with the extra String argument builds the
   * success message. Its second String argument (ordinal 1 among method args) is the structure
   * display name.
   */
  @ModifyVariable(
      method = "showLocateResult",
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
