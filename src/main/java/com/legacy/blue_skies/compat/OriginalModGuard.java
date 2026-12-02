package com.legacy.blue_skies.compat;

import com.legacy.blue_skies.BlueSkies;
import com.legacy.blue_skies.BlueSkiesConfig;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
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
 * Gatekeeper for the original Blue Skies artifact.
 *
 * <p>Blue Skies: Redux is a remaster, not a replacement: it may only run on top of a genuine copy
 * of the 1.20.4 Blue Skies jar, which this mod uses as proof of entitlement and never executes.
 * The original is therefore not a mod that gets loaded — it is a file that gets checked. That
 * matters because both jars declare the same mod id ({@code blue_skies}) and the original's own
 * metadata rejects Minecraft 1.21.x, so a copy dropped into {@code mods/} would either collide
 * with this mod or abort the launcher before any of our code runs.
 *
 * <p>Rules enforced here:
 *
 * <ol>
 *   <li>The original must be present, byte-identical to the published artifact (SHA-256 plus
 *       size), and must carry the expected mod id and version in its metadata.
 *   <li>The original is never injected: no classes, mixins, assets or data are read from it,
 *       nothing is registered on its behalf, and the dependency list it declares for itself
 *       ({@code structure_gel}, {@code neoforge 20.4}, {@code minecraft 1.20.4}) is explicitly
 *       ignored rather than satisfied.
 *   <li>It is only reported — one line in the log and one entry in the mod list — so players can
 *       see which artifact the remaster is built on.
 *   <li>If it is missing and {@code require_original_mod} is true, startup fails with an
 *       explanation instead of letting the game continue.
 * </ol>
 */
public final class OriginalModGuard {
  /** File name of the published original, as shipped by the Blue Skies team. */
  public static final String ORIGINAL_FILENAME = "blue_skies-1.20.4-1.3.32.jar";

  /** Mod id declared by the original; the same id this remaster uses for its registries. */
  public static final String ORIGINAL_MOD_ID = "blue_skies";

  /** Version declared by the original. */
  public static final String ORIGINAL_VERSION = "1.3.32";

  /** SHA-256 of the published artifact; any other bytes are rejected. */
  public static final String ORIGINAL_SHA256 =
      "2b26ab481791e9276322c7e9f3bb401150049840a61cb0ce7f8e84dc97dfe412";

  /** Size of the published artifact, checked together with the digest. */
  public static final long ORIGINAL_SIZE = 83428216L;

  /** Display name used when reporting the original in logs and the mod list. */
  public static final String ORIGINAL_DISPLAY_NAME = "Blue Skies (Original 1.20.4)";

  /**
   * Directories searched for the original artifact, relative to the game directory. {@code mods}
   * is included last: a copy found there is reported as misplaced rather than accepted, because
   * loading it is impossible.
   */
  private static final List<String> SEARCH_DIRS =
      List.of("blue_skies_original", "config/blue_skies_original");

  private static final Pattern MOD_ID = Pattern.compile("modId\\s*=\\s*\"([^\"]+)\"");
  private static final Pattern VERSION = Pattern.compile("version\\s*=\\s*\"([^\"]+)\"");
  private static final Pattern DEPENDENCY_ID =
      Pattern.compile("modId\\s*=\\s*\"([^\"]+)\"\\s*\\n\\s*type\\s*=\\s*\"([^\"]+)\"");

  private static Path verifiedPath;
  private static String verifiedVersion = ORIGINAL_VERSION;

  private OriginalModGuard() {}

