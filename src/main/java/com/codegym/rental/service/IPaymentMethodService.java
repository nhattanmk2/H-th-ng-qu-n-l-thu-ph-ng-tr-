package com.codegym.rental.service;

import com.codegym.rental.model.PaymentMethod;
import java.sql.SQLException;
import java.util.List;

public interface IPaymentMethodService {

    List<PaymentMethod> findAll() throws SQLException;

    boolean existsById(int id) throws SQLException;
}
