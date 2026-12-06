package com.kulisaiji.blue_skies.compat;

import com.kulisaiji.blue_skies.BlueSkies;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.stream.Stream;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Moves the original 1.20.4 jar out of {@code mods/} so it cannot collide with this remaster's
 * {@code blue_skies} mod id.
 *
 * <p>No entitlement check, metadata parsing or startup abort is performed: the loader already
 * skips the old jar, and the only thing that matters is that it is not scanned as a mod.
 */
public final class OriginalModGuard {
  public static final String ORIGINAL_DIR = "blue_skies_original";

  private static Path detectedPath;

  private OriginalModGuard() {}

  public static void verifyOrFail() {
    Path modsDir = FMLPaths.GAMEDIR.get().resolve("mods");
    if (!Files.isDirectory(modsDir)) {
      return;
    }

    try (Stream<Path> files = Files.list(modsDir)) {
      for (Path jar : files.filter(Files::isRegularFile).toList()) {
        String name = jar.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".jar")
            || name.contains("redux")
            || !(name.equals("blue_skies.jar") || name.startsWith("blue_skies-"))) {
          continue;
        }

        Path targetDir = modsDir.getParent().resolve(ORIGINAL_DIR);
        try {
          Files.createDirectories(targetDir);
          Path destination = targetDir.resolve(jar.getFileName().toString());
          Files.move(jar, destination, StandardCopyOption.REPLACE_EXISTING);
          detectedPath = destination;
          BlueSkies.LOGGER.info(
              "Moved the original Blue Skies jar {} out of mods/ to {}",
              jar.getFileName(),
              destination);
        } catch (IOException e) {
          BlueSkies.LOGGER.warn(
              "Could not move {} out of mods/. The loader skips it anyway, so startup continues.",
              jar,
              e);
        }
      }
    } catch (IOException e) {
      BlueSkies.LOGGER.warn("Could not scan mods/ for the original Blue Skies jar", e);
    }
  }

  public static boolean isPresent() {
    return detectedPath != null;
  }

  public static String getDisplayLine() {
    return detectedPath == null
        ? "Blue Skies (original): none found"
        : "Blue Skies (original): moved to " + detectedPath.getFileName();
  }
}
