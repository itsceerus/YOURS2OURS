import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

/** In-memory data and all business rules/validation. Methods return JSON strings. */
public class Store {

    public static class ApiException extends RuntimeException {
        public final int status;
        public ApiException(int status, String message) { super(message); this.status = status; }
    }

    private static final Set<String> TYPES = Set.of("skill", "space", "amenity", "supply");
    private static final Set<String> MODES = Set.of("offer", "exchange", "lend", "donate");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Set<String> STOP = Set.of("the", "and", "for", "with", "need", "needs", "want", "looking",
            "help", "some", "any", "can", "who", "has", "have", "from", "this", "that", "your", "you", "our",
            "are", "please", "borrow", "lend", "share");

    private final List<User> users = new ArrayList<>();
    private final List<Resource> resources = new ArrayList<>();
    private final List<Request> requests = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private final List<Review> reviews = new ArrayList<>();

    // ---------- validation helpers ----------

    private static String text(Map<String, String> m, String key, String label, int max, boolean required) {
        String v = m.getOrDefault(key, "").trim();
        if (required && v.isEmpty()) throw new ApiException(400, label + " is required.");
        if (v.length() > max) throw new ApiException(400, label + " must be " + max + " characters or fewer.");
        return v;
    }

    private static int number(Map<String, String> m, String key, String label) {
        try {
            return Integer.parseInt(m.getOrDefault(key, "").trim());
        } catch (NumberFormatException e) {
            throw new ApiException(400, label + " is invalid.");
        }
    }

    private User findUser(int id) {
        for (User u : users) if (u.getId() == id) return u;
        throw new ApiException(404, "User not found.");
    }

    private Resource findResource(int id) {
        for (Resource r : resources) if (r.getId() == id) return r;
        throw new ApiException(404, "Resource not found.");
    }

    private Booking findBooking(int id) {
        for (Booking b : bookings) if (b.getId() == id) return b;
        throw new ApiException(404, "Booking not found.");
    }

    private double average(int userId) {
        int sum = 0, n = 0;
        for (Review r : reviews) if (r.getTargetId() == userId) { sum += r.getRating(); n++; }
        return n == 0 ? 0 : Math.round(sum * 10.0 / n) / 10.0;
    }

    private int reviewCount(int userId) {
        int n = 0;
        for (Review r : reviews) if (r.getTargetId() == userId) n++;
        return n;
    }

    // ---------- JSON builders ----------

    private String userJson(User u) {
        return "{\"id\":" + u.getId() + ",\"name\":" + Json.str(u.getName()) + ",\"email\":" + Json.str(u.getEmail())
                + ",\"location\":" + Json.str(u.getLocation()) + ",\"bio\":" + Json.str(u.getBio())
                + ",\"avgRating\":" + average(u.getId()) + ",\"reviewCount\":" + reviewCount(u.getId()) + "}";
    }

    private String resourceJson(Resource r) {
        User o = findUser(r.getOwnerId());
        return "{\"id\":" + r.getId() + ",\"type\":" + Json.str(r.getType()) + ",\"title\":" + Json.str(r.getTitle())
                + ",\"description\":" + Json.str(r.getDescription()) + ",\"mode\":" + Json.str(r.getMode())
                + ",\"detail\":" + Json.str(r.getDetail()) + ",\"details\":" + Json.str(r.displayDetails())
                + ",\"ownerId\":" + o.getId() + ",\"ownerName\":" + Json.str(o.getName())
                + ",\"ownerLocation\":" + Json.str(o.getLocation()) + ",\"ownerRating\":" + average(o.getId())
                + ",\"ownerReviews\":" + reviewCount(o.getId()) + "}";
    }

    private String requestJson(Request r) {
        User u = findUser(r.getUserId());
        return "{\"id\":" + r.getId() + ",\"type\":" + Json.str(r.getType()) + ",\"title\":" + Json.str(r.getTitle())
                + ",\"description\":" + Json.str(r.getDescription()) + ",\"userId\":" + u.getId()
                + ",\"userName\":" + Json.str(u.getName()) + ",\"userLocation\":" + Json.str(u.getLocation()) + "}";
    }

    private boolean reviewed(int bookingId) {
        for (Review r : reviews) if (r.getBookingId() == bookingId) return true;
        return false;
    }

    private String bookingJson(Booking b) {
        Resource r = findResource(b.getResourceId());
        return "{\"id\":" + b.getId() + ",\"resourceId\":" + r.getId() + ",\"resourceTitle\":" + Json.str(r.getTitle())
                + ",\"type\":" + Json.str(r.getType()) + ",\"userId\":" + b.getUserId()
                + ",\"userName\":" + Json.str(findUser(b.getUserId()).getName()) + ",\"ownerId\":" + b.getOwnerId()
                + ",\"ownerName\":" + Json.str(findUser(b.getOwnerId()).getName())
                + ",\"date\":" + Json.str(b.getDate()) + ",\"time\":" + Json.str(b.getTime())
                + ",\"note\":" + Json.str(b.getNote()) + ",\"status\":" + Json.str(b.getStatus())
                + ",\"reviewed\":" + reviewed(b.getId()) + "}";
    }

