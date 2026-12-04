package com.legacy.blue_skies.compat;

import com.legacy.blue_skies.BlueSkies;
import com.legacy.blue_skies.BlueSkiesConfig;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Startup gate for the original Blue Skies artifact.
 *
 * <p>Blue Skies: Redux is a remaster, not a replacement: it only runs when a genuine copy of the
 * original Blue Skies jar (Minecraft 1.20.4 or newer) is installed. That copy is proof of
 * entitlement and is never executed. Both jars declare the same mod id ({@code blue_skies}) and
 * the original's metadata rejects 1.21.x, so a copy left in {@code mods/} is skipped by the loader
 * and would otherwise never be noticed.
 *
 * <p>This gate deliberately does no content hashing: it reads the archive's metadata (two small
 * entries), checks that it declares {@code blue_skies} for Minecraft 1.20.4 or newer, and then
 * makes sure the file no longer sits in the scanned {@code mods/} folder. A copy found there is
 * moved to {@code blue_skies_original/} beside {@code mods/}, which disables it for every later
 * launch. Only when no such file exists anywhere does the gate decide between a hard stop
 * ({@code require_original_mod = true}) and a single warning.
 */
public final class OriginalModGuard {
  /** Folder that may hold the original artifact, next to {@code mods}. */
  public static final String ORIGINAL_DIR = "blue_skies_original";

  /** Mod id declared by the original; the same id this remaster registers its content under. */
  public static final String ORIGINAL_MOD_ID = "blue_skies";

  /** Lowest Minecraft version the original may target. */
  public static final String MINECRAFT_VERSION = "1.20.4";

  /** Display name used when reporting the original in logs. */
  public static final String ORIGINAL_DISPLAY_NAME = "Blue Skies (original)";

  private static final Pattern MOD_ID = Pattern.compile("modId\\s*=\\s*\"([^\"]+)\"");
  private static final Pattern MOD_VERSION = Pattern.compile("version\\s*=\\s*\"([^\"]+)\"");
  private static final Pattern MINECRAFT_RANGE =
      Pattern.compile("modId\\s*=\\s*\"minecraft\"[^\\[]*versionRange\\s*=\\s*\"\\[([0-9.]+)");

  private static Path detectedPath;
  private static String detectedVersion = "";

  private OriginalModGuard() {}

  /**
   * Runs the check once, during common setup (before any world or resource loading).
   *
   * @throws IllegalStateException when {@code require_original_mod} is true and no original exists;
   *     FML turns this into an error screen and the game does not start
   */
  public static void verifyOrFail() {
    Path gameDir = FMLPaths.GAMEDIR.get();
    Path modsDir = gameDir.resolve("mods");

    Optional<Path> inMods = findInMods(modsDir);
    if (inMods.isPresent()) {
      Path path = inMods.get();
      detectedPath = path;
      detectedVersion = readVersion(path);
      BlueSkies.LOGGER.info(
          "Detected the original Blue Skies jar {} in mods/; the loader skips it because it does"
              + " not target 1.21.1. Disabling it by moving it out of the scanned folder.",
          path.getFileName());
      moveOutOfMods(path, gameDir.resolve(ORIGINAL_DIR));
      return;
    }

    Optional<Path> stored = findInOriginalDir(gameDir);
    if (stored.isPresent()) {
      detectedPath = stored.get();
      detectedVersion = readVersion(detectedPath);
      BlueSkies.LOGGER.info(
          "Original Blue Skies jar detected and disabled: {} ({})",
          detectedPath.getFileName(),
          detectedVersion);
      return;
    }

    String message = missingMessage();
    if (BlueSkiesConfig.COMMON.requireOriginalMod()) {
      throw new IllegalStateException(message);
    }

    BlueSkies.LOGGER.warn(message);
    BlueSkies.LOGGER.warn(
        "require_original_mod is false (the default during the alpha), so the game continues"
            + " without the original artifact.");
  }

  /** @return whether an original jar was detected */
  public static boolean isPresent() {
    return detectedPath != null;
  }

  /** @return the disabled original artifact, or {@code null} when none was detected */
  public static Path getPath() {
    return detectedPath;
  }

  /** @return the version declared by the detected artifact, or an empty string */
  public static String getVersion() {
    return detectedVersion;
  }

  /** @return one line describing the detected artifact, for command output */
  public static String getDisplayLine() {
    if (detectedPath == null) {
      return ORIGINAL_DISPLAY_NAME + " [" + MINECRAFT_VERSION + "+] [missing]";
    }

    return ORIGINAL_DISPLAY_NAME
        + " ["
        + detectedVersion
        + "] [disabled, not loaded] ("
        + detectedPath.getFileName()
        + ")";
  }

  private static void moveOutOfMods(Path source, Path targetDir) {
    try {
      Files.createDirectories(targetDir);
      Path destination = targetDir.resolve(source.getFileName());
      if (Files.exists(destination)
          && Files.size(destination) != Files.size(source)) {
        String name = source.getFileName().toString().replace(".jar", "-1.jar");
        destination = targetDir.resolve(name);
      }
      Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
      detectedPath = destination;
      BlueSkies.LOGGER.info("Moved the original jar out of mods/ to {}", destination);
    } catch (IOException e) {
      BlueSkies.LOGGER.warn(
          "Could not move {} out of mods/. The loader skips it anyway, which is harmless; move it"
              + " into {} beside mods/ manually to silence the skip message.",
          source,
          ORIGINAL_DIR,
          e);
    }
  }

