/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.ipadic;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Integration tests run only when the user installs the real dictionary. The
 * with-ipadic profile makes it mandatory.
 */
class IpadicIntegrationTest {

	@BeforeAll
	static void checkDictionary() {
		RealDictionarySupport.requireOrSkip();
	}

	@Test
	void everyCsvCanBeOpened() throws Exception {
		for (String name : Ipadic.csvFiles()) {
			try (var reader = Ipadic.openReader(name)) {
				assertNotNull(reader.readLine(), name);
			}
		}
	}

	@Test
	void extractsAllFiles(@TempDir Path directory) throws Exception {
		Ipadic.extractTo(directory);
		for (String name : Ipadic.dictionaryFiles()) {
			assertTrue(Files.isRegularFile(directory.resolve(name)), name);
		}
		assertTrue(Files.size(directory.resolve("matrix.def")) > 0);
	}
}
