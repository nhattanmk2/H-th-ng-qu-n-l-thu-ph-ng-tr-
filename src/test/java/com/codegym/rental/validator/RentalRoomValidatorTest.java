package com.codegym.rental.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.codegym.rental.model.RentalRoom;
import java.time.LocalDate;
import java.util.Set;
import java.util.function.IntPredicate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RentalRoomValidatorTest {

    private static final LocalDate FIXED_TODAY = LocalDate.of(2026, 12, 12);
    private static final IntPredicate VALID_PAYMENT_METHODS = id -> Set.of(1, 2, 3).contains(id);

    private RentalRoomValidator validator;

    @BeforeEach
    void setUp() {
        validator = new RentalRoomValidator();
    }

    @Test
    @DisplayName("Dữ liệu hợp lệ đầy đủ (có ghi chú và tiếng Việt có dấu) vượt qua validation")
    void shouldPassWhenAllFieldsAreValid() {
        RentalRoomValidator.ValidationResult result = validator.validate(
                "Nguyễn Văn Ánh",
                "0123456789",
                "12-12-2026",
                "1",
                "Phòng cần lắp thêm điều hòa",
                VALID_PAYMENT_METHODS,
                FIXED_TODAY
        );

        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
        RentalRoom room = result.getValidRoom();
        assertNotNull(room);
        assertEquals("Nguyễn Văn Ánh", room.getTenantName());
        assertEquals("0123456789", room.getPhoneNumber());
        assertEquals(LocalDate.of(2026, 12, 12), room.getStartDate());
        assertEquals(1, room.getPaymentMethodId());
        assertEquals("Phòng cần lắp thêm điều hòa", room.getNote());
    }

    @Test
    @DisplayName("Ghi chú để trống hoặc null vẫn hợp lệ (không bắt buộc)")
    void shouldPassWhenNoteIsNullOrBlank() {
        RentalRoomValidator.ValidationResult resultNull = validator.validate(
                "Trần Thị Bình",
                "0987654321",
                "20-12-2026",
                "2",
                null,
                VALID_PAYMENT_METHODS,
                FIXED_TODAY
        );
        assertTrue(resultNull.isValid());
        assertNull(resultNull.getValidRoom().getNote());

        RentalRoomValidator.ValidationResult resultBlank = validator.validate(
                "Trần Thị Bình",
                "0987654321",
                "20-12-2026",
                "3",
                "   ",
                VALID_PAYMENT_METHODS,
                FIXED_TODAY
        );
        assertTrue(resultBlank.isValid());
        assertNull(resultBlank.getValidRoom().getNote());
    }

    @Test
    @DisplayName("Bắt buộc nhập tất cả trường trừ Ghi chú")
    void shouldFailWhenRequiredFieldsAreBlank() {
        RentalRoomValidator.ValidationResult result = validator.validate(
                "   ",
                "",
                null,
                "",
                "",
                VALID_PAYMENT_METHODS,
                FIXED_TODAY
        );

        assertFalse(result.isValid());
        assertTrue(result.getErrors().containsKey("tenantName"));
        assertTrue(result.getErrors().containsKey("phoneNumber"));
        assertTrue(result.getErrors().containsKey("startDate"));
        assertTrue(result.getErrors().containsKey("paymentMethodId"));
        assertFalse(result.getErrors().containsKey("note"));
    }

    @Test
    @DisplayName("Tên người thuê trọ: kiểm tra độ dài 5-50, không số và không ký tự đặc biệt")
    void shouldValidateTenantNameConstraints() {
        // Quá ngắn (< 5)
        assertFalse(validator.validate("An B", "0123456789", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        // Quá dài (> 50)
        String name51 = "A".repeat(51);
        assertFalse(validator.validate(name51, "0123456789", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        // Đúng biên 5 và 50
        assertTrue(validator.validate("An An", "0123456789", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertTrue(validator.validate("A".repeat(50), "0123456789", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        // Chứa số
        assertFalse(validator.validate("Nguyễn Văn 1", "0123456789", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        // Chứa ký tự đặc biệt
        assertFalse(validator.validate("Nguyễn Văn @", "0123456789", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertFalse(validator.validate("Nguyễn_Văn_A", "0123456789", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
    }

    @Test
    @DisplayName("Số điện thoại: chỉ chứa số và đúng 10 ký tự")
    void shouldValidatePhoneNumberConstraints() {
        assertFalse(validator.validate("Nguyễn Văn A", "012345678", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertFalse(validator.validate("Nguyễn Văn A", "01234567890", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertFalse(validator.validate("Nguyễn Văn A", "01234abc89", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertFalse(validator.validate("Nguyễn Văn A", "0123-45678", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertTrue(validator.validate("Nguyễn Văn A", "0000000000", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
    }

    @Test
    @DisplayName("Ngày bắt đầu thuê: đúng định dạng dd-mm-yyyy, tồn tại thực và không ở quá khứ")
    void shouldValidateStartDateConstraints() {
        // Ngày quá khứ
        assertFalse(validator.validate("Nguyễn Văn A", "0123456789", "11-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        // Sai định dạng (yyyy-MM-dd hoặc d-M-yyyy)
        assertFalse(validator.validate("Nguyễn Văn A", "0123456789", "2026-12-20", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertFalse(validator.validate("Nguyễn Văn A", "0123456789", "1-1-2027", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        // Ngày không tồn tại trên lịch
        assertFalse(validator.validate("Nguyễn Văn A", "0123456789", "31-02-2027", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertFalse(validator.validate("Nguyễn Văn A", "0123456789", "29-02-2027", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        // Ngày hiện tại & tương lai hợp lệ
        assertTrue(validator.validate("Nguyễn Văn A", "0123456789", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertTrue(validator.validate("Nguyễn Văn A", "0123456789", "01-01-2027", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
    }

    @Test
    @DisplayName("Hình thức thanh toán: chỉ chấp nhận 3 giá trị hợp lệ từ bảng phụ")
    void shouldValidatePaymentMethodConstraints() {
        assertFalse(validator.validate("Nguyễn Văn A", "0123456789", "12-12-2026", "4", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertFalse(validator.validate("Nguyễn Văn A", "0123456789", "12-12-2026", "0", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertFalse(validator.validate("Nguyễn Văn A", "0123456789", "12-12-2026", "abc", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertTrue(validator.validate("Nguyễn Văn A", "0123456789", "12-12-2026", "1", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertTrue(validator.validate("Nguyễn Văn A", "0123456789", "12-12-2026", "2", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertTrue(validator.validate("Nguyễn Văn A", "0123456789", "12-12-2026", "3", "", VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
    }

    @Test
    @DisplayName("Ghi chú: không vượt quá 200 ký tự")
    void shouldValidateNoteMaxLength() {
        String note200 = "a".repeat(200);
        String note201 = "a".repeat(201);

        assertTrue(validator.validate("Nguyễn Văn A", "0123456789", "12-12-2026", "1", note200, VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
        assertFalse(validator.validate("Nguyễn Văn A", "0123456789", "12-12-2026", "1", note201, VALID_PAYMENT_METHODS, FIXED_TODAY).isValid());
    }

    @Test
    @DisplayName("Định dạng mã phòng trọ tự động tăng PT-001")
    void shouldFormatRoomCodeCorrectly() {
        assertEquals("PT-001", RentalRoom.formatRoomCode(1));
        assertEquals("PT-012", RentalRoom.formatRoomCode(12));
        assertEquals("PT-123", RentalRoom.formatRoomCode(123));
        assertEquals("PT-1000", RentalRoom.formatRoomCode(1000));
    }
}
