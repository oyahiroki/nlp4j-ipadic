package nlp4j.ipadic.example;

import java.nio.file.Path;
import nlp4j.ipadic.Ipadic;

/**
 * Exports original dictionary resources without transcoding.
 */
public class IpadicExportExample {

    public static void main(String[] args) throws Exception {
        Path target = args.length == 0
                ? Path.of("target/ipadic-export")
                : Path.of(args[0]);

        Ipadic.extractTo(target);
        System.out.println(target.toAbsolutePath());
    }
}
