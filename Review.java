public class Review {
    private final int id;
    private final int bookingId;
    private final int reviewerId;
    private final int targetId;
    private final int rating;
    private final String comment;

    public Review(int id, int bookingId, int reviewerId, int targetId, int rating, String comment) {
        this.id = id;
        this.bookingId = bookingId;
        this.reviewerId = reviewerId;
        this.targetId = targetId;
        this.rating = rating;
        this.comment = comment;
    }

    public int getId() { return id; }
    public int getBookingId() { return bookingId; }
    public int getReviewerId() { return reviewerId; }
    public int getTargetId() { return targetId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
}
