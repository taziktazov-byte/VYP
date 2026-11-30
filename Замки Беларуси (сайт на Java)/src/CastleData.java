import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Загружает данные о замках из TSV-файла web/data/castles.tsv.
 *
 * Формат строки (разделитель — табуляция):
 * id, name, location, founded, status, image, short, desc, facts
 * Внутри полей: "\n" — перевод строки, " | " — разделитель фактов.
 */
public class CastleData {

    public static List<Castle> load(Path tsvFile) throws IOException {
        List<String> lines = Files.readAllLines(tsvFile, StandardCharsets.UTF_8);
        List<Castle> castles = new ArrayList<>();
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
            castles.add(new Castle(f[0], f[1], f[2], f[3], f[4], f[5], f[6], desc, facts));
        }
        return Collections.unmodifiableList(castles);
    }

    /** Поиск замков по запросу (по имени, локации и описанию, без учёта регистра). */
    public static List<Castle> search(List<Castle> castles, String query) {
        if (query == null || query.isBlank()) {
            return castles;
        }
        String q = query.toLowerCase().trim();
        List<Castle> result = new ArrayList<>();
        for (Castle c : castles) {
            String haystack = (c.getName() + " " + c.getLocation() + " " + c.getShortDesc()
                    + " " + c.getDescription() + " " + c.getStatus()).toLowerCase();
            if (haystack.contains(q)) {
                result.add(c);
            }
        }
        return result;
    }
}
