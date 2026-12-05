package library.dao;

import library.db.DatabaseManager;
import library.model.Member;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD operations for the members table.
 */
public class MemberDao implements Dao<Member> {

    @Override
    public List<Member> selectAll() throws SQLException {
        String sql = "SELECT member_id, name, email FROM members ORDER BY member_id";
        List<Member> members = new ArrayList<>();

        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                members.add(mapMember(rs));
            }
        }
        return members;
    }

    // members whose name or email contains the given text
    public List<Member> search(String text) throws SQLException {
        String sql = "SELECT member_id, name, email FROM members "
                   + "WHERE name LIKE ? OR email LIKE ? ORDER BY member_id";
        List<Member> members = new ArrayList<>();

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + text + "%");
            ps.setString(2, "%" + text + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(mapMember(rs));
                }
            }
        }
        return members;
    }

    @Override
    public int insert(Member member) throws SQLException {
        String sql = "INSERT INTO members (name, email) VALUES (?, ?)";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            return ps.executeUpdate();
        }
    }

    @Override
    public int update(Member member) throws SQLException {
        String sql = "UPDATE members SET name = ?, email = ? WHERE member_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.setInt(3, member.getId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM members WHERE member_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    @Override
    public boolean exists(int id) throws SQLException {
        String sql = "SELECT 1 FROM members WHERE member_id = ?";

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // builds a Member from the current row of the result set
    private Member mapMember(ResultSet rs) throws SQLException {
        int id = rs.getInt("member_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        return new Member(id, name, email);
    }
}
