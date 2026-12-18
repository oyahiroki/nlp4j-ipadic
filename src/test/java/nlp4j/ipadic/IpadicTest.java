/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.ipadic;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.Charset;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests use synthetic Japanese text only, not any real IPADIC entries.
 */
class IpadicTest {

	private static final Charset EUC_JP = Charset.forName("EUC-JP");
	private static final String TEST_TEXT = "試験用の文字列";
	private static final byte[] TEST_BYTES = (TEST_TEXT + "\n").getBytes(EUC_JP);

	@TempDir
	Path work;
	private URLClassLoader fixtureLoader;
	private IpadicResources fixture;
	private Path fixtureDir;

	@BeforeEach
	void setUp() throws IOException {
		Path root = Files.createDirectory(work.resolve("fixture"));
		fixtureDir = root.resolve(Ipadic.RESOURCE_PATH);
		Files.createDirectories(fixtureDir);

		for (String name : Ipadic.dictionaryFiles()) {
			Files.write(fixtureDir.resolve(name), TEST_BYTES);
		}

		fixtureLoader = new URLClassLoader(new URL[] { root.toUri().toURL() }, null);

		fixture = new IpadicResources(fixtureLoader, Ipadic.RESOURCE_PATH, EUC_JP, Ipadic.dictionaryFiles());
	}

	@AfterEach
	void tearDown() throws IOException {
		if (fixtureLoader != null) {
			fixtureLoader.close();
		}
	}

	@Test
	void dictionaryMetadata() {
		assertEquals("2.7.0-20070801", Ipadic.version());
		assertEquals(26, Ipadic.csvFiles().size());
		assertEquals(33, Ipadic.dictionaryFiles().size());
		assertTrue(Ipadic.dictionaryFiles().contains("matrix.def"));
		assertTrue(Ipadic.dictionaryFiles().contains("COPYING"));
		assertThrows(UnsupportedOperationException.class, () -> Ipadic.csvFiles().add("invalid.csv"));
	}

	@Test
	void readsEucJpWithoutCallerSpecifyingEncoding() throws IOException {
		try (var reader = fixture.openReader("Noun.csv")) {
			assertEquals(TEST_TEXT, reader.readLine());
			assertNull(reader.readLine());
		}
	}

	@Test
	void visitsAllCsvFiles() throws IOException {
		List<String> lines = new ArrayList<>();
		fixture.forEachLine(Ipadic.csvFiles(), lines::add);
		assertEquals(26, lines.size());
		assertTrue(lines.stream().allMatch(TEST_TEXT::equals));
	}

	@Test
	void rejectsUnrecognizedFileName() {
		assertThrows(IllegalArgumentException.class, () -> fixture.openReader("../secret.txt"));
	}

	@Test
	void reportsMissingResource() throws IOException {
		Files.delete(fixtureDir.resolve("matrix.def"));
		assertEquals(List.of("matrix.def"), fixture.missingFiles());
		assertThrows(FileNotFoundException.class, () -> fixture.openReader("matrix.def"));
		Path target = work.resolve("missing");
		assertThrows(FileNotFoundException.class, () -> fixture.extractTo(target));
		assertFalse(Files.exists(target));
	}

	@Test
	void extractsAllBytesUnchanged() throws IOException {
		Path target = work.resolve("extracted");
		fixture.extractTo(target);
		for (String name : Ipadic.dictionaryFiles()) {
			assertArrayEquals(TEST_BYTES, Files.readAllBytes(target.resolve(name)));
		}
	}

	@Test
	void refusesToOverwriteAnyExistingFile() throws IOException {
		Path target = Files.createDirectory(work.resolve("existing"));
		Path existingFile = target.resolve("matrix.def");
		Files.writeString(existingFile, "keep");
		assertThrows(FileAlreadyExistsException.class, () -> fixture.extractTo(target));
		assertEquals("keep", Files.readString(existingFile));
		assertFalse(Files.exists(target.resolve("Adj.csv")));
	}

	@Test
	void passesCharsetAndDirectoryAndDeletesAfterSuccess() throws IOException {
		AtomicReference<Path> extractedDir = new AtomicReference<>();
		String result = fixture.load((path, charset) -> {
			extractedDir.set(path);
			assertEquals(EUC_JP, charset);
			return Files.readString(path.resolve("Noun.csv"), charset).strip();
		});

		assertEquals(TEST_TEXT, result);
		assertFalse(Files.exists(extractedDir.get()));
	}

	@Test
	void deletesTemporaryDirectoryAfterLoaderFails() {
		AtomicReference<Path> extractedDir = new AtomicReference<>();
		IOException error = assertThrows(IOException.class, () -> fixture.load((path, charset) -> {
			extractedDir.set(path);
			throw new IOException("loader test");
		}));
		assertEquals("loader test", error.getMessage());
		assertNotNull(extractedDir.get());
		assertFalse(Files.exists(extractedDir.get()));
	}

	@Test
	void rejectsMalformedEncodingInsteadOfSubstituting() throws IOException {
		// A single incomplete EUC-JP lead byte.
		Files.write(fixtureDir.resolve("Noun.csv"), new byte[] { (byte) 0xA4 });
		try (var reader = fixture.openReader("Noun.csv")) {
			assertThrows(IOException.class, reader::readLine);
		}
	}
}
