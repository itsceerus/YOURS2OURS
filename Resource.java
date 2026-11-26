/** Abstraction + Inheritance: common base for everything that can be shared. */
public abstract class Resource {
    private final int id;
    private final int ownerId;
    private final String title;
    private final String description;
    private final String mode;   // offer, exchange, lend, donate
    private final String detail; // type-specific value (level, size, condition, quantity)

    protected Resource(int id, int ownerId, String title, String description, String mode, String detail) {
        this.id = id;
        this.ownerId = ownerId;
        this.title = title;
        this.description = description;
        this.mode = mode;
        this.detail = detail;
    }

    public int getId() { return id; }
    public int getOwnerId() { return ownerId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getMode() { return mode; }
    public String getDetail() { return detail; }

    public abstract String getType();
    protected abstract String detailLabel();

    /** Polymorphism: each resource type describes its own specifics. */
    public String displayDetails() {
        return detail.isEmpty() ? "" : detailLabel() + ": " + detail;
    }
}
