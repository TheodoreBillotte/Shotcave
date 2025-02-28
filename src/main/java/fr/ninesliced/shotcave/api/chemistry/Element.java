package fr.ninesliced.shotcave.api.chemistry;

/**
 * An element used in chemistry reactions or effects. For example, fire or ice.
 * @param id The id of the element
 * @param name The name of the element
 * @see ChemistryReaction
 * @see GameEffect
 */
public record Element (int id, String name) {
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
