/*
 * Copyright (C) 2026 Hiroki OYA
 *
 * Licensed under the Apache License, Version 2.0
 */
package nlp4j.ipadic;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

final class RealDictionarySupport {

	private RealDictionarySupport() {
	}

	static void requireOrSkip() {
		boolean available = Ipadic.isAvailable();
		String message = "Install the original IPADIC files as described in README.md. " + "Missing: "
				+ Ipadic.missingFiles();

		if (Boolean.getBoolean("requireIpadic")) {
			assertTrue(available, message);
		} else {
			assumeTrue(available, message);
		}
	}
}
