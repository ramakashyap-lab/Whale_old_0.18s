import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class TextAnalyzer {

    private static final Set<String> STOP_WORDS = Set.of(
            // Articles
            "a","an","the",

            // Pronouns
            "i","me","my","mine","myself",
            "we","us","our","ours","ourselves",
            "you","your","yours","yourself","yourselves",
            "he","him","his","himself",
            "she","her","hers","herself",
            "it","its","itself",
            "they","them","their","theirs","themselves",
            "who","whom","whose","which","what",
            "this","that","these","those","there", "now", "then",

            // Prepositions
            "about","above","across","after","against","along","among","around","all","at",
            "before","behind","below","beneath","beside","between","beyond","by",
            "concerning","despite","down","during","except","from","in","inside","into",
            "like","near","of","off","on","onto","out","outside","over","past","since",
            "through","throughout","till","to","toward","under","underneath","up",
            "upon","with","within","without",

            // Conjunctions
            "and","as","or","but","nor","for","yet","so", "if",
            "although","because","unless","until","while","whereas","when","some","no",

            "am","is","are","was","were","be","been","being",
            "have","has","had","having",
            "do","does","did","doing",
            "can","could","may","might","must","not","shall","should","will","would"
    );

    public static void main(String[] args) throws IOException {
        long start = System.currentTimeMillis();

        //Ensure moby.txt is in the project root
        Path path = Paths.get("moby.txt");
        Map<String, Integer> wordCount = new HashMap<>();

        //Read file with ISO-8859-1 encoding
        try (Stream<String> lines = Files.lines(path, StandardCharsets.ISO_8859_1)) {

            //Replace hyphens with spaces (e.g., "sea-going" -> "sea going")
            lines.map(line -> line.replaceAll("-", " "))

                    //Convert to lowercase and remove everything that is not a-z or space
                    .map(line -> line.toLowerCase().replaceAll("[^a-z ]", ""))

                    //Split each line into words by whitespace
                    .map(line -> line.split("\\s+"))
                    .flatMap(Arrays::stream)

                    //Remove any blanks (caused by multiple spaces or empty strings)
                    .filter(word -> !word.isBlank())

                    //Remove possessive endings like "whale's" -> "whale"
                    .map(word -> word.endsWith("'s") ?
                            word.substring(0, word.length() - 2) : word)

                    //Skip stop words
                    .filter(word -> !STOP_WORDS.contains(word))

                    //Count occurrences
                    .forEach(word -> wordCount.merge(word, 1, Integer::sum));
        }

        //Total words
        int totalWords = wordCount.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("Total words (excluding stop words): " + totalWords);

        //Top 5 frequent words
        System.out.println("\nTop 5 frequent words:");
        wordCount.entrySet().stream()
                .sorted(Map.Entry.<String,Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .forEach(e -> System.out.println(e.getKey() + " -> " + e.getValue()));

        //Unique words (alphabetically, top 50)
        System.out.println("\nUnique words (top 50 alphabetically):");
        wordCount.keySet().stream()
                .sorted()
                .limit(50)
                .forEach(System.out::println);

        //Processing time
        long end = System.currentTimeMillis();
        BigDecimal diff = BigDecimal.valueOf(end-start);
        System.out.println("\nProcessing time: " +  diff.divide(BigDecimal.valueOf(1000)) + "s");
    }

}
