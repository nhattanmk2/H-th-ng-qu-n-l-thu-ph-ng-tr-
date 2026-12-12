package com.codegym.rental.repository;

import com.codegym.rental.config.DBConnection;
import com.codegym.rental.model.RentalRoom;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class RentalRoomRepositoryImpl implements IRentalRoomRepository {

    private static final String BASE_SELECT_SQL =
            "SELECT r.id, r.tenant_name, r.phone_number, r.start_date, "
                    + "r.payment_method_id, pm.name AS payment_method_name, r.note "
                    + "FROM rental_room r "
                    + "INNER JOIN payment_method pm ON r.payment_method_id = pm.id ";

    private static final String SELECT_ALL_SQL = BASE_SELECT_SQL + "ORDER BY r.id ASC";

    private static final String SEARCH_SQL = BASE_SELECT_SQL
            + "WHERE LOWER(CONCAT('PT-', LPAD(r.id, 3, '0'))) LIKE ? ESCAPE '!' "
            + "   OR LOWER(r.tenant_name) LIKE ? ESCAPE '!' "
            + "   OR r.phone_number LIKE ? ESCAPE '!' "
            + "ORDER BY r.id ASC";

    private static final String INSERT_SQL =
            "INSERT INTO rental_room (tenant_name, phone_number, start_date, payment_method_id, note) "
                    + "VALUES (?, ?, ?, ?, ?)";

    private static final String NEXT_AUTO_INCREMENT_SQL =
            "SELECT GREATEST("
                    + "COALESCE((SELECT AUTO_INCREMENT FROM information_schema.TABLES "
                    + "          WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'rental_room'), 1), "
                    + "COALESCE((SELECT MAX(id) + 1 FROM rental_room), 1)"
                    + ") AS next_id";

    @Override
    public List<RentalRoom> findAll() throws SQLException {
        List<RentalRoom> rooms = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(mapRow(rs));
            }
        }
        return rooms;
    }

    @Override
    public List<RentalRoom> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String escaped = escapeLikeWildcard(keyword.trim().toLowerCase(Locale.ROOT));
        String pattern = "%" + escaped + "%";

        List<RentalRoom> rooms = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SEARCH_SQL)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapRow(rs));
                }
            }
        }
        return rooms;
    }

    @Override
    public int insert(RentalRoom room) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, room.getTenantName());
            ps.setString(2, room.getPhoneNumber());
            ps.setDate(3, Date.valueOf(room.getStartDate()));
            ps.setInt(4, room.getPaymentMethodId());
            if (room.getNote() == null || room.getNote().isBlank()) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, room.getNote());
            }
            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    room.setId(id);
                    return id;
                }
            }
            throw new SQLException("Tạo mới phòng trọ thất bại: không nhận được mã tự động tăng.");
        }
    }

    @Override
    public int deleteByIds(List<Integer> ids) throws SQLException {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        String placeholders = ids.stream().map(id -> "?").collect(Collectors.joining(", "));
        String deleteSql = "DELETE FROM rental_room WHERE id IN (" + placeholders + ")";

        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(deleteSql)) {
                for (int i = 0; i < ids.size(); i++) {
                    ps.setInt(i + 1, ids.get(i));
                }
                int affectedRows = ps.executeUpdate();
                conn.commit();
                return affectedRows;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(originalAutoCommit);
            }
        }
    }

    @Override
    public int getNextAutoIncrementId() throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(NEXT_AUTO_INCREMENT_SQL);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Math.max(1, rs.getInt("next_id"));
            }
        }
        return 1;
    }

    private RentalRoom mapRow(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("start_date");
        return new RentalRoom(
                rs.getInt("id"),
                rs.getString("tenant_name"),
                rs.getString("phone_number"),
                sqlDate != null ? sqlDate.toLocalDate() : null,
                rs.getInt("payment_method_id"),
                rs.getString("payment_method_name"),
                rs.getString("note")
        );
    }

    private String escapeLikeWildcard(String value) {
        return value
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}
