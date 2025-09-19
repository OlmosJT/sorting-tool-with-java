package sorting;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Main {

    public static void main(final String[] args) {
        String dataType = "word";
        String sortingType = "natural";
        String inputFile = null;
        String outputFile = null;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-sortingType":
                    if (i + 1 >= args.length || args[i + 1].startsWith("-")) {
                        System.out.println("No sorting type defined!");
                        return;
                    }
                    sortingType = args[i + 1];
                    i++;
                    break;
                case "-dataType":
                    if (i + 1 >= args.length || args[i + 1].startsWith("-")) {
                        System.out.println("No data type defined!");
                        return;
                    }
                    dataType = args[i + 1];
                    i++;
                    break;
                case "-inputFile":
                    if (i + 1 < args.length) {
                        inputFile = args[i + 1];
                        i++;
                    }
                    break;
                case "-outputFile":
                    if (i + 1 < args.length) {
                        outputFile = args[i + 1];
                        i++;
                    }
                    break;
                default:
                    if (arg.startsWith("-")) {
                        System.out.printf("\"%s\" is not a valid parameter. It will be skipped.\n", arg);
                    }
                    break;
            }
        }

        Scanner scanner = null;
        PrintWriter writer = null;

        try {
            scanner = inputFile == null ? new Scanner(System.in) : new Scanner(new File(inputFile));
            writer = outputFile == null ? new PrintWriter(System.out) : new PrintWriter(outputFile);

            switch (dataType) {
                case "long":
                    process(readLongs(scanner), sortingType, "numbers", writer);
                    break;
                case "line":
                    process(readLines(scanner), sortingType, "lines", writer);
                    break;
                case "word":
                default:
                    process(readWords(scanner), sortingType, "words", writer);
                    break;
            }

        } catch (FileNotFoundException e) {
            System.out.println("Error: Input file not found.");
        } finally {
            if (scanner != null) {
                scanner.close();
            }
            if (writer != null) {
                writer.flush();
                if (outputFile != null) {
                    writer.close();
                }
            }
        }
    }

    private static <T extends Comparable<T>> void process(List<T> data, String sortingType, String elementTypeName, PrintWriter writer) {
        writer.printf("Total %s: %d.\n", elementTypeName, data.size());

        if ("byCount".equals(sortingType)) {
            Map<T, Long> counts = data.stream()
                    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

            counts.entrySet().stream()
                    .sorted(Map.Entry.<T, Long>comparingByValue()
                            .thenComparing(Map.Entry.comparingByKey()))
                    .forEach(entry -> {
                        long count = entry.getValue();
                        T element = entry.getKey();
                        int percentage = (int) Math.round((double) count * 100 / data.size());
                        writer.printf("%s: %d time(s), %d%%\n", element.toString(), count, percentage);
                    });
        } else {
            Collections.sort(data);
            writer.print("Sorted data:");

            if ("lines".equals(elementTypeName)) {
                writer.println();
                data.forEach(writer::println);
            } else {
                String result = data.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(" "));
                writer.println(" " + result);
            }
        }
    }

    private static List<Long> readLongs(Scanner scanner) {
        List<Long> numbers = new ArrayList<>();
        while (scanner.hasNext()) {
            String token = scanner.next();
            try {
                numbers.add(Long.parseLong(token));
            } catch (NumberFormatException e) {
                System.out.printf("\"%s\" is not a long. It will be skipped.\n", token);
            }
        }
        return numbers;
    }

    private static List<String> readLines(Scanner scanner) {
        List<String> lines = new ArrayList<>();
        while (scanner.hasNextLine()) {
            lines.add(scanner.nextLine());
        }
        return lines;
    }

    private static List<String> readWords(Scanner scanner) {
        List<String> words = new ArrayList<>();
        while (scanner.hasNext()) {
            words.add(scanner.next());
        }
        return words;
    }
}