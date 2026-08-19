package com.rikkeisoft.rikkeipay.dto;

/**
 * Java Record đại diện cho kết quả xử lý giao dịch chuyển khoản từ Core Banking.
 *
 * @param transactionId Mã giao dịch duy nhất do hệ thống Core Banking sinh ra
 * @param status        Trạng thái giao dịch (SUCCESS hoặc FAILED)
 * @param message       Thông báo chi tiết phản hồi từ hệ thống
 */
public record TransferResponse(
        String transactionId,
        TransactionStatus status,
        String message
) {
    /**
     * Helper method tạo nhanh phản hồi giao dịch thành công.
     */
    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, TransactionStatus.SUCCESS, message);
    }

    /**
     * Helper method tạo nhanh phản hồi giao dịch thất bại.
     */
    public static TransferResponse failed(String message) {
        return new TransferResponse(null, TransactionStatus.FAILED, message);
    }
}
