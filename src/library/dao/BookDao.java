package library.dao;

import library.db.DatabaseManager;
import library.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD operations for the books table.
 */
public class BookDao {

    public List<Book> selectAll() throws SQLException {
        
    }

    public int insertBook(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, author, year) VALUES (?, ?, ?)";

        
    }

    public int updateBook(Book book) throws SQLException {
        String sql = "UPDATE books SET title = ?, author = ?, year = ? WHERE book_id = ?";

        
    }

    public int deleteBook(int id) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id = ?";

        
    }

    public boolean bookExists(int id) throws SQLException {
        String sql = "SELECT 1 FROM books WHERE book_id = ?";

        
    }
}
