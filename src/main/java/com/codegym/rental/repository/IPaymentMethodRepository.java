package com.codegym.rental.repository;

import com.codegym.rental.model.PaymentMethod;
import java.sql.SQLException;
import java.util.List;

public interface IPaymentMethodRepository {

    List<PaymentMethod> findAll() throws SQLException;

    boolean existsById(int id) throws SQLException;
}
