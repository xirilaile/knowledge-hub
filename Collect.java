import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class Collect {
    static String encode(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("Collect INPUT_DIR NEW_INDEX");
        Path root = Paths.get(args[0]), output = Paths.get(args[1]);
        if (!Files.isDirectory(root) || !args[1].endsWith(".tsv"))
            throw new IllegalArgumentException("expected directory and .tsv file");
        List<Path> files = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(p -> Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS))
                 .filter(p -> p.toString().matches("(?i).*\\.(txt|md)$")).sorted().forEach(files::add);
        }
        int total = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8,
                                                             StandardOpenOption.CREATE_NEW)) {
            for (Path file : files) {
                if (Files.size(file) > 4194304) throw new IOException("file too large " + file);
                String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                int section = 0;
                for (String part : content.split("\\R\\s*\\R")) {
                    if (part.trim().isEmpty()) continue;
                    String path = root.relativize(file).toString().replace('\\','/');
                    writer.write(encode(path) + "\t" + (++section) + "\t" + encode(part.trim()));
                    writer.newLine();
                    total++;
                }
            }
        } catch (FileAlreadyExistsException e) { throw e; }
        catch (IOException e) { throw new IOException("index incomplete; use a new output file", e); }
        System.out.printf("files=%d paragraphs=%d%n", files.size(), total);
    }
}
