public class Amenity extends Resource {
    public Amenity(int id, int ownerId, String title, String description, String mode, String detail) {
        super(id, ownerId, title, description, mode, detail);
    }

    @Override
    public String getType() { return "amenity"; }

    @Override
    protected String detailLabel() { return "Equipment and condition"; }
}