    private String reviewJson(Review r) {
        Booking b = findBooking(r.getBookingId());
        return "{\"id\":" + r.getId() + ",\"bookingId\":" + b.getId()
                + ",\"resourceTitle\":" + Json.str(findResource(b.getResourceId()).getTitle())
                + ",\"reviewerName\":" + Json.str(findUser(r.getReviewerId()).getName())
                + ",\"targetId\":" + r.getTargetId() + ",\"rating\":" + r.getRating()
                + ",\"comment\":" + Json.str(r.getComment()) + "}";
    }

    // ---------- users ----------

    public synchronized String listUsers() {
        List<String> out = new ArrayList<>();
        for (User u : users) out.add(userJson(u));
        return Json.array(out);
    }

    public synchronized String getUser(int id) { return userJson(findUser(id)); }

    public synchronized String createUser(Map<String, String> m) {
        String name = text(m, "name", "Name", 60, true);
        String email = text(m, "email", "Email", 100, true).toLowerCase();
        if (!EMAIL.matcher(email).matches()) throw new ApiException(400, "Enter a valid email address.");
        for (User u : users) if (u.getEmail().equals(email)) throw new ApiException(409, "That email is already registered.");
        String location = text(m, "location", "Location", 80, true);
        String bio = text(m, "bio", "Bio", 300, false);
        User u = new User(users.size() + 1, name, email, location, bio);
        users.add(u);
        return userJson(u);
    }

    public synchronized String updateUser(int id, Map<String, String> m) {
        User u = findUser(id);
        u.updateProfile(text(m, "name", "Name", 60, true), text(m, "location", "Location", 80, true),
                text(m, "bio", "Bio", 300, false));
        return userJson(u);
    }

    // ---------- resources ----------

    public synchronized String listResources(String type, String q, String ownerId) {
        String query = q == null ? "" : q.trim().toLowerCase();
        List<String> out = new ArrayList<>();
        for (int i = resources.size() - 1; i >= 0; i--) {
            Resource r = resources.get(i);
            if (type != null && !type.isEmpty() && !r.getType().equals(type)) continue;
            if (ownerId != null && !ownerId.isEmpty() && !String.valueOf(r.getOwnerId()).equals(ownerId)) continue;
            if (!query.isEmpty()) {
                String hay = (r.getTitle() + " " + r.getDescription() + " " + r.getDetail() + " "
                        + findUser(r.getOwnerId()).getLocation()).toLowerCase();
                if (!hay.contains(query)) continue;
            }
            out.add(resourceJson(r));
        }
        return Json.array(out);
    }

    public synchronized String createResource(Map<String, String> m) {
        User owner = findUser(number(m, "ownerId", "Owner"));
        String type = text(m, "type", "Type", 20, true);
        if (!TYPES.contains(type)) throw new ApiException(400, "Type must be skill, space, amenity, or supply.");
        String mode = text(m, "mode", "Sharing mode", 20, true);
        if (!MODES.contains(mode)) throw new ApiException(400, "Sharing mode must be offer, exchange, lend, or donate.");
        String title = text(m, "title", "Title", 80, true);
        String description = text(m, "description", "Description", 500, true);
        String detail = text(m, "detail", "Details", 100, false);
        int id = resources.size() + 1;
        Resource r;
        switch (type) {
            case "skill": r = new Skill(id, owner.getId(), title, description, mode, detail); break;
            case "space": r = new Space(id, owner.getId(), title, description, mode, detail); break;
            case "amenity": r = new Amenity(id, owner.getId(), title, description, mode, detail); break;
            default: r = new Supply(id, owner.getId(), title, description, mode, detail);
        }
        resources.add(r);
        return resourceJson(r);
    }

    // ---------- requests ----------

    public synchronized String listRequests(String type) {
        List<String> out = new ArrayList<>();
        for (int i = requests.size() - 1; i >= 0; i--) {
            Request r = requests.get(i);
            if (type != null && !type.isEmpty() && !r.getType().equals(type)) continue;
            out.add(requestJson(r));
        }
        return Json.array(out);
    }

    public synchronized String createRequest(Map<String, String> m) {
        User u = findUser(number(m, "userId", "User"));
        String type = text(m, "type", "Type", 20, true);
        if (!TYPES.contains(type)) throw new ApiException(400, "Type must be skill, space, amenity, or supply.");
        Request r = new Request(requests.size() + 1, u.getId(), type, text(m, "title", "Title", 80, true),
                text(m, "description", "Description", 500, true));
        requests.add(r);
        return requestJson(r);
    }

    // ---------- matching ----------