  /**
   * Runs the entitlement check once, during common setup.
   *
   * @throws IllegalStateException when the original is required but missing or altered; the
   *     loading error screen then explains what to install
   */
  public static void verifyOrFail() {
    Optional<Path> misplaced = findInModsFolder();
    if (misplaced.isPresent()) {
      String message =
          "Found "
              + misplaced.get().getFileName()
              + " inside the mods folder, but it declares the mod id '"
              + ORIGINAL_MOD_ID
              + "' and minecraft [1.20.4,1.21), so it cannot be loaded next to this remaster."
              + " Move it out of mods/ into blue_skies_original/ beside mods/.";
      if (BlueSkiesConfig.COMMON.requireOriginalMod()) {
        throw new IllegalStateException(message);
      }
      BlueSkies.LOGGER.warn(message);
      return;
    }

    Optional<Path> candidate = findValidOriginal();
    if (candidate.isEmpty()) {
      String message = missingMessage();
      if (BlueSkiesConfig.COMMON.requireOriginalMod()) {
        throw new IllegalStateException(message);
      }
      BlueSkies.LOGGER.warn(message);
      BlueSkies.LOGGER.warn(
          "require_original_mod is false, so startup continues; the remaster is running without"
              + " its entitlement artifact.");
      return;
    }

    Path path = candidate.get();
    verifiedPath = path;
    reportVerified(path);
  }

  /** @return whether a verified original artifact was found during startup */
  public static boolean isPresent() {
    return verifiedPath != null;
  }

  /** @return the verified original artifact, or {@code null} when none was accepted */
  public static Path getVerifiedPath() {
    return verifiedPath;
  }

  /** @return the version declared by the verified original artifact */
  public static String getVerifiedVersion() {
    return verifiedVersion;
  }

  /** @return the one-line description shown for the original, mirroring a mod list entry */
  public static String getDisplayLine() {
    if (verifiedPath == null) {
      return ORIGINAL_DISPLAY_NAME + " " + ORIGINAL_VERSION + " [missing]";
    }
    return ORIGINAL_DISPLAY_NAME
        + " "
        + verifiedVersion
        + " [verified, not loaded] ("
        + verifiedPath.getFileName()
        + ")";
  }

  private static void reportVerified(Path path) {
    BlueSkies.LOGGER.info("Entitlement artifact verified: {}", getDisplayLine());
    BlueSkies.LOGGER.info(
        "It is not injected: no code, mixins, assets or data are taken from {};"
            + " its features stay disabled.",
        path.getFileName());
    List<String> declared = readDeclaredDependencies(path);
    if (!declared.isEmpty()) {
      BlueSkies.LOGGER.info(
          "Ignoring the original's own dependency declarations ({}); they are not requirements"
              + " of this remaster and are deliberately not satisfied.",
          String.join(", ", declared));
    }
  }

  private static String missingMessage() {
    return "Blue Skies: Redux requires the original Blue Skies 1.20.4 mod to start. Put "
        + ORIGINAL_FILENAME
        + " (SHA-256 "
        + ORIGINAL_SHA256
        + ") into a folder named blue_skies_original/ next to the mods folder, then restart."
        + " The file is verified and never loaded; without it the game will not start."
        + " Set require_original_mod=false in the blue_skies-common.toml config to bypass this"
        + " check at your own risk.";
  }

  /**
   * Looks for a valid original artifact in the folders that are meant to hold it.
   *
   * @return the first file whose digest and metadata match the published release
   */
  private static Optional<Path> findValidOriginal() {
    Path gameDir = FMLPaths.GAMEDIR.get();
    for (String dirName : SEARCH_DIRS) {
      Path dir = gameDir.resolve(dirName);
      if (!Files.isDirectory(dir)) {
        continue;
      }
      try (Stream<Path> files = Files.list(dir)) {
        for (Path candidate : files.filter(Files::isRegularFile).toList()) {
          String name = candidate.getFileName().toString().toLowerCase(Locale.ROOT);
          if (!name.endsWith(".jar")) {
            continue;
          }
          if (validate(candidate) == null) {
            return Optional.of(candidate);
          }
          BlueSkies.LOGGER.warn(
              "Ignoring {}: it is not the published Blue Skies 1.20.4 artifact", candidate);
        }
      } catch (IOException e) {
        BlueSkies.LOGGER.warn("Could not read {} while looking for the original jar", dir, e);
      }
    }
    return Optional.empty();
  }

