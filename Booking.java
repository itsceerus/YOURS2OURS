public class Booking {
    private final int id;
    private final int resourceId;
    private final int userId;   // the person booking
    private final int ownerId;  // the person sharing
    private final String date;
    private final String time;
    private final String note;
    private String status = "pending"; // pending, completed, cancelled

    public Booking(int id, int resourceId, int userId, int ownerId, String date, String time, String note) {
        this.id = id;
        this.resourceId = resourceId;
        this.userId = userId;
        this.ownerId = ownerId;
        this.date = date;
        this.time = time;
        this.note = note;
    }

    public int getId() { return id; }
    public int getResourceId() { return resourceId; }
    public int getUserId() { return userId; }
    public int getOwnerId() { return ownerId; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getNote() { return note; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
