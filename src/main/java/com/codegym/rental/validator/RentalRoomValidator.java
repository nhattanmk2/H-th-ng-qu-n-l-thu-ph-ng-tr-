package com.codegym.rental.validator;

import com.codegym.rental.model.RentalRoom;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntPredicate;
import java.util.regex.Pattern;

/**
 * Kiểm tra toàn bộ điều kiện ràng buộc dữ liệu phía máy chủ (Server-side Validation)
 * cho chức năng tạo mới thông tin thuê phòng trọ.
 */
public class RentalRoomValidator {

    public static final int MIN_TENANT_NAME_LENGTH = 5;
    public static final int MAX_TENANT_NAME_LENGTH = 50;
    public static final int PHONE_LENGTH = 10;
    public static final int MAX_NOTE_LENGTH = 200;

    private static final Pattern TENANT_NAME_PATTERN = Pattern.compile("^[\\p{L} ]+$");
    private static final Pattern DIGITS_ONLY_PATTERN = Pattern.compile("^\\d+$");
    private static final Pattern DATE_FORMAT_PATTERN = Pattern.compile("^\\d{2}-\\d{2}-\\d{4}$");
    private static final DateTimeFormatter STRICT_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    public ValidationResult validate(
            String tenantNameRaw,
            String phoneNumberRaw,
            String startDateRaw,
            String paymentMethodIdRaw,
            String noteRaw,
            IntPredicate paymentMethodExists) {
        return validate(tenantNameRaw, phoneNumberRaw, startDateRaw, paymentMethodIdRaw,
                noteRaw, paymentMethodExists, LocalDate.now());
    }

    public ValidationResult validate(
            String tenantNameRaw,
            String phoneNumberRaw,
            String startDateRaw,
            String paymentMethodIdRaw,
            String noteRaw,
            IntPredicate paymentMethodExists,
            LocalDate today) {

        Map<String, String> errors = new LinkedHashMap<>();

        String tenantName = validateTenantName(tenantNameRaw, errors);
        String phoneNumber = validatePhoneNumber(phoneNumberRaw, errors);
        LocalDate startDate = validateStartDate(startDateRaw, today, errors);
        Integer paymentMethodId = validatePaymentMethodId(paymentMethodIdRaw, paymentMethodExists, errors);
        String note = validateNote(noteRaw, errors);

        if (!errors.isEmpty()) {
            return new ValidationResult(errors, null);
        }

        RentalRoom validRoom = new RentalRoom();
        validRoom.setTenantName(tenantName);
        validRoom.setPhoneNumber(phoneNumber);
        validRoom.setStartDate(startDate);
        validRoom.setPaymentMethodId(paymentMethodId);
        validRoom.setNote(note);

        return new ValidationResult(errors, validRoom);
    }

    private String validateTenantName(String raw, Map<String, String> errors) {
        if (raw == null || raw.trim().isEmpty()) {
            errors.put("tenantName", "Tên người thuê trọ không được để trống.");
            return null;
        }
        String normalized = Normalizer.normalize(raw.trim(), Normalizer.Form.NFC);
        if (!TENANT_NAME_PATTERN.matcher(normalized).matches()) {
            errors.put("tenantName", "Tên người thuê trọ không được chứa ký tự số và ký tự đặc biệt.");
            return null;
        }
        if (normalized.length() < MIN_TENANT_NAME_LENGTH || normalized.length() > MAX_TENANT_NAME_LENGTH) {
            errors.put("tenantName", "Tên người thuê trọ phải có độ dài từ 5 đến 50 ký tự.");
            return null;
        }
        return normalized;
    }

    private String validatePhoneNumber(String raw, Map<String, String> errors) {
        if (raw == null || raw.trim().isEmpty()) {
            errors.put("phoneNumber", "Số điện thoại không được để trống.");
            return null;
        }
        String trimmed = raw.trim();
        if (!DIGITS_ONLY_PATTERN.matcher(trimmed).matches()) {
            errors.put("phoneNumber", "Số điện thoại chỉ được chứa các ký tự số.");
            return null;
        }
        if (trimmed.length() != PHONE_LENGTH) {
            errors.put("phoneNumber", "Số điện thoại phải có đúng 10 ký tự số.");
            return null;
        }
        return trimmed;
    }

    private LocalDate validateStartDate(String raw, LocalDate today, Map<String, String> errors) {
        if (raw == null || raw.trim().isEmpty()) {
            errors.put("startDate", "Ngày bắt đầu thuê không được để trống.");
            return null;
        }
        String trimmed = raw.trim();
        if (!DATE_FORMAT_PATTERN.matcher(trimmed).matches()) {
            errors.put("startDate", "Ngày bắt đầu thuê phải đúng định dạng dd-mm-yyyy.");
            return null;
        }
        try {
            LocalDate parsed = LocalDate.parse(trimmed, STRICT_DATE_FORMATTER);
            if (parsed.isBefore(today)) {
                errors.put("startDate", "Ngày bắt đầu thuê không được là ngày trong quá khứ.");
                return null;
            }
            return parsed;
        } catch (DateTimeParseException ex) {
            errors.put("startDate", "Ngày bắt đầu thuê không hợp lệ (định dạng dd-mm-yyyy).");
            return null;
        }
    }

    private Integer validatePaymentMethodId(
            String raw, IntPredicate paymentMethodExists, Map<String, String> errors) {
        if (raw == null || raw.trim().isEmpty()) {
            errors.put("paymentMethodId", "Vui lòng chọn hình thức thanh toán.");
            return null;
        }
        try {
            int id = Integer.parseInt(raw.trim());
            if (paymentMethodExists == null || !paymentMethodExists.test(id)) {
                errors.put("paymentMethodId", "Hình thức thanh toán không hợp lệ (chỉ gồm: Theo tháng, Theo quý, Theo năm).");
                return null;
            }
            return id;
        } catch (NumberFormatException ex) {
            errors.put("paymentMethodId", "Hình thức thanh toán không hợp lệ.");
            return null;
        }
    }

    private String validateNote(String raw, Map<String, String> errors) {
        if (raw == null) {
            return null;
        }
        if (raw.length() > MAX_NOTE_LENGTH) {
            errors.put("note", "Ghi chú không được vượt quá 200 ký tự.");
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static final class ValidationResult {

        private final Map<String, String> errors;
        private final RentalRoom validRoom;

        public ValidationResult(Map<String, String> errors, RentalRoom validRoom) {
            this.errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
            this.validRoom = validRoom;
        }

        public boolean isValid() {
            return errors.isEmpty() && validRoom != null;
        }

        public Map<String, String> getErrors() {
            return errors;
        }

        public RentalRoom getValidRoom() {
            return validRoom;
        }
    }
}