  /**
   * Detects the common mistake of dropping the original next to this remaster.
   *
   * @return a jar in {@code mods} that declares the original mod id, or empty
   */
  private static Optional<Path> findInModsFolder() {
    Path mods = FMLPaths.GAMEDIR.get().resolve("mods");
    if (!Files.isDirectory(mods)) {
      return Optional.empty();
    }
    try (Stream<Path> files = Files.list(mods)) {
      for (Path candidate : files.filter(Files::isRegularFile).toList()) {
        String name = candidate.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".jar") || name.contains("redux")) {
          continue;
        }
        String metadata = readMetadata(candidate);
        if (metadata != null) {
          Matcher idMatcher = MOD_ID.matcher(metadata);
          if (idMatcher.find() && ORIGINAL_MOD_ID.equals(idMatcher.group(1))) {
            return Optional.of(candidate);
          }
        }
      }
    } catch (IOException e) {
      BlueSkies.LOGGER.warn("Could not read the mods folder", e);
    }
    return Optional.empty();
  }

  /**
   * Validates the artifact's identity.
   *
   * @return {@code null} when the file is the published artifact, otherwise a short reason
   */
  private static String validate(Path path) {
    try {
      if (Files.size(path) != ORIGINAL_SIZE) {
        return "unexpected file size " + Files.size(path);
      }
      String digest = sha256(path);
      if (!digest.equalsIgnoreCase(ORIGINAL_SHA256)) {
        return "SHA-256 mismatch " + digest;
      }
      try (ZipFile zip = new ZipFile(path.toFile())) {
        ZipEntry entry = zip.getEntry("META-INF/mods.toml");
        if (entry == null) {
          entry = zip.getEntry("META-INF/neoforge.mods.toml");
        }
        if (entry == null) {
          return "no mod metadata";
        }
        String toml;
        try (InputStream in = zip.getInputStream(entry)) {
          toml = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        Matcher idMatcher = MOD_ID.matcher(toml);
        if (!idMatcher.find() || !ORIGINAL_MOD_ID.equals(idMatcher.group(1))) {
          return "metadata does not declare mod id " + ORIGINAL_MOD_ID;
        }
        Matcher versionMatcher = VERSION.matcher(toml);
        if (versionMatcher.find()) {
          verifiedVersion = versionMatcher.group(1);
        }
        if (!ORIGINAL_VERSION.equals(verifiedVersion)) {
          return "unexpected version " + verifiedVersion;
        }
      }
    } catch (IOException e) {
      return "unreadable (" + e.getMessage() + ")";
    }
    return null;
  }

  /** Reads the dependency list the original declares for itself, purely to report it. */
  private static List<String> readDeclaredDependencies(Path path) {
    List<String> dependencies = new ArrayList<>();
    try (ZipFile zip = new ZipFile(path.toFile())) {
      ZipEntry entry = zip.getEntry("META-INF/mods.toml");
      if (entry == null) {
        entry = zip.getEntry("META-INF/neoforge.mods.toml");
      }
      if (entry == null) {
        return dependencies;
      }
      String toml;
      try (InputStream in = zip.getInputStream(entry)) {
        toml = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
      }
      Matcher matcher = DEPENDENCY_ID.matcher(toml);
      while (matcher.find()) {
        String id = matcher.group(1);
        if (!ORIGINAL_MOD_ID.equals(id) && !dependencies.contains(id)) {
          dependencies.add(id.toLowerCase(Locale.ROOT));
        }
      }
    } catch (IOException e) {
      BlueSkies.LOGGER.warn("Could not read the original's metadata", e);
    }
    return dependencies;
  }

  /**
   * Reads a jar's mod metadata without loading it.
   *
   * @return the metadata text, or {@code null} when the file is unreadable or has none
   */
  private static String readMetadata(Path path) {
    try (ZipFile zip = new ZipFile(path.toFile())) {
      ZipEntry entry = zip.getEntry("META-INF/mods.toml");
      if (entry == null) {
        entry = zip.getEntry("META-INF/neoforge.mods.toml");
      }
      if (entry == null) {
        return null;
      }
      try (InputStream in = zip.getInputStream(entry)) {
        return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
      }
    } catch (IOException e) {
      return null;
    }
  }

  private static String sha256(Path path) throws IOException {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      try (InputStream in = Files.newInputStream(path)) {
        byte[] buffer = new byte[1 << 16];
        int read;
        while ((read = in.read(buffer)) > 0) {
          digest.update(buffer, 0, read);
        }
      }
      return HexFormat.of().formatHex(digest.digest());
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 is unavailable in this JVM", e);
    }
  }
}
