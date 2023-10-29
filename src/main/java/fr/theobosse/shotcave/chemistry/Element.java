package fr.theobosse.shotcave.chemistry;

public class Element {
    private int id;
    private String name;

    public Element(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String toString() {
        return String.format("element:%s[id %d]", getName(), getId());
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
