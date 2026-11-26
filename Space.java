public class Space extends Resource {
    public Space(int id, int ownerId, String title, String description, String mode, String detail) {
        super(id, ownerId, title, description, mode, detail);
    }

    @Override
    public String getType() { return "space"; }

    @Override
    protected String detailLabel() { return "Size or capacity"; }
}
