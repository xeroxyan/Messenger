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

    List<T> selectAll() throws SQLException;

    int insert(T item) throws SQLException;

    int update(T item) throws SQLException;

    int delete(int id) throws SQLException;

    boolean exists(int id) throws SQLException;
}
