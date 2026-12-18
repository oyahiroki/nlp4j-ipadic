/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.ipadic;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Access to the bundled, original IPADIC source dictionary.
 *
 * <p>
 * Dictionary resources are preserved byte-for-byte. The Java code does not
 * depend on any particular tokenizer.
 * </p>
 *
 * @since 0.1.0.0
 */
public final class Ipadic {

	private static final String VERSION = "2.7.0-20070801";
	private static final Charset CHARSET = Charset.forName("EUC-JP");

	// ClassLoader resource names do not start with '/'.
	static final String RESOURCE_PATH = "nlp4j/ipadic/" + VERSION + "/";

	private static final List<String> CSV_FILES = List.of("Adj.csv", "Adnominal.csv", "Adverb.csv", "Auxil.csv",
			"Conjunction.csv", "Filler.csv", "Interjection.csv", "Noun.adjv.csv", "Noun.adverbal.csv", "Noun.csv",
			"Noun.demonst.csv", "Noun.nai.csv", "Noun.name.csv", "Noun.number.csv", "Noun.org.csv", "Noun.others.csv",
			"Noun.place.csv", "Noun.proper.csv", "Noun.verbal.csv", "Others.csv", "Postp-col.csv", "Postp.csv",
			"Prefix.csv", "Suffix.csv", "Symbol.csv", "Verb.csv");

	private static final List<String> FILES = Stream.concat(CSV_FILES.stream(),
			Stream.of("char.def", "matrix.def", "unk.def", "dicrc", "AUTHORS", "README", "COPYING")).toList();

	private static final IpadicResources RESOURCES = new IpadicResources(Ipadic.class.getClassLoader(), RESOURCE_PATH,
			CHARSET, FILES);

	private Ipadic() {
	}

	/** Returns the upstream dictionary version (not the Maven version). */
	public static String version() {
		return VERSION;
	}

	/** Returns an immutable list of the original CSV resource names. */
	public static List<String> csvFiles() {
		return CSV_FILES;
	}

	/** Returns an immutable list of all expected resource names. */
	public static List<String> dictionaryFiles() {
		return FILES;
	}

	/** Returns the expected resource names that are missing. */
	public static List<String> missingFiles() {
		return RESOURCES.missingFiles();
	}

	/** Returns whether every expected dictionary resource is present. */
	public static boolean isAvailable() {
		return missingFiles().isEmpty();
	}

	/**
	 * Opens a known dictionary resource using the original character encoding. The
	 * caller must close the returned reader.
	 *
	 * @throws IllegalArgumentException if the name is not a known resource
	 * @throws IOException              if the resource cannot be opened
	 */
	public static BufferedReader openReader(String fileName) throws IOException {
		return RESOURCES.openReader(fileName);
	}

	/**
	 * Visits physical lines of every CSV file in dictionary order, without exposing
	 * file placement. Resources are closed after each file.
	 *
	 * <p>
	 * This method does not parse CSV columns or combine multiline records. Use a
	 * CSV parser when structured entries are required.
	 * </p>
	 */
	public static void forEachCsvLine(Consumer<? super String> consumer) throws IOException {
		RESOURCES.forEachLine(CSV_FILES, consumer);
	}

	/**
	 * Copies all original resources into a caller-owned directory without
	 * transcoding or overwriting existing files.
	 *
	 * <p>
	 * The caller owns the destination and is responsible for cleaning it up. An I/O
	 * failure may leave some of the newly copied files there.
	 * </p>
	 */
	public static void extractTo(Path directory) throws IOException {
		RESOURCES.extractTo(directory);
	}

	/**
	 * An adapter for a tokenizer or parser which reads a source dictionary from the
	 * supplied directory and character encoding.
	 */
	@FunctionalInterface
	public interface DictionaryLoader<T> {
		T load(Path directory, Charset charset) throws IOException;
	}

	/**
	 * Extracts the bundled dictionary into a temporary directory, calls the
	 * supplied loader, and removes the temporary directory on exit.
	 *
	 * <p>
	 * Only use this with loaders that fully read the dictionary before returning;
	 * the result must not depend on the extracted files later.
	 * </p>
	 *
	 * @see #extractTo(Path)
	 */
	public static <T> T load(DictionaryLoader<T> loader) throws IOException {
		return RESOURCES.load(loader);
	}
}
