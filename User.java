/** Encapsulation: personal data is private and reached only through methods. */
public class User {
    private final int id;
    private String name;
    private final String email;
    private String location;
    private String bio;

    public User(int id, String name, String email, String location, String bio) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.location = location;
        this.bio = bio;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getLocation() { return location; }
    public String getBio() { return bio; }

    public void updateProfile(String name, String location, String bio) {
        this.name = name;
        this.location = location;
        this.bio = bio;
    }
}
