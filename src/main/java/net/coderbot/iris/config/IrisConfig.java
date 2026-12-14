package net.coderbot.iris.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.Properties;

import net.coderbot.iris.Iris;
import net.coderbot.iris.colorspace.ColorSpace;
import net.coderbot.iris.gui.option.IrisVideoSettings;

/**
 * A class dedicated to storing the config values of shaderpacks. Right now it only stores the path to the current shaderpack
 */
public class IrisConfig {
	private static final String COMMENT =
		"This file stores configuration options for " + Iris.MODNAME + ", such as the currently active shaderpack";

	/**
	 * The path to the current shaderpack. Null if the internal shaderpack is being used.
	 */
	private String shaderPackName;

	/**
	 * Whether or not shaders are used for rendering. False to disable all shader-based rendering, true to enable it.
	 */
	private boolean enableShaders;

	/**
	 * If debug features should be enabled. Gives much more detailed OpenGL error outputs at the cost of performance.
	 */
	private boolean enableDebugOptions;

	private final Path propertiesPath;

	public IrisConfig(Path propertiesPath) {
		shaderPackName = null;
		enableShaders = true;
		enableDebugOptions = false;
		this.propertiesPath = propertiesPath;
	}

	/**
	 * Initializes the configuration, loading it if it is present and creating a default config otherwise.
	 *
	 * @throws IOException file exceptions
	 */
	public void initialize() throws IOException {
		load();
		if (!Files.exists(propertiesPath)) {
			save();
		}
	}

	/**
	 * returns whether or not the current shaderpack is internal
	 *
	 * @return if the shaderpack is internal
	 */
	public boolean isInternal() {
		return false;
	}

	/**
	 * Returns the name of the current shaderpack
	 *
	 * @return Returns the current shaderpack name - if internal shaders are being used it returns "(internal)"
	 */
	public Optional<String> getShaderPackName() {
		return Optional.ofNullable(shaderPackName);
	}

	/**
	 * Sets the name of the current shaderpack
	 */
	public void setShaderPackName(String name) {
		if (name == null || name.equals("(internal)") || name.isEmpty()) {
			this.shaderPackName = null;
		} else {
			this.shaderPackName = name;
		}
	}

	/**
	 * Determines whether or not shaders are used for rendering.
	 *
	 * @return False to disable all shader-based rendering, true to enable shader-based rendering.
	 */
	public boolean areShadersEnabled() {
		return enableShaders;
	}

	public boolean areDebugOptionsEnabled() {
		return enableDebugOptions;
	}

	public void setDebugEnabled(boolean enabled) {
		enableDebugOptions = enabled;
	}

	/**
	 * Sets whether shaders should be used for rendering.
	 */
	public void setShadersEnabled(boolean enabled) {
		this.enableShaders = enabled;
	}

	/**
	 * loads the config file and then populates the string, int, and boolean entries with the parsed entries.
	 *
	 * <p>Invalid or out-of-range values are replaced with defaults (and logged) rather than being used as-is, and
	 * the corrected config is written back. Each value is validated on its own, so one bad value never resets the
	 * others.</p>
	 *
	 * @throws IOException if the file cannot be loaded or is malformed
	 */
	public void load() throws IOException {
		if (!Files.exists(propertiesPath)) {
			return;
		}

		Properties properties = new Properties();
		// NB: This uses ISO-8859-1 with unicode escapes as the encoding
		try (InputStream is = Files.newInputStream(propertiesPath)) {
			properties.load(is);
		} catch (IllegalArgumentException e) {
			// Properties#load throws this unchecked exception for malformed \\uXXXX escapes. Report it like any other
			// unreadable config so that callers fall back to defaults instead of crashing.
			throw new IOException("The config file " + propertiesPath + " is malformed", e);
		}

		boolean correctedInvalidValue = false;

		shaderPackName = properties.getProperty("shaderPack");
		if (shaderPackName != null && (shaderPackName.equals("(internal)") || shaderPackName.isEmpty())) {
			shaderPackName = null;
		}

		enableShaders = !"false".equals(properties.getProperty("enableShaders"));
		enableDebugOptions = "true".equals(properties.getProperty("enableDebugOptions"));

		String rawShadowDistance = properties.getProperty("maxShadowRenderDistance");
		if (rawShadowDistance == null) {
			IrisVideoSettings.shadowDistance = IrisVideoSettings.DEFAULT_SHADOW_DISTANCE;
		} else {
			try {
				int parsed = Integer.parseInt(rawShadowDistance.trim());
				int clamped = clampShadowDistance(parsed);

				if (clamped != parsed) {
					Iris.logger.warn("maxShadowRenderDistance (" + parsed + ") is outside of the allowed range "
						+ IrisVideoSettings.MIN_SHADOW_DISTANCE + "-" + IrisVideoSettings.MAX_SHADOW_DISTANCE
						+ ", using " + clamped + " instead.");
					correctedInvalidValue = true;
				}

				IrisVideoSettings.shadowDistance = clamped;
			} catch (NumberFormatException e) {
				Iris.logger.error("maxShadowRenderDistance (\"" + rawShadowDistance + "\") is not a number, resetting it to the default.");
				IrisVideoSettings.shadowDistance = IrisVideoSettings.DEFAULT_SHADOW_DISTANCE;
				correctedInvalidValue = true;
			}
		}

		String rawColorSpace = properties.getProperty("colorSpace");
		if (rawColorSpace == null) {
			IrisVideoSettings.colorSpace = ColorSpace.SRGB;
		} else {
			try {
				IrisVideoSettings.colorSpace = ColorSpace.valueOf(rawColorSpace.trim());
			} catch (IllegalArgumentException e) {
				Iris.logger.error("colorSpace (\"" + rawColorSpace + "\") is not a known color space, resetting it to SRGB.");
				IrisVideoSettings.colorSpace = ColorSpace.SRGB;
				correctedInvalidValue = true;
			}
		}

		if (correctedInvalidValue) {
			save();
		}
	}

	private static int clampShadowDistance(int distance) {
		return Math.max(IrisVideoSettings.MIN_SHADOW_DISTANCE, Math.min(IrisVideoSettings.MAX_SHADOW_DISTANCE, distance));
	}

	/**
	 * Serializes the config into a file. Should be called whenever any config values are modified.
	 *
	 * <p>The file is written to a temporary file next to the config and then moved into place, so a crash or a full
	 * disk part way through cannot leave a truncated config behind.</p>
	 *
	 * @throws IOException file exceptions
	 */
	public synchronized void save() throws IOException {
		Properties properties = new Properties();
		properties.setProperty("shaderPack", getShaderPackName().orElse(""));
		properties.setProperty("enableShaders", enableShaders ? "true" : "false");
		properties.setProperty("enableDebugOptions", enableDebugOptions ? "true" : "false");
		properties.setProperty("maxShadowRenderDistance", String.valueOf(IrisVideoSettings.shadowDistance));
		properties.setProperty("colorSpace", IrisVideoSettings.colorSpace.name());

		Path temporaryPath = propertiesPath.resolveSibling(propertiesPath.getFileName() + ".tmp");

		try {
			// NB: This uses ISO-8859-1 with unicode escapes as the encoding
			try (OutputStream os = Files.newOutputStream(temporaryPath)) {
				properties.store(os, COMMENT);
			}

			try {
				Files.move(temporaryPath, propertiesPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporaryPath, propertiesPath, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException | RuntimeException e) {
			try {
				Files.deleteIfExists(temporaryPath);
			} catch (IOException ignored) {
				// Nothing more can be done; the original failure is the one worth reporting.
			}

			throw e;
		}
	}
}
