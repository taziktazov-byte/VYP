import java.util.List;

/**
 * Модель данных одного памятника Республики Беларусь.
 */
public class Monument {
    private final String id;          // короткий идентификатор (mir, nesvizh, ...)
    private final String name;        // название
    private final String category;    // категория (Замки и дворцы, Крепости, ...)
    private final String location;    // где находится
    private final String founded;     // год постройки / век
    private final String status;      // текущий статус (музей, руины, ЮНЕСКО)
    private final String shortDesc;   // краткое описание для карточки
    private final String description; // полное описание (абзацы через \n)
    private final List<String> facts; // интересные факты
    private final List<String> photos; // пути к фото: img/<id>-1.jpg, img/<id>-2.jpg, ...

    public Monument(String id, String name, String category, String location, String founded,
                    String status, String shortDesc, String description,
                    List<String> facts, List<String> photos) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.location = location;
        this.founded = founded;
        this.status = status;
        this.shortDesc = shortDesc;
        this.description = description;
        this.facts = facts;
        this.photos = photos;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public String getFounded() { return founded; }
    public String getStatus() { return status; }
    public String getShortDesc() { return shortDesc; }
    public String getDescription() { return description; }
    public List<String> getFacts() { return facts; }
    public List<String> getPhotos() { return photos; }
    /** Первое фото — обложка карточки. */
    public String getCover() { return photos.isEmpty() ? "img/no-photo.jpg" : photos.get(0); }
}
