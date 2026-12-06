package com.kulisaiji.blue_skies.mixin;

import com.kulisaiji.blue_skies.client.init.SkiesResourcePackHandler;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps the Blue Skies legacy resource pack and the "programmer art" pack mutually exclusive, and
 * orders the legacy pack right after "programmer art" when both are active.
 *
 * <p>1.21.1 keeps {@code PackRepository#rebuildSelected(Collection)} and the public {@code
 * getPack(String)} accessor, so the injection point is unchanged.
 */
@Mixin(value = PackRepository.class, remap = false)
/** Keeps the Blue Skies legacy resource pack selected right after the programmer art pack. */
public abstract class PackRepositoryMixin {
  @ModifyReturnValue(remap = false, method = "rebuildSelected", at = @At("RETURN"))
  private List<Pack> gns$rebuildSelected(List<Pack> original) {
    List<Pack> selected = new ArrayList<>(original);
    Pack legacy = SkiesResourcePackHandler.LEGACY_PACK;
    Pack pa = this.getPack("programmer_art");
    if (pa == null) {
      return original;
    }

    if (!selected.contains(pa)) {
      if (selected.contains(legacy)) {
        selected.remove(legacy);
        return selected;
      } else {
        return original;
      }
    } else {
      if (!selected.contains(legacy)) {
        for (int i = 0; i < selected.size(); i++) {
          if (selected.get(i) == pa) {
            selected.add(i + 1, legacy);
            break;
          }
        }
      }

      return selected;
    }
  }

  @Shadow
  public Pack getPack(String id) {
    throw new IllegalStateException();
  }
}
