package com.codegym.rental.repository;

import com.codegym.rental.config.DBConnection;
import com.codegym.rental.model.PaymentMethod;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PaymentMethodRepositoryImpl implements IPaymentMethodRepository {

    private static final String SELECT_ALL_SQL =
            "SELECT id, name FROM payment_method ORDER BY id ASC";

    private static final String EXISTS_BY_ID_SQL =
            "SELECT 1 FROM payment_method WHERE id = ? LIMIT 1";

    @Override
    public List<PaymentMethod> findAll() throws SQLException {
        List<PaymentMethod> methods = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                methods.add(new PaymentMethod(rs.getInt("id"), rs.getString("name")));
            }
        }
        return methods;
    }

    @Override
    public boolean existsById(int id) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(EXISTS_BY_ID_SQL)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
