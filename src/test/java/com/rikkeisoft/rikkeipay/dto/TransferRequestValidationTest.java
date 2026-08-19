package com.rikkeisoft.rikkeipay.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Kiểm thử Jakarta Bean Validation cho DTO TransferRequest")
class TransferRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    @DisplayName("1. Request hợp lệ -> Không có lỗi validation")
    void testValidTransferRequest_ShouldHaveNoViolations() {
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_101",
                "0123456789",
                "VCB",
                new BigDecimal("50000"),
                "Chuyen tien hop le"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("2. Số tiền < 10,000 VND (vd: 9,999 VND) -> Lỗi validation số tiền tối thiểu")
    void testAmountLessThan10000VND_ShouldFailValidation() {
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_101",
                "0123456789",
                "TCB",
                new BigDecimal("9999"),
                "Chuyen 9999 VND"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertThat(violations).hasSize(1);

        ConstraintViolation<TransferRequest> violation = violations.iterator().next();
        assertThat(violation.getPropertyPath().toString()).isEqualTo("amount");
        assertThat(violation.getMessage()).contains("10,000 VND");
    }

    @Test
    @DisplayName("3. Số tiền (amount) bị null -> Lỗi validation @NotNull")
    void testAmountNull_ShouldFailValidation() {
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_101",
                "0123456789",
                "MB",
                null,
                "Chuyen null"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("amount");
    }

    @Test
    @DisplayName("4. Số tài khoản nhận bị rỗng/blank -> Lỗi validation @NotBlank")
    void testBlankReceiverAccountNumber_ShouldFailValidation() {
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_101",
                "   ",
                "ACB",
                new BigDecimal("20000"),
                "Receiver account blank"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertThat(violations).isNotEmpty();
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("receiverAccountNumber"));
    }

    @Test
    @DisplayName("5. Số tài khoản nhận sai định dạng (chứa chữ cái) -> Lỗi validation @Pattern")
    void testInvalidReceiverAccountNumberPattern_ShouldFailValidation() {
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_101",
                "INVALID_ACC_123",
                "CTG",
                new BigDecimal("20000"),
                "Receiver account letters"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("receiverAccountNumber");
    }

    @Test
    @DisplayName("6. Mã ngân hàng không có trong danh sách hợp lệ (như UNKNOWN_BANK) -> Lỗi validation @Pattern")
    void testInvalidBankCode_ShouldFailValidation() {
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_101",
                "0123456789",
                "UNKNOWN_BANK",
                new BigDecimal("20000"),
                "Bank code invalid"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertThat(violations).hasSize(1);

        ConstraintViolation<TransferRequest> violation = violations.iterator().next();
        assertThat(violation.getPropertyPath().toString()).isEqualTo("bankCode");
        assertThat(violation.getMessage()).contains("Mã ngân hàng nhận không hợp lệ");
    }

    @Test
    @DisplayName("7. ID tài khoản người gửi (senderAccountId) bị rỗng -> Lỗi validation @NotBlank")
    void testBlankSenderAccountId_ShouldFailValidation() {
        TransferRequest request = new TransferRequest(
                "",
                "0123456789",
                "BIDV",
                new BigDecimal("100000"),
                "Sender ID blank"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("senderAccountId");
    }

    @Test
    @DisplayName("8. Nội dung chuyển khoản vượt quá 255 ký tự -> Lỗi validation @Size")
    void testDescriptionExceeding255Chars_ShouldFailValidation() {
        String longDescription = "A".repeat(256);
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_101",
                "0123456789",
                "VPB",
                new BigDecimal("20000"),
                longDescription
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).isEqualTo("description");
    }
}
