package nlp4j.ipadic.example;

import nlp4j.ipadic.Ipadic;

/**
 * Reads the original dictionary from the classpath, decoding it internally.
 */
public class IpadicReadExample {

    public static void main(String[] args) throws Exception {
        System.out.println("IPADIC version: " + Ipadic.version());

        if (!Ipadic.isAvailable()) {
            throw new IllegalStateException("Missing files: " + Ipadic.missingFiles());
        }

        try (var reader = Ipadic.openReader("Noun.csv")) {
            reader.lines().limit(10).forEach(System.out::println);
        }
    }
}
