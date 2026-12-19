
# NLP4J IPADIC

> [!IMPORTANT]
> This project has been renamed and is no longer
> actively maintained.
>
> Please use the new project:
>
> [nlp4j-dictionary-ja-ipadic](https://github.com/oyahiroki/nlp4j-dictionary-ja-ipadic)
>
> Existing releases remain available on Maven Central.
> All future releases will be published under the
> new artifactId.

## Maven Dependency (New Project)

```
<dependency>
    <groupId>org.nlp4j</groupId>
    <artifactId>nlp4j-dictionary-ja-ipadic</artifactId>
    <version>0.1.0.2</version>
</dependency>
```



---

---

---

---

---

---




# NLP4J IPADIC

**IPADIC dictionary resources and Java utilities for Japanese natural language processing.**

NLP4J IPADIC is a lightweight, engine-independent Java library that makes the original
IPADIC dictionary (version 2.7.0-20070801) available as classpath resources in a Maven
artifact.

It abstracts away dictionary file locations and character encoding, allowing applications
to use the dictionary without manually managing an external installation.

The library can be used with Apache OpenNLP 3.0's `LatticeTokenizer` or with other
Java applications that need access to IPADIC source dictionary data.

## Features

- Original IPADIC source dictionary resources, including CSV and definition files
- Transparent EUC-JP decoding when reading dictionary text
- Direct access to resources packaged inside a JAR
- Byte-for-byte extraction of dictionary resources to a local directory
- Temporary dictionary extraction for third-party dictionary loaders
- No external compile-time or runtime dependencies in the core library
- JUnit 5 unit tests, integration tests, and runnable Java examples
- Apache OpenNLP integration without requiring a hard-coded dictionary path or character encoding

## Requirements

- Java 21 or later
- Maven 3.9.x (for building from source)

The core library requires neither an installed MeCab executable nor a Python runtime.

## Maven Dependency

The Maven coordinates of the library are as follows:

```xml
<dependency>
    <groupId>org.nlp4j</groupId>
    <artifactId>nlp4j-ipadic</artifactId>
    <version>0.1.0.0</version>
</dependency>
```

The intended distribution artifact includes the original IPADIC dictionary files.
Once the artifact has been published to Maven Central, applications can use the
dependency above without separately downloading the dictionary. Before publication,
build and install the artifact locally as described in [Building from Source](#building-from-source).

## Quick Start

### Reading the Dictionary

The following example reads the first ten lines of `Noun.csv`. The library
handles the dictionary encoding internally.

```java
import nlp4j.ipadic.Ipadic;

public class IpadicReadExample {

    public static void main(String[] args) throws Exception {

        System.out.println(Ipadic.version());

        try (var reader = Ipadic.openReader("Noun.csv")) {
            reader.lines()
                  .limit(10)
                  .forEach(System.out::println);
        }
    }
}
```

### Checking Dictionary Availability

```java
System.out.println(Ipadic.version());
System.out.println(Ipadic.isAvailable());
System.out.println(Ipadic.missingFiles());
```

`version()` returns the upstream dictionary version rather than the Maven artifact version.
`missingFiles()` identifies any expected resources that have not been installed.
Availability checks confirm resource presence, not dictionary content integrity.

### Reading All CSV Lines

```java
Ipadic.forEachCsvLine(System.out::println);
```

This method visits the physical lines of all dictionary CSV files.
It does not parse individual CSV columns into structured dictionary entries.

### Extracting Dictionary Files

```java
import java.nio.file.Path;
import nlp4j.ipadic.Ipadic;

Ipadic.extractTo(Path.of("ipadic"));
```

The dictionary files are extracted without changing their encoding or contents.
Existing files are not overwritten. The destination directory is owned by the caller
and should be cleaned up when it is no longer needed. An I/O failure may leave a
partially extracted dictionary.

## Integration with Apache OpenNLP 3.0

NLP4J IPADIC can be combined with OpenNLP's dictionary-based Japanese tokenizer.

Add the following dependencies to your Maven project:

```xml
<dependencies>
    <dependency>
        <groupId>org.nlp4j</groupId>
        <artifactId>nlp4j-ipadic</artifactId>
        <version>0.1.0.0</version>
    </dependency>

    <dependency>
        <groupId>org.apache.opennlp</groupId>
        <artifactId>opennlp-runtime</artifactId>
        <version>3.0.0</version>
    </dependency>
</dependencies>
```

### Tokenization and Morphological Analysis

```java
import java.util.Arrays;
import java.util.List;

import nlp4j.ipadic.Ipadic;
import opennlp.tools.tokenize.lattice.LatticeTokenizer;
import opennlp.tools.tokenize.lattice.MecabDictionary;
import opennlp.tools.tokenize.lattice.Morpheme;

public class OpenNlpExample {

    public static void main(String[] args) throws Exception {

        MecabDictionary dictionary =
                Ipadic.load(MecabDictionary::load);

        LatticeTokenizer tokenizer =
                new LatticeTokenizer(dictionary);

        String text = "私は本を読みます。";

        // Tokenization
        System.out.println(
                Arrays.toString(tokenizer.tokenize(text)));

        // Morphological analysis
        for (Morpheme m : tokenizer.analyze(text)) {

            List<String> features = m.features();

            System.out.printf(
                    "%s\t%s\t%s\t%s%n",
                    m.surface(),
                    feature(features, 0),  // Part of speech
                    feature(features, 6),  // Base form
                    feature(features, 7)   // Reading
            );
        }
    }

    private static String feature(List<String> features, int index) {
        return index < features.size() ? features.get(index) : "*";
    }
}
```

The dictionary is loaded with a single line of code:

```java
MecabDictionary dictionary = Ipadic.load(MecabDictionary::load);
```

The caller does not need to specify the location of the dictionary files or their
original EUC-JP encoding.

`Ipadic.load()` extracts the dictionary into a temporary directory, passes its
path and character encoding to the supplied loader, and removes the directory
when the loader finishes, including when the loader throws an exception.

**Only use this method with loaders that fully read the dictionary before returning.**
For a loader that requires continued access to the files, use `Ipadic.extractTo()`
and retain the extracted directory for as long as needed.

The core library does not depend on OpenNLP. In this project, OpenNLP is declared
with test scope for the integration test and examples.

## API Reference

| Method | Description |
|---|---|
| `Ipadic.version()` | Returns the upstream IPADIC version. |
| `Ipadic.isAvailable()` | Checks whether all expected dictionary resources are present. |
| `Ipadic.missingFiles()` | Returns the names of missing dictionary resources. |
| `Ipadic.csvFiles()` | Returns the list of dictionary CSV files. |
| `Ipadic.dictionaryFiles()` | Returns the list of all expected dictionary files. |
| `Ipadic.openReader(String)` | Opens a dictionary file as a buffered reader with automatic EUC-JP decoding. |
| `Ipadic.forEachCsvLine(Consumer)` | Visits each physical line of all CSV files. |
| `Ipadic.extractTo(Path)` | Extracts the original dictionary resources without overwriting files. |
| `Ipadic.load(DictionaryLoader)` | Supplies an extracted dictionary and its character encoding to an eager loader. |

## Building from Source

### 1. Prepare the Dictionary Resources

A source-only project archive may not include the original dictionary files.
If the resources are missing, download and extract the official
`mecab-ipadic-2.7.0-20070801` distribution:

- [MeCab project](https://taku910.github.io/mecab/)
- [IPADIC 2.7.0-20070801 download](https://sourceforge.net/projects/mecab/files/mecab-ipadic/2.7.0-20070801/)

Copy the following files into
`src/main/resources/nlp4j/ipadic/2.7.0-20070801/`:

- All 26 dictionary CSV files
- `char.def`, `matrix.def`, and `unk.def`
- `dicrc`
- `AUTHORS`, `README`, and `COPYING`

Preserve the original file names, byte contents, character encoding, and line endings.
Do not nest the extracted dictionary directory inside the resource directory.
No conversion to UTF-8 is required. Maven resource filtering is disabled to preserve
the original dictionary files.

### 2. Run the Unit Tests

```bash
mvn clean test
```

The unit tests use synthetic EUC-JP test data and do not require the actual IPADIC
dictionary. Integration tests are skipped if required dictionary resources have
not been installed.

### 3. Build and Run the Integration Tests

Once all dictionary resources are available, run:

```bash
mvn -Pwith-ipadic clean verify
```

The `with-ipadic` profile requires all dictionary resources to be present and enables
strict verification through the integration tests. The equivalent command is:

```bash
mvn -DrequireIpadic=true clean verify
```

The generated artifact is:

```text
target/nlp4j-ipadic-0.1.0.0.jar
```

Inspect the JAR to confirm that the CSV files, definition files, and original
dictionary license are included:

```bash
jar tf target/nlp4j-ipadic-0.1.0.0.jar
```

### 4. Install Locally

```bash
mvn -Pwith-ipadic clean install
```

Do not distribute a dictionary-less JAR produced by running the default packaging
command against an incomplete source tree. Before publishing, verify that the
artifact contains the dictionary data and original license notices.

## Project Structure

```text
nlp4j-ipadic/
├── pom.xml
├── README.md
├── LICENSE
├── NOTICE
└── src/
    ├── main/
    │   ├── java/nlp4j/ipadic/
    │   │   ├── Ipadic.java
    │   │   ├── IpadicResources.java
    │   │   └── package-info.java
    │   └── resources/
    │       ├── META-INF/
    │       │   ├── LICENSE
    │       │   └── NOTICE
    │       └── nlp4j/ipadic/2.7.0-20070801/
    └── test/
        └── java/nlp4j/ipadic/
            ├── IpadicTest.java
            ├── IpadicIntegrationTest.java
            ├── OpenNlpIntegrationTest.java
            ├── RealDictionarySupport.java
            └── example/
                ├── IpadicReadExample.java
                ├── IpadicExportExample.java
                └── OpenNlpLatticeTokenizerExample.java
```

## Running Examples in Eclipse

1. Select **File > Import > Maven > Existing Maven Projects**.
2. Select the project directory and use JavaSE-21.
3. Confirm that all required IPADIC resources are available.
4. Open an example class under `src/test/java/nlp4j/ipadic/example/`.
5. Select **Run As > Java Application**.

| Example | Description |
|---|---|
| `IpadicReadExample` | Reads dictionary CSV resources with automatic character decoding. |
| `IpadicExportExample` | Extracts the original dictionary files to a local directory. |
| `OpenNlpLatticeTokenizerExample` | Runs Japanese morphological analysis and displays POS, base forms, readings, and offsets. |

## Tests

| Test class | Purpose |
|---|---|
| `IpadicTest` | Tests resource discovery, EUC-JP decoding, byte-preserving extraction, error handling, and temporary directory cleanup using synthetic data. |
| `IpadicIntegrationTest` | Verifies that the actual IPADIC CSV files can be opened and the resources can be extracted. |
| `OpenNlpIntegrationTest` | Loads the real dictionary into OpenNLP and performs Japanese tokenization and morphological analysis. |

The initial template was checked using Java 21 and a synthetic dictionary packaged
as a test JAR. Maven's full JUnit test suite and integration with the original
dictionary and OpenNLP have not yet been verified in the template-generation
environment. Run the integration tests before releasing the artifact.

## Design Philosophy

NLP4J IPADIC separates linguistic resources from the NLP engine that consumes them.

By distributing dictionary data and resource-access utilities independently,
different Java NLP libraries can work with the same dictionary source without
duplicating resource-loading code.

IPADIC is the original 2007 dictionary snapshot, not a continuously updated
lexicon. New terms, proper nouns, and domain-specific vocabulary can be handled
separately by extended dictionaries or user dictionaries in the consuming application.

## License

The Java utility code, tests, and examples are licensed under the
[Apache License, Version 2.0](LICENSE).

The original IPADIC dictionary data remains subject to the original NAIST / ICOT
license terms. These data are not relicensed under the Apache License.

When redistributing IPADIC resources, preserve the original `COPYING` file,
copyright notices, and required warranty disclaimers. See [NOTICE](NOTICE) for
the distinction between the code and dictionary data.

## References

- [MeCab](https://taku910.github.io/mecab/)
- [IPADIC source distribution](https://sourceforge.net/projects/mecab/files/mecab-ipadic/2.7.0-20070801/)
- [IPADIC original license](https://sources.debian.org/src/mecab-ipadic/2.7.0-20070801%2Bmain-2.1/COPYING)
- [Apache OpenNLP](https://opennlp.apache.org/)
- [OpenNLP MeCab dictionary documentation](https://github.com/apache/opennlp/blob/main/dev/README-mecab-dictionaries.md)
- [NLP4J](https://nlp4j.org/)
