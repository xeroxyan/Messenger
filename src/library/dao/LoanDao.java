package library.dao;

import library.db.DatabaseManager;
import library.exception.ItemNotAvailableException;
import library.exception.ValidationException;
import library.model.ItemFactory;
import library.model.LibraryItem;
import library.model.Loan;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Database operations for the loans table.
 * Issuing and returning an item also change the books table, so they run in a transaction.
 */
public class LoanDao implements Dao<Loan> {

    private static final String SELECT_ALL =
            "SELECT l.loan_id, l.book_id, l.member_id, l.loan_date, l.due_date, l.return_date, "
            + "b.title, m.name "
            + "FROM loans l "
            + "JOIN books b ON l.book_id = b.book_id "
            + "JOIN members m ON l.member_id = m.member_id "
            + "ORDER BY l.loan_id DESC";

    @Override
    public List<Loan> selectAll() throws SQLException {
        List<Loan> loans = new ArrayList<>();

        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(SELECT_ALL)) {

            while (rs.next()) {
                loans.add(mapLoan(rs));
            }
        }
        return loans;
    }

    public List<Loan> selectActive() throws SQLException {
        return selectAll().stream()
                .filter(loan -> !loan.isReturned())
                .collect(Collectors.toList());
    }

    public List<Loan> selectOverdue() throws SQLException {
        return selectAll().stream()
                .filter(Loan::isOverdue)
                .collect(Collectors.toList());
    }

    // part of the common CRUD interface; the program uses issueLoan because it needs a transaction
    @Override
    public int insert(Loan loan) throws SQLException {
        String sql = "INSERT INTO loans (book_id, member_id, loan_date, due_date, return_date) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getMemberId());
            ps.setDate(3, toSqlDate(loan.getLoanDate()));
            ps.setDate(4, toSqlDate(loan.getDueDate()));
            ps.setDate(5, toSqlDate(loan.getReturnDate()));
            return ps.executeUpdate();
        }
    }

    // part of the common CRUD interface; the program uses returnLoan because it needs a transaction
    @Override
    public int update(Loan loan) throws SQLException {
        String sql = "UPDATE loans SET due_date = ?, return_date = ? WHERE loan_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, toSqlDate(loan.getDueDate()));
            ps.setDate(2, toSqlDate(loan.getReturnDate()));
            ps.setInt(3, loan.getId());
            return ps.executeUpdate();
        }
    }

    // part of the common CRUD interface; the program uses issueLoan/returnLoan because they need a transaction
    @Override
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM loans WHERE loan_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    @Override
    public boolean exists(int id) throws SQLException {
        String sql = "SELECT 1 FROM loans WHERE loan_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Gives an item to a member: adds a row to loans and marks the item as not available.
     * Both changes run in one transaction, so either both are saved or none.
     *
     * @param bookId   ID of the item to issue
     * @param memberId ID of the member who takes the item
     * @return due date of the new loan
     * @throws ValidationException       if the item or the member does not exist
     * @throws ItemNotAvailableException if the item is already on loan
     * @throws SQLException              if a database error happens
     */
    public LocalDate issueLoan(int bookId, int memberId)
            throws SQLException, ValidationException, ItemNotAvailableException {

        try (Connection con = DatabaseManager.getConnection()) {
            con.setAutoCommit(false);
            try {
                LibraryItem item = findItem(con, bookId);
                if (item == null) {
                    throw new ValidationException("No book found with ID " + bookId + ".");
                }
                if (!item.isAvailable()) {
                    throw new ItemNotAvailableException(item.getTitle());
                }
                if (!memberExists(con, memberId)) {
                    throw new ValidationException("No member found with ID " + memberId + ".");
                }

                LocalDate today = LocalDate.now();
                LocalDate dueDate = today.plusDays(item.getLoanDays());

                String insertSql = "INSERT INTO loans (book_id, member_id, loan_date, due_date) "
                                 + "VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    ps.setDate(3, toSqlDate(today));
                    ps.setDate(4, toSqlDate(dueDate));
                    ps.executeUpdate();
                }
                setAvailable(con, bookId, false);

                con.commit();
                return dueDate;
            } catch (SQLException | ValidationException | ItemNotAvailableException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Returns an item: sets the return date of the loan and marks the item as available.
     * Both changes run in one transaction, so either both are saved or none.
     *
     * @param loanId ID of the loan to close
     * @return fine in sum, 0 if the item is returned on time
     * @throws ValidationException if the loan does not exist or is already returned
     * @throws SQLException        if a database error happens
     */
    public int returnLoan(int loanId) throws SQLException, ValidationException {
        String selectSql = "SELECT l.book_id, l.due_date, l.return_date, "
                         + "b.type, b.title, b.author, b.year, b.available "
                         + "FROM loans l JOIN books b ON l.book_id = b.book_id "
                         + "WHERE l.loan_id = ? FOR UPDATE";

        try (Connection con = DatabaseManager.getConnection()) {
            con.setAutoCommit(false);
            try {
                int bookId;
                LocalDate dueDate;
                LibraryItem item;

                try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                    ps.setInt(1, loanId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new ValidationException("No loan found with ID " + loanId + ".");
                        }
                        if (rs.getDate("return_date") != null) {
                            throw new ValidationException("This loan has already been returned.");
                        }
                        bookId  = rs.getInt("book_id");
                        dueDate = toLocalDate(rs.getDate("due_date"));
                        item = mapItem(rs, bookId);
                    }
                }

                LocalDate today = LocalDate.now();
                String updateSql = "UPDATE loans SET return_date = ? WHERE loan_id = ?";
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setDate(1, toSqlDate(today));
                    ps.setInt(2, loanId);
                    ps.executeUpdate();
                }
                setAvailable(con, bookId, true);

                con.commit();

                long daysLate = ChronoUnit.DAYS.between(dueDate, today);
                return item.calculateFine(daysLate);
            } catch (SQLException | ValidationException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private LibraryItem findItem(Connection con, int bookId) throws SQLException {
        String sql = "SELECT type, title, author, year, available FROM books "
                   + "WHERE book_id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapItem(rs, bookId);
            }
        }
    }

    private boolean memberExists(Connection con, int memberId) throws SQLException {
        String sql = "SELECT 1 FROM members WHERE member_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void setAvailable(Connection con, int bookId, boolean available) throws SQLException {
        String sql = "UPDATE books SET available = ? WHERE book_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        }
    }

    // builds a Loan from the current row of SELECT_ALL
    private Loan mapLoan(ResultSet rs) throws SQLException {
        Loan loan = new Loan(
                rs.getInt("loan_id"),
                rs.getInt("book_id"),
                rs.getInt("member_id"),
                toLocalDate(rs.getDate("loan_date")),
                toLocalDate(rs.getDate("due_date")),
                toLocalDate(rs.getDate("return_date")));
        loan.setBookTitle(rs.getString("title"));
        loan.setMemberName(rs.getString("name"));
        return loan;
    }

    // builds a Book or Magazine from the type, title, author, year and available columns
    private static LibraryItem mapItem(ResultSet rs, int bookId) throws SQLException {
        return ItemFactory.create(rs.getString("type"), bookId,
                rs.getString("title"), rs.getString("author"),
                rs.getInt("year"), rs.getBoolean("available"));
    }

    private static LocalDate toLocalDate(java.sql.Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private static java.sql.Date toSqlDate(LocalDate date) {
        return date == null ? null : java.sql.Date.valueOf(date);
    }
}