    private static Set<String> words(String s) {
        Set<String> out = new HashSet<>();
        for (String w : s.toLowerCase().split("[^a-z0-9]+")) {
            if (w.length() >= 3 && !STOP.contains(w)) out.add(w);
        }
        return out;
    }

    private static boolean overlaps(String a, String b) {
        Set<String> wb = words(b);
        for (String w : words(a)) if (wb.contains(w)) return true;
        return false;
    }

    public synchronized String matches(int userId) {
        findUser(userId);
        List<String> out = new ArrayList<>();
        for (Request req : requests) {
            for (Resource res : resources) {
                if (!req.getType().equals(res.getType()) || req.getUserId() == res.getOwnerId()) continue;
                if (!overlaps(req.getTitle(), res.getTitle() + " " + res.getDescription())) continue;
                String direction;
                if (req.getUserId() == userId) direction = "for-your-request";
                else if (res.getOwnerId() == userId) direction = "your-offer-fits";
                else continue;
                out.add("{\"direction\":" + Json.str(direction) + ",\"request\":" + requestJson(req)
                        + ",\"resource\":" + resourceJson(res) + "}");
            }
        }
        return Json.array(out);
    }

    // ---------- bookings ----------

    public synchronized String listBookings(int userId) {
        findUser(userId);
        List<String> out = new ArrayList<>();
        for (int i = bookings.size() - 1; i >= 0; i--) {
            Booking b = bookings.get(i);
            if (b.getUserId() == userId || b.getOwnerId() == userId) out.add(bookingJson(b));
        }
        return Json.array(out);
    }

    public synchronized String createBooking(Map<String, String> m) {
        Resource res = findResource(number(m, "resourceId", "Resource"));
        User user = findUser(number(m, "userId", "User"));
        if (user.getId() == res.getOwnerId()) throw new ApiException(400, "You cannot book your own resource.");
        String date = text(m, "date", "Date", 10, true);
        String time = text(m, "time", "Time", 5, true);
        try {
            if (LocalDate.parse(date).isBefore(LocalDate.now())) throw new ApiException(400, "Date cannot be in the past.");
            LocalTime.parse(time);
        } catch (DateTimeParseException e) {
            throw new ApiException(400, "Enter a valid date (YYYY-MM-DD) and time (HH:MM).");
        }
        String note = text(m, "note", "Note", 200, false);
        for (Booking b : bookings) {
            if (b.getResourceId() == res.getId() && b.getDate().equals(date) && b.getTime().equals(time)
                    && b.getStatus().equals("pending")) {
                throw new ApiException(409, "That date and time is already booked. Please choose another.");
            }
        }
        Booking b = new Booking(bookings.size() + 1, res.getId(), user.getId(), res.getOwnerId(), date, time, note);
        bookings.add(b);
        return bookingJson(b);
    }

    public synchronized String setBookingStatus(int id, Map<String, String> m) {
        Booking b = findBooking(id);
        int userId = number(m, "userId", "User");
        String status = text(m, "status", "Status", 20, true);
        if (!b.getStatus().equals("pending")) throw new ApiException(400, "Only pending bookings can be changed.");
        boolean isOwner = userId == b.getOwnerId();
        boolean isBooker = userId == b.getUserId();
        if (status.equals("completed")) {
            if (!isOwner) throw new ApiException(403, "Only the person sharing can mark a booking completed.");
        } else if (status.equals("cancelled")) {
            if (!isOwner && !isBooker) throw new ApiException(403, "You are not part of this booking.");
        } else {
            throw new ApiException(400, "Status must be completed or cancelled.");
        }
        b.setStatus(status);
        return bookingJson(b);
    }

    // ---------- reviews ----------

    public synchronized String listReviews(int targetId) {
        findUser(targetId);
        List<String> out = new ArrayList<>();
        for (int i = reviews.size() - 1; i >= 0; i--) {
            if (reviews.get(i).getTargetId() == targetId) out.add(reviewJson(reviews.get(i)));
        }
        return Json.array(out);
    }

    public synchronized String createReview(Map<String, String> m) {
        Booking b = findBooking(number(m, "bookingId", "Booking"));
        int reviewerId = number(m, "reviewerId", "Reviewer");
        findUser(reviewerId);
        if (!b.getStatus().equals("completed")) throw new ApiException(400, "You can only review completed bookings.");
        if (reviewerId != b.getUserId()) throw new ApiException(403, "Only the person who booked can leave a review.");
        if (reviewed(b.getId())) throw new ApiException(409, "This booking has already been reviewed.");
        int rating = number(m, "rating", "Rating");
        if (rating < 1 || rating > 5) throw new ApiException(400, "Rating must be between 1 and 5.");
        String comment = text(m, "comment", "Comment", 300, false);
        Review r = new Review(reviews.size() + 1, b.getId(), reviewerId, b.getOwnerId(), rating, comment);
        reviews.add(r);
        return reviewJson(r);
    }
}