  /** @return a jar in {@code mods/} that declares the original mod id, excluding this remaster */
  private static Optional<Path> findInMods(Path modsDir) {
    if (!Files.isDirectory(modsDir)) {
      return Optional.empty();
    }

    try (Stream<Path> files = Files.list(modsDir)) {
      for (Path candidate : files.filter(Files::isRegularFile).toList()) {
        String name = candidate.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".jar") || name.contains("redux")) {
          continue;
        }
        if (isOriginal(candidate)) {
          return Optional.of(candidate);
        }
      }
    } catch (IOException e) {
      BlueSkies.LOGGER.warn("Could not read the mods folder while looking for the original jar", e);
    }

    return Optional.empty();
  }

  /** @return a jar in the folder meant to hold the original artifact */
  private static Optional<Path> findInOriginalDir(Path gameDir) {
    List<Path> dirs = new ArrayList<>();
    dirs.add(gameDir.resolve(ORIGINAL_DIR));
    dirs.add(gameDir.resolve("config").resolve(ORIGINAL_DIR));

    for (Path dir : dirs) {
      if (!Files.isDirectory(dir)) {
        continue;
      }
      try (Stream<Path> files = Files.list(dir)) {
        for (Path candidate : files.filter(Files::isRegularFile).toList()) {
          String name = candidate.getFileName().toString().toLowerCase(Locale.ROOT);
          if (name.endsWith(".jar") && isOriginal(candidate)) {
            return Optional.of(candidate);
          }
        }
      } catch (IOException e) {
        BlueSkies.LOGGER.warn("Could not read {}", dir, e);
      }
    }

    return Optional.empty();
  }

  /**
   * Checks a jar's metadata only: the mod id, and the Minecraft version it was built for.
   *
   * @return whether the archive is an original Blue Skies jar for 1.20.4 or newer
   */
  private static boolean isOriginal(Path path) {
    String metadata = readMetadata(path);
    if (metadata == null) {
      return false;
    }
    Matcher idMatcher = MOD_ID.matcher(metadata);
    if (!idMatcher.find() || !ORIGINAL_MOD_ID.equals(idMatcher.group(1))) {
      return false;
    }

    Matcher rangeMatcher = MINECRAFT_RANGE.matcher(metadata);
    if (rangeMatcher.find()) {
      String lowerBound = rangeMatcher.group(1);
      if (compareVersions(lowerBound, MINECRAFT_VERSION) < 0) {
        BlueSkies.LOGGER.warn(
            "Ignoring {}: it targets Minecraft {}, older than {}",
            path.getFileName(),
            lowerBound,
            MINECRAFT_VERSION);
        return false;
      }
    }

    return true;
  }

  private static String readVersion(Path path) {
    String metadata = readMetadata(path);
    if (metadata == null) {
      return "unknown";
    }
    Matcher matcher = MOD_VERSION.matcher(metadata);
    return matcher.find() ? matcher.group(1) : "unknown";
  }

  /** Compares dotted version numbers; numeric segments only, missing segments count as zero. */
  private static int compareVersions(String left, String right) {
    String[] a = left.split("\\.");
    String[] b = right.split("\\.");
    for (int i = 0; i < Math.max(a.length, b.length); i++) {
      int l = i < a.length ? toInt(a[i]) : 0;
      int r = i < b.length ? toInt(b[i]) : 0;
      if (l != r) {
        return Integer.compare(l, r);
      }
    }
    return 0;
  }

  private static int toInt(String value) {
    StringBuilder digits = new StringBuilder();
    for (char c : value.toCharArray()) {
      if (Character.isDigit(c)) {
        digits.append(c);
      } else if (digits.length() > 0) {
        break;
      }
    }
    return digits.length() == 0 ? 0 : Integer.parseInt(digits.toString());
  }

  private static String missingMessage() {
    return "Blue Skies: Redux needs an original Blue Skies jar for Minecraft "
        + MINECRAFT_VERSION
        + " or newer. Put any build of it in mods/ (it is detected, moved out of the scanned"
        + " folder and never loaded) or in "
        + ORIGINAL_DIR
        + "/ beside mods/. require_original_mod is true in config/blue_skies-common.toml, so the"
        + " game stops here; set it to false, or install the jar, then start again.";
  }

  /** Reads a jar's mod metadata without loading it. */
  private static String readMetadata(Path path) {
    try (ZipFile zip = new ZipFile(path.toFile())) {
      ZipEntry entry = zip.getEntry("META-INF/neoforge.mods.toml");
      if (entry == null) {
        entry = zip.getEntry("META-INF/mods.toml");
      }
      if (entry == null) {
        return null;
      }
      try (InputStream in = zip.getInputStream(entry)) {
        return new String(in.readAllBytes(), StandardCharsets.UTF_8);
      }
    } catch (IOException e) {
      return null;
    }
  }
}
