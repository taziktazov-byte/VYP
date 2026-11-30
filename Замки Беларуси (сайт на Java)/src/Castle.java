import java.util.List;

/**
 * Модель данных одного замка Беларуси.
 */
public class Castle {
    private final String id;          // короткий идентификатор (mir, nesvizh, ...)
    private final String name;        // название
    private final String location;    // где находится
    private final String founded;     // год постройки / век
    private final String status;      // текущий статус (музей, руины, ЮНЕСКО)
    private final String image;       // путь к фото относительно /img
    private final String shortDesc;   // краткое описание для карточки
    private final String description; // полное описание (абзацы через \n)
    private final List<String> facts; // интересные факты

    public Castle(String id, String name, String location, String founded,
                  String status, String image, String shortDesc,
                  String description, List<String> facts) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.founded = founded;
        this.status = status;
        this.image = image;
        this.shortDesc = shortDesc;
        this.description = description;
        this.facts = facts;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getFounded() { return founded; }
    public String getStatus() { return status; }
    public String getImage() { return image; }
    public String getShortDesc() { return shortDesc; }
    public String getDescription() { return description; }
    public List<String> getFacts() { return facts; }
}
