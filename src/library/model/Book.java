package library.model;

/**
 * A regular book. Can be borrowed for two weeks.
 */
public class Book extends LibraryItem {

    public static final String TYPE = "BOOK";

    public Book(int id, String title, String author, int year, boolean available) {
        super(id, title, author, year, available);
    }

    @Override public int getLoanDays() { return 14; }
    @Override public int getFinePerDay() { return 1000; }
    @Override public String getType() { return TYPE; }

}
