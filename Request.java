public class Request {
    private final int id;
    private final int userId;
    private final String type;
    private final String title;
    private final String description;

    public Request(int id, int userId, String type, String title, String description) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.description = description;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
}
