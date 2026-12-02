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
        String sql = "SELECT book_id, title, author, year, available FROM books ORDER BY book_id";
        List<Book> books = new ArrayList<>();

        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("book_id");
                String title = rs.getString("title");
                String author = rs.getString("author");
                int year = rs.getInt("year");
                boolean available = rs.getBoolean("available");

                books.add(new Book(id, title, author, year, available));
            }
        }
        return books;
    }

    public int insertBook(Book book) throws SQLException {
        String sql = "INSERT INTO books (title, author, year) VALUES (?, ?, ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setInt(3, book.getYear());
            return ps.executeUpdate();
        }
    }

    public int updateBook(Book book) throws SQLException {
        String sql = "UPDATE books SET title = ?, author = ?, year = ? WHERE book_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setInt(3, book.getYear());
            ps.setInt(4, book.getId());
            return ps.executeUpdate();
        }
    }

    public int deleteBook(int id) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    public boolean bookExists(int id) throws SQLException {
        String sql = "SELECT 1 FROM books WHERE book_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
