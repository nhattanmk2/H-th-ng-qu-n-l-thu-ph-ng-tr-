package com.codegym.rental.service;

import com.codegym.rental.model.PaymentMethod;
import com.codegym.rental.repository.IPaymentMethodRepository;
import com.codegym.rental.repository.PaymentMethodRepositoryImpl;
import java.sql.SQLException;
import java.util.List;

public class PaymentMethodServiceImpl implements IPaymentMethodService {

    private final IPaymentMethodRepository paymentMethodRepository;

    public PaymentMethodServiceImpl() {
        this(new PaymentMethodRepositoryImpl());
    }

    public PaymentMethodServiceImpl(IPaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }

    @Override
    public List<PaymentMethod> findAll() throws SQLException {
        return paymentMethodRepository.findAll();
    }

    @Override
    public boolean existsById(int id) throws SQLException {
        return paymentMethodRepository.existsById(id);
    }
}
