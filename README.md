RikkeiPay Assistant - BT1: Thiết Kế DTO & Ràng Buộc Dữ Liệu Giao Dịch Chuyển Khoản

Phân hệ lõi giao tiếp dữ liệu giữa RikkeiPay AI Agent và hệ thống Core Banking.

📌 Mục Tiêu Bài Tập
1. Thiết kế Java Record `TransferRequest` đại diện cho yêu cầu chuyển khoản ngân hàng.
2. Thiết kế Java Record `TransferResponse` đại diện cho kết quả giao dịch phản hồi từ Core Banking.
3. Áp dụng Jakarta Bean Validation (`@NotNull`, `@NotBlank`, `@DecimalMin`, `@Pattern`, `@Size`) trực tiếp trên `TransferRequest` để đảm bảo:
   - Số tiền (`amount`): Phải sử dụng `BigDecimal`, không được null và phải từ 10,000 VND trở lên.
   - Số tài khoản nhận (`receiverAccountNumber`): Không được rỗng, chỉ gồm từ 6 đến 20 chữ số.
   - Mã ngân hàng nhận (`bankCode`): Không được rỗng, nằm trong danh sách ngân hàng hợp lệ (`VCB`, `TCB`, `MB`, `ACB`, `CTG`, `BIDV`, `VPB`, `TPB`, `STB`, `VIB`).
   - Tài khoản nguồn (`senderAccountId`): Không được để trống.
   - Nội dung (`description`): Tối đa 255 ký tự.

---

📁 Cấu Trúc Thư Mục Dự Án
```text
BT1/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── rikkeisoft/
    │               └── rikkeipay/
    │                   ├── Main.java
    │                   └── dto/
    │                       ├── TransactionStatus.java
    │                       ├── TransferRequest.java
    │                       └── TransferResponse.java
    └── test/
        └── java/
            └── com/
                └── rikkeisoft/
                    └── rikkeipay/
                        └── dto/
                            └── TransferRequestValidationTest.java
```

---

🚀 Hướng Dẫn Biên Dịch & Chạy Dự Án

1. Chạy Unit Test với JUnit 5
Sử dụng Maven để chạy bộ test tự động kiểm thử 8 kịch bản validation:
```bash
mvn clean test
```

2. Chạy Lớp Demo Minh Chứng Console
Chạy hàm `Main.java` để xem log console thực tế giả lập việc nhận request không hợp lệ và bị cơ chế Validation chặn đứng:
```bash
mvn exec:java '-Dexec.mainClass=com.rikkeisoft.rikkeipay.Main'
```

---

🔗 Đóng Gói & Đẩy Lên GitHub
Để khởi tạo Git repository độc lập cho BT1 và nộp bài:
```bash
git init
git add .
git commit -m "feat(bt1): implement TransferRequest and TransferResponse DTOs with Jakarta Validation"
git branch -M main
git remote add origin <URL_REPOSITORY_GITHUB_CUA_BAN>
git push -u origin main
```
