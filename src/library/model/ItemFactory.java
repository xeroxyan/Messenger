package library.model;

/**
 * Factory that creates the right LibraryItem subclass from its type name.
 * Used when reading rows from the database and when adding items from the form.
 */
public class ItemFactory {

    /**
     * Creates a Book or a Magazine depending on the type value.
     *
     * @throws IllegalArgumentException if the type is unknown
     */
    public static LibraryItem create(String type, int id, String title,
                                     String author, int year, boolean available) {
        switch (type) {
            case Book.TYPE:
                return new Book(id, title, author, year, available);
            case Magazine.TYPE:
                return new Magazine(id, title, author, year, available);
            default:
                throw new IllegalArgumentException("Unknown item type: " + type);
        }
    }

    // shortcut for a new item that is not saved in the database yet
    public static LibraryItem createNew(String type, String title, String author, int year) {
        return create(type, 0, title, author, year, true);
    }
}
