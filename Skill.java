public class Skill extends Resource {
    public Skill(int id, int ownerId, String title, String description, String mode, String detail) {
        super(id, ownerId, title, description, mode, detail);
    }

    @Override
    public String getType() { return "skill"; }

    @Override
    protected String detailLabel() { return "Skill level"; }
}
