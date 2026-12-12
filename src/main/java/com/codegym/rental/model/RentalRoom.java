package com.codegym.rental.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Thực thể biểu diễn thông tin thuê phòng trọ trong bảng rental_room.
 */
public class RentalRoom {

    public static final DateTimeFormatter DISPLAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String ROOM_CODE_PREFIX = "PT-";

    private Integer id;
    private String tenantName;
    private String phoneNumber;
    private LocalDate startDate;
    private int paymentMethodId;
    private String paymentMethodName;
    private String note;

    public RentalRoom() {
    }

    public RentalRoom(Integer id, String tenantName, String phoneNumber, LocalDate startDate,
                      int paymentMethodId, String paymentMethodName, String note) {
        this.id = id;
        this.tenantName = tenantName;
        this.phoneNumber = phoneNumber;
        this.startDate = startDate;
        this.paymentMethodId = paymentMethodId;
        this.paymentMethodName = paymentMethodName;
        this.note = note;
    }

    public static String formatRoomCode(int id) {
        return String.format("%s%03d", ROOM_CODE_PREFIX, id);
    }

    public String getRoomCode() {
        return id == null ? "" : formatRoomCode(id);
    }

    public String getFormattedStartDate() {
        return startDate == null ? "" : startDate.format(DISPLAY_DATE_FORMATTER);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public int getPaymentMethodId() {
        return paymentMethodId;
    }

    public void setPaymentMethodId(int paymentMethodId) {
        this.paymentMethodId = paymentMethodId;
    }

    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public void setPaymentMethodName(String paymentMethodName) {
        this.paymentMethodName = paymentMethodName;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
