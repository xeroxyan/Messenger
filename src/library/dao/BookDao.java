package library.dao;

import library.db.DatabaseManager;
import library.model.ItemFactory;
import library.model.LibraryItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD operations for the books table.
 * The table stores both books and magazines, the "type" column tells them apart.
 */
public class BookDao implements Dao<LibraryItem> {

    @Override
    public List<LibraryItem> selectAll() throws SQLException {
        String sql = "SELECT book_id, type, title, author, year, available FROM books ORDER BY book_id";
        List<LibraryItem> items = new ArrayList<>();

        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                items.add(mapItem(rs));
            }
        }
        return items;
    }

    @Override
    public int insert(LibraryItem item) throws SQLException {
        String sql = "INSERT INTO books (type, title, author, year) VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getType());
            ps.setString(2, item.getTitle());
            ps.setString(3, item.getAuthor());
            ps.setInt(4, item.getYear());
            return ps.executeUpdate();
        }
    }

    // part of the common CRUD interface; the program changes availability through LoanDao in a transaction
    @Override
    public int update(LibraryItem item) throws SQLException {
        String sql = "UPDATE books SET title = ?, author = ?, year = ?, available = ? WHERE book_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getTitle());
            ps.setString(2, item.getAuthor());
            ps.setInt(3, item.getYear());
            ps.setBoolean(4, item.isAvailable());
            ps.setInt(5, item.getId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    @Override
    public boolean exists(int id) throws SQLException {
        String sql = "SELECT 1 FROM books WHERE book_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // builds a Book or Magazine from the current row of the result set
    private LibraryItem mapItem(ResultSet rs) throws SQLException {
        int id = rs.getInt("book_id");
        String type = rs.getString("type");
        String title = rs.getString("title");
        String author = rs.getString("author");
        int year = rs.getInt("year");
        boolean available = rs.getBoolean("available");

        return ItemFactory.create(type, id, title, author, year, available);
    }
}
