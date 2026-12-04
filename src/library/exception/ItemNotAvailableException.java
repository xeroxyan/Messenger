package library.exception;

//Thrown when someone tries to borrow an item that is already on loan.

public class ItemNotAvailableException extends Exception {

    public ItemNotAvailableException(String title) {
        super("\"" + title + "\" is already on loan and cannot be issued.");
    }
}
