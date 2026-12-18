/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.ipadic;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Internal resource implementation. A separate ClassLoader can be supplied by
 * tests to exercise the same code without the original dictionary.
 */
final class IpadicResources {

	private final ClassLoader classLoader;
	private final String resourcePath;
	private final Charset charset;
	private final List<String> files;

	IpadicResources(ClassLoader classLoader, String resourcePath, Charset charset, List<String> files) {
		this.classLoader = Objects.requireNonNull(classLoader);
		this.resourcePath = Objects.requireNonNull(resourcePath);
		this.charset = Objects.requireNonNull(charset);
		this.files = List.copyOf(files);
	}

	List<String> missingFiles() {
		return files.stream().filter(name -> classLoader.getResource(resourcePath + name) == null).toList();
	}

	private InputStream openResource(String fileName) throws IOException {
		if (!files.contains(Objects.requireNonNull(fileName, "fileName"))) {
			throw new IllegalArgumentException("Unknown dictionary file: " + fileName);
		}

		InputStream in = classLoader.getResourceAsStream(resourcePath + fileName);
		if (in == null) {
			throw new FileNotFoundException("Missing IPADIC resource: " + resourcePath + fileName
					+ ". Install the original dictionary as described in README.md.");
		}
		return in;
	}

	BufferedReader openReader(String fileName) throws IOException {
		// REPORT malformed or unmappable bytes instead of silently replacing them.
		return new BufferedReader(new InputStreamReader(openResource(fileName), charset.newDecoder()));
	}

	void forEachLine(List<String> names, Consumer<? super String> consumer) throws IOException {
		Objects.requireNonNull(consumer, "consumer");
		for (String name : names) {
			try (BufferedReader reader = openReader(name)) {
				String line;
				while ((line = reader.readLine()) != null) {
					consumer.accept(line);
				}
			}
		}
	}

	void extractTo(Path directory) throws IOException {
		Objects.requireNonNull(directory, "directory");
		List<String> missing = missingFiles();
		if (!missing.isEmpty()) {
			throw new FileNotFoundException("IPADIC resources are incomplete. Missing: " + missing
					+ ". See README.md for installation instructions.");
		}

		Files.createDirectories(directory);

		// Preflight conflicts before copying any files.
		for (String name : files) {
			Path target = directory.resolve(name);
			if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
				throw new FileAlreadyExistsException(target.toString());
			}
		}

		for (String name : files) {
			try (InputStream in = openResource(name)) {
				Files.copy(in, directory.resolve(name));
			}
		}
	}

	<T> T load(Ipadic.DictionaryLoader<T> loader) throws IOException {
		Objects.requireNonNull(loader, "loader");
		try (TemporaryDirectory temp = new TemporaryDirectory()) {
			extractTo(temp.path);
			return loader.load(temp.path, charset);
		}
	}

	private static final class TemporaryDirectory implements AutoCloseable {

		private final Path path;

		TemporaryDirectory() throws IOException {
			path = Files.createTempDirectory("nlp4j-ipadic-");
		}

		@Override
		public void close() throws IOException {

			List<Path> entries;
			// Files.walk does not follow symbolic links by default.
			try (Stream<Path> stream = Files.walk(path)) {
				entries = stream.sorted(Comparator.reverseOrder()).toList();
			}

			IOException failure = null;
			for (Path entry : entries) {
				try {
					Files.deleteIfExists(entry);
				} catch (IOException ex) {
					if (failure == null) {
						failure = ex;
					} else {
						failure.addSuppressed(ex);
					}
				}
			}
			if (failure != null) {
				throw failure;
			}
		}
	}
}
