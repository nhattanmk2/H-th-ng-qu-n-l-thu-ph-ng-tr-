package com.codegym.rental.model;

import java.util.Objects;

/**
 * Thực thể biểu diễn bảng phụ payment_method (Theo tháng, Theo quý, Theo năm).
 */
public class PaymentMethod {

    private int id;
    private String name;

    public PaymentMethod() {
    }

    public PaymentMethod(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PaymentMethod that)) {
            return false;
        }
        return id == that.id && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "PaymentMethod{id=" + id + ", name='" + name + "'}";
    }
}
