package nlp4j.ipadic.example;

import java.util.Arrays;
import java.util.List;

import nlp4j.ipadic.Ipadic;
import opennlp.tools.tokenize.lattice.LatticeTokenizer;
import opennlp.tools.tokenize.lattice.MecabDictionary;
import opennlp.tools.tokenize.lattice.Morpheme;

/**
 * Apache OpenNLP 3.0 example. No dictionary path or charset at the call site.
 */
public class OpenNlpLatticeTokenizerExample {

    public static void main(String[] args) throws Exception {

        MecabDictionary dictionary = Ipadic.load(MecabDictionary::load);
        LatticeTokenizer tokenizer = new LatticeTokenizer(dictionary);

        String text = args.length == 0 ? "私は本を読みます。" : args[0];

        System.out.println(Arrays.toString(tokenizer.tokenize(text)));
        System.out.println("表層形\t開始\t終了\t品詞\t原形\t読み\t未知語");

        for (Morpheme m : tokenizer.analyze(text)) {
            List<String> features = m.features();
            System.out.printf("%s\t%d\t%d\t%s\t%s\t%s\t%b%n",
                    m.surface(),
                    m.span().getStart(),
                    m.span().getEnd(),
                    feature(features, 0),
                    feature(features, 6),
                    feature(features, 7),
                    m.unknown());
        }
    }

    private static String feature(List<String> features, int index) {
        return index < features.size() ? features.get(index) : "*";
    }
}
