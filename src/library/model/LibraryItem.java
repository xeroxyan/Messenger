package library.model;

/**
 * Base class for everything the library can lend.
 * Subclasses decide how long an item can be borrowed and how big the fine is.
 */
public abstract class LibraryItem {

    private int id;
    private String title;
    private String author;
    private int year;
    private boolean available;

    protected LibraryItem(int id, String title, String author, int year, boolean available) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.available = available;
    }

    // how many days a member can keep this item
    public abstract int getLoanDays();

    // fine for one day of delay, in sum
    public abstract int getFinePerDay();

    // value stored in the "type" column of the database
    public abstract String getType();

    /**
     * Fine for returning this item late.
     *
     * @param daysLate number of days after the due date (0 or less means on time)
     * @return fine in sum, 0 if the item is not late
     */
    public int calculateFine(long daysLate) {
        if (daysLate <= 0) {
            return 0;
        }
        return (int) daysLate * getFinePerDay();
    }

    public int getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() { return title + " by " + author + " (" + year + ")"; }

}
