package net.coderbot.iris.shaderpack.discovery;

import java.io.IOException;
import java.net.URI;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collection;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.coderbot.iris.Iris;

public class ShaderpackDirectoryManager {
	private final Path root;

	public ShaderpackDirectoryManager(Path root) {
		this.root = root;
	}

	/**
	 * Copies a shader pack (a zip file or a folder) into the shaderpacks directory.
	 *
	 * <p>The copy is all-or-nothing: if anything fails part way through, whatever this method created is removed
	 * again so that no half-copied pack is left behind. A pack that already exists in the shaderpacks directory is
	 * never touched or deleted.</p>
	 *
	 * @throws FileAlreadyExistsException if a pack with the same name already exists in the shaderpacks directory
	 * @throws IOException if the pack could not be copied
	 */
	public void copyPackIntoDirectory(String name, Path source) throws IOException {
		Path packsDirectory = Iris.getShaderpacksDirectory();
		Path target = packsDirectory.resolve(name).normalize();

		// Never write outside of the shaderpacks directory, and never treat the directory itself as a pack.
		if (!target.startsWith(packsDirectory.normalize()) || target.equals(packsDirectory.normalize())) {
			throw new IOException("Refusing to copy shader pack outside of the shaderpacks directory: " + name);
		}

		// Checked up front so that the cleanup below can never delete a pack that the user already had.
		if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
			throw new FileAlreadyExistsException(target.toString());
		}

		try {
			if (Files.isDirectory(source)) {
				copyDirectory(source, target);
			} else {
				// Zip or other archive files can simply be copied as a single file.
				Files.copy(source, target);
			}
		} catch (IOException | RuntimeException e) {
			deleteQuietly(target);
			throw e;
		}
	}

	private static void copyDirectory(Path source, Path target) throws IOException {
		Files.walkFileTree(source, new SimpleFileVisitor<Path>() {
			@Override
			public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
				// NB: the destination is resolved against the *target* directory. (The old code checked whether the
				// relative path existed in the game's working directory, which wrongly skipped folders such as
				// "config" or "mods" and made the file copy below fail with NoSuchFileException.)
				Files.createDirectories(target.resolve(source.relativize(dir).toString()));
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
				Files.copy(file, target.resolve(source.relativize(file).toString()));
				return FileVisitResult.CONTINUE;
			}
		});
	}

	/**
	 * Best-effort recursive delete, used to clean up after a failed copy. Never throws.
	 */
	private static void deleteQuietly(Path path) {
		try {
			if (!Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
				return;
			}

			Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
				@Override
				public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
					Files.delete(file);
					return FileVisitResult.CONTINUE;
				}

				@Override
				public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
					Files.delete(dir);
					return FileVisitResult.CONTINUE;
				}
			});
		} catch (IOException | RuntimeException e) {
			Iris.logger.warn("Failed to clean up partially copied shader pack at " + path, e);
		}
	}

	public Collection<String> enumerate() throws IOException {
		// Make sure the list is sorted since not all OSes sort the list of files in the directory.
		// Case-insensitive sorting is the most intuitive for the user, but we then sort naturally
		// afterwards so that we don't alternate cases weirdly in the sorted list.
		//
		// We also ignore chat formatting characters when sorting - some shader packs include chat
		// formatting in the file name so that they have fancy text when displayed in the shaders list.
		Comparator<String> baseComparator = String.CASE_INSENSITIVE_ORDER.thenComparing(Comparator.naturalOrder());
		Comparator<String> comparator = (a, b) -> {
			a = removeFormatting(a);
			b = removeFormatting(b);

			return baseComparator.compare(a, b);
		};

		try (Stream<Path> list = Files.list(root)) {
			return list.filter(Iris::isValidToShowPack)
				.map(path -> path.getFileName().toString())
				.sorted(comparator).collect(Collectors.toList());
		}
	}

	/**
	 * Straightforward method to use section-sign based chat formatting from a String
	 */
	private static String removeFormatting(String formatted) {
		char[] original = formatted.toCharArray();
		char[] cleaned = new char[original.length];
		int c = 0;

		for (int i = 0; i < original.length; i++) {
			// check if it's a section sign
			if (original[i] == '\u00a7') {
				i++;
			} else {
				cleaned[c++] = original[i];
			}
		}

		return new String(cleaned, 0, c);
	}

	public URI getDirectoryUri() {
		return root.toUri();
	}
}
