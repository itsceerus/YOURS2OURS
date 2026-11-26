public class Supply extends Resource {
    public Supply(int id, int ownerId, String title, String description, String mode, String detail) {
        super(id, ownerId, title, description, mode, detail);
    }

    @Override
    public String getType() { return "supply"; }

    @Override
    protected String detailLabel() { return "Quantity"; }
}
