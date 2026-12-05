package library.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Common CRUD operations for every table.
 * BookDao, MemberDao and LoanDao implement this interface.
 *
 * @param <T> model class stored in the table
 */
public interface Dao<T> {

    /** Returns all rows of the table as objects. */
    List<T> selectAll() throws SQLException;

    /** Saves a new object, returns the number of inserted rows. */
    int insert(T item) throws SQLException;

    /** Saves changes of an existing object, returns the number of updated rows. */
    int update(T item) throws SQLException;

    /** Deletes the row with the given ID, returns the number of deleted rows. */
    int delete(int id) throws SQLException;

    /** Returns true if a row with the given ID exists. */
    boolean exists(int id) throws SQLException;
}
