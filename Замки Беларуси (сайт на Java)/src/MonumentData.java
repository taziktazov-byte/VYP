import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Загружает данные о памятниках из TSV-файла web/data/monuments.tsv
 * и подбирает фотографии по соглашению об именовании: img/<id>-<n>.jpg
 *
 * Формат строки (разделитель — табуляция):
 * id, name, category, location, founded, status, short, desc, facts
 * Внутри полей: "\n" — перевод строки, " | " — разделитель фактов.
 */
public class MonumentData {

    public static List<Monument> load(Path tsvFile, Path imgDir) throws IOException {
        List<String> lines = Files.readAllLines(tsvFile, StandardCharsets.UTF_8);
        List<Monument> monuments = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("id\t")) {
                continue; // пропускаем пустые строки и заголовок
            }
            String[] f = line.split("\t", -1);
            if (f.length < 9) {
                continue;
            }
            String desc = f[7].replace("\\n", "\n");
            List<String> facts = new ArrayList<>(Arrays.asList(f[8].split(" \\| ")));
            monuments.add(new Monument(f[0], f[1], f[2], f[3], f[4], f[5], f[6], desc,
                    facts, findPhotos(imgDir, f[0])));
        }
        return Collections.unmodifiableList(monuments);
    }

    /** Находит все фото памятника: img/<id>-1.jpg, img/<id>-2.jpg, ... по порядку. */
    private static List<String> findPhotos(Path imgDir, String id) {
        List<String> photos = new ArrayList<>();
        if (!Files.isDirectory(imgDir)) {
            return photos;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(imgDir, id + "-*.jpg")) {
            List<Path> files = new ArrayList<>();
            stream.forEach(files::add);
            files.sort(Comparator.comparingInt(p -> {
                String name = p.getFileName().toString();
                String num = name.substring(id.length() + 1, name.length() - 4);
                return Integer.parseInt(num);
            }));
            for (Path p : files) {
                photos.add("img/" + p.getFileName());
            }
        } catch (IOException e) {
            // если папки нет — просто вернём пустой список
        }
        return photos;
    }

    /** Все категории в порядке следования в файле. */
    public static List<String> categories(List<Monument> monuments) {
        Set<String> cats = new LinkedHashSet<>();
        for (Monument m : monuments) {
            cats.add(m.getCategory());
        }
        return new ArrayList<>(cats);
    }

    /** Поиск по запросу и категории (null/blank — без фильтра). Без учёта регистра. */
    public static List<Monument> search(List<Monument> monuments, String query, String category) {
        String q = query == null ? "" : query.toLowerCase().trim();
        String cat = category == null ? "" : category.trim();
        List<Monument> result = new ArrayList<>();
        for (Monument m : monuments) {
            if (!cat.isEmpty() && !m.getCategory().equalsIgnoreCase(cat)) {
                continue;
            }
            if (q.isEmpty()) {
                result.add(m);
                continue;
            }
            String haystack = (m.getName() + " " + m.getLocation() + " " + m.getShortDesc()
                    + " " + m.getDescription() + " " + m.getStatus() + " " + m.getCategory()).toLowerCase();
            if (haystack.contains(q)) {
                result.add(m);
            }
        }
        return result;
    }
}
