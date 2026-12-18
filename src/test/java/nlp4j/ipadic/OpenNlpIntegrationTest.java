/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.ipadic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import opennlp.tools.tokenize.lattice.LatticeTokenizer;
import opennlp.tools.tokenize.lattice.MecabDictionary;

class OpenNlpIntegrationTest {

	@BeforeAll
	static void checkDictionary() {
		RealDictionarySupport.requireOrSkip();
	}

	@Test
	void loadsAndTokenizesAfterTemporaryDirectoryWasRemoved() throws Exception {
		MecabDictionary dictionary = Ipadic.load(MecabDictionary::load);
		LatticeTokenizer tokenizer = new LatticeTokenizer(dictionary);

		String text = "私は本を読みます。";
		String[] tokens = tokenizer.tokenize(text);

		assertEquals(text, String.join("", tokens));
		assertTrue(Arrays.asList(tokens).contains("本"));
		assertFalse(tokenizer.analyze(text).isEmpty());
	}
}
