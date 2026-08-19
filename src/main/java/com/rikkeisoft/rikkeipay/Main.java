package com.rikkeisoft.rikkeipay;

import com.rikkeisoft.rikkeipay.dto.TransactionStatus;
import com.rikkeisoft.rikkeipay.dto.TransferRequest;
import com.rikkeisoft.rikkeipay.dto.TransferResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

/**
 * Lớp Demo kiểm thử thực tế cơ chế Validation chặn đứng request lỗi trước khi gửi sang Core Banking.
 */
public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("================================================================================");
        log.info("  RIKKEI INTELLIGENT BANKING & ASSISTANT SUITE (RikkeiPay) - BT1 DEMO          ");
        log.info("================================================================================");

        // Khởi tạo Validator của Jakarta Validation
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            // 1. KỊCH BẢN 1: Request Hợp Lệ
            log.info("\n--- [KỊCH BẢN 1] Kiểm thử Request HỢP LỆ ---");
            TransferRequest validRequest = new TransferRequest(
                    "ACC_SENDER_12345",
                    "0011001234567",
                    "VCB",
                    new BigDecimal("50000.00"),
                    "Chuyen tien mung sinh nhat"
            );
            processTransferRequest(validator, validRequest);

            // 2. KỊCH BẢN 2: Request Lỗi - Số tiền < 10,000 VND (5,000 VND)
            log.info("\n--- [KỊCH BẢN 2] Kiểm thử Request LỖI: Số tiền < 10,000 VND (5,000 VND) ---");
            TransferRequest invalidAmountRequest = new TransferRequest(
                    "ACC_SENDER_12345",
                    "0011001234567",
                    "VCB",
                    new BigDecimal("5000.00"),
                    "Lixi nho"
            );
            processTransferRequest(validator, invalidAmountRequest);

            // 3. KỊCH BẢN 3: Request LỖI - Thiếu số tài khoản nhận & Mã ngân hàng không nằm trong danh sách
            log.info("\n--- [KỊCH BẢN 3] Kiểm thử Request LỖI: STK nhận rỗng & BankCode không hợp lệ ---");
            TransferRequest invalidBankAndAccRequest = new TransferRequest(
                    "ACC_SENDER_12345",
                    "",
                    "UNKNOWN_BANK",
                    new BigDecimal("100000.00"),
                    "Chuyen tien mua hang"
            );
            processTransferRequest(validator, invalidBankAndAccRequest);

            // 4. KỊCH BẢN 4: Request LỖI TỔNG HỢP - Vi phạm nhiều ràng buộc cùng lúc
            log.info("\n--- [KỊCH BẢN 4] Kiểm thử Request LỖI TỔNG HỢP (Thiếu senderAccountId, STK sai định dạng, amount null) ---");
            TransferRequest invalidAllRequest = new TransferRequest(
                    "   ",
                    "ABC123XYZ",
                    "PAYPAL",
                    null,
                    "Noidung".repeat(40) // Vượt quá 255 ký tự
            );
            processTransferRequest(validator, invalidAllRequest);
        }

        log.info("================================================================================");
        log.info("  KẾT THÚC DEMO - RÀNG BUỘC DỮ LIỆU CHẶN ĐỨNG REQUEST LỖI THÀNH CÔNG          ");
        log.info("================================================================================");
    }

    /**
     * Giả lập hàm xử lý nhận TransferRequest, chạy Validation và gửi sang Core Banking nếu hợp lệ.
     */
    private static TransferResponse processTransferRequest(Validator validator, TransferRequest request) {
        log.info("Request nhận vào: {}", request);

        // Kiểm tra validation
        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);

        if (!violations.isEmpty()) {
            log.error("[VALIDATION FAILED] -> Request KHÔNG HỢP LỆ! Tìm thấy {} vi phạm:", violations.size());
            int index = 1;
            for (ConstraintViolation<TransferRequest> violation : violations) {
                log.error("  -> Vi phạm #{}: Trường '{}' | Giá trị sai: '{}' | Thống báo lỗi: {}",
                        index++, violation.getPropertyPath(), violation.getInvalidValue(), violation.getMessage());
            }
            log.warn("[CORE BANKING] -> Giao dịch bị CHẶN ĐỨNG, không được gửi tới Core Banking!");
            return TransferResponse.failed("Dữ liệu đầu vào không hợp lệ: " + violations.size() + " lỗi validation.");
        }

        // Nếu dữ liệu hợp lệ -> chuyển tiếp sang Core Banking xử lý
        String txId = "TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("[VALIDATION PASSED] -> Dữ liệu hợp lệ! Đã chuyển request sang Core Banking...");
        log.info("[CORE BANKING] -> Giao dịch thành công với Transaction ID: {}", txId);
        return TransferResponse.success(txId, "Giao dịch chuyển khoản thành công");
    }
}
