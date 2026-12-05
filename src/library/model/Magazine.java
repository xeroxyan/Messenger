package library.model;

/**
 * A magazine. Shorter loan period and smaller fine than a book.
 */
public class Magazine extends LibraryItem {

    public static final String TYPE = "MAGAZINE";

    public Magazine(int id, String title, String author, int year, boolean available) {
        super(id, title, author, year, available);
    }

    @Override public int getLoanDays() { return 7; }
    @Override public int getFinePerDay() { return 500; }
    @Override public String getType() { return TYPE; }

}
