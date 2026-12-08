package com.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    
    // NHÓM 1: XÁC THỰC & PHÂN QUYỀN (AUTH)
    
    AUTHENTICATION_REQUIRED(
            HttpStatus.UNAUTHORIZED,
            "Phiên đăng nhập không hợp lệ hoặc đã hết hạn"
    ),
    ACCESS_DENIED(
            HttpStatus.FORBIDDEN,
            "Bạn không có quyền truy cập vào tài nguyên này"
    ),
    EMAIL_NOT_FOUND(
            HttpStatus.UNAUTHORIZED,
            "Email hoặc mật khẩu không đúng"
    ),
    INVALID_PASSWORD(
            HttpStatus.UNAUTHORIZED,
            "Email hoặc mật khẩu không đúng"
    ),
    INVALID_REFRESH_TOKEN(
            HttpStatus.UNAUTHORIZED,
            "Phiên đăng nhập không hợp lệ hoặc đã hết hạn"
    ),
    ACCOUNT_LOCKED(
            HttpStatus.FORBIDDEN,
            "Tài khoản của bạn đã bị khóa"
    ),

    
    // NHÓM 2: NGƯỜI DÙNG & ĐỊA CHỈ (USER)
    
    USER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Không tìm thấy thông tin người dùng"
    ),
    ADDRESS_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Không tìm thấy thông tin địa chỉ"
    ),
    EMAIL_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "Email này đã được sử dụng trên hệ thống"
    ),
    EMAIL_NOT_VERIFIED(
            HttpStatus.FORBIDDEN,
            "Email chưa được xác thực, vui lòng nhập mã OTP đã gửi về email"
    ),
    EMAIL_ALREADY_VERIFIED(
            HttpStatus.CONFLICT,
            "Email đã được xác thực"
    ),
    INVALID_OTP(
            HttpStatus.BAD_REQUEST,
            "Mã xác thực không đúng hoặc đã hết hạn"
    ),
    OTP_TOO_MANY_ATTEMPTS(
            HttpStatus.TOO_MANY_REQUESTS,
            "Bạn đã nhập sai quá nhiều lần, vui lòng yêu cầu gửi lại mã mới"
    ),
    OTP_RESEND_TOO_SOON(
            HttpStatus.TOO_MANY_REQUESTS,
            "Vui lòng đợi một lúc trước khi yêu cầu gửi lại mã"
    ),

    
    // NHÓM 3: CỬA HÀNG & DANH MỤC (SHOP/CATEGORY)
    
    SHOP_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Không tìm thấy shop"
    ),
    SHOP_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "Bạn đã có cửa hàng, không thể tạo thêm"
    ),
    SHOP_NOT_PENDING(
            HttpStatus.CONFLICT,
            "Cửa hàng không ở trạng thái chờ duyệt"
    ),
    SHOP_REGISTRATION_NOT_EDITABLE(
            HttpStatus.CONFLICT,
            "Chỉ sửa được hồ sơ đăng ký khi cửa hàng đang chờ duyệt hoặc bị từ chối"
    ),
    SHOP_STATUS_CHANGE_NOT_ALLOWED(
            HttpStatus.CONFLICT,
            "Không thể chuyển cửa hàng sang trạng thái này"
    ),
    SHOP_TAX_CODE_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "Mã số thuế đã được dùng cho một cửa hàng khác"
    ),
    SHOP_SLUG_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "Slug shop đã tồn tại"
    ),
    CATEGORY_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Không tìm thấy danh mục"
    ),
    CATEGORY_SLUG_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "Slug danh mục đã tồn tại"
    ),

    
    // NHÓM 4: KHO HÀNG (INVENTORY)
    
    INVENTORY_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Không tìm thấy kho hàng"
    ),
    VARIENT_INVENTORY_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Không tìm thấy kho hàng của biến thể (sản phẩm)"
    ),
    INVALID_DOMAIN_RULE(
            HttpStatus.BAD_REQUEST,
            "Dữ liệu không hợp lệ theo quy tắc nghiệp vụ"
    ),
    INVALID_DISPLAY_ORDER(
            HttpStatus.BAD_REQUEST,
            "Thứ tự hiển thị không được là số âm"
    ),
    INVALID_INVENTORY_QUANTITY(
            HttpStatus.BAD_REQUEST,
            "Số lượng tồn kho phải lớn hơn không"
    ),
    STOCK_BELOW_RESERVED_QUANTITY(
            HttpStatus.BAD_REQUEST,
            "Tồn kho không được thấp hơn số lượng đã đặt trước"
    ),
    INSUFFICIENT_STOCK(
            HttpStatus.CONFLICT,
            "Số lượng tồn kho không đủ"
    ),

    
    // NHÓM 5: GIỮ CHỖ TỒN KHO (RESERVATION)
    
    INVALID_RESERVATION_STATUS(
            HttpStatus.CONFLICT,
            "Trạng thái giữ hàng không hợp lệ"
    ),
    STOCK_RESERVATION_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "Không tìm thấy bản ghi giữ chỗ tồn kho"
    ),
    ProductServiceUnavailableException(
            HttpStatus.NOT_FOUND,
            "Dịch vụ sản phẩm hiện không khả dụng"
    ),
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng "),
    INVALID_CANCEL_PENDING_ORDER(HttpStatus.BAD_REQUEST,"Bạn không thể hủy đơn ở trạng thái hiện tại, hãy thử lại khi trạng thái order là CONFIRMED" ),
    ORDER_CANCEL_UNSUPPORTED_PAYMENT(HttpStatus.CONFLICT, "Chưa hỗ trợ hủy đơn thanh toán qua ATM"),
    ORDER_CANCEL_INVALID_STATUS(HttpStatus.CONFLICT, "Chỉ có thể hủy đơn hàng ở trạng thái đã xác nhận"),
    SETTLEMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy bảng quyết toán"),
    SETTLEMENT_INVALID_STATE(HttpStatus.CONFLICT, "Bảng quyết toán không ở trạng thái cho phép thao tác này"),
    SETTLEMENT_PERIOD_NOT_CLOSED(HttpStatus.BAD_REQUEST, "Chỉ quyết toán được các tháng đã kết thúc"),
    INVALID_COMMISSION_RATE(HttpStatus.BAD_REQUEST, "Tỷ lệ hoa hồng phải từ 0% đến 50%"),
    SHOP_PAYOUT_INFO_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "Không lấy được thông tin chi trả của cửa hàng"),
    PAYMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy giao dịch thanh toán"),
    PAYMENT_NOT_PAYABLE(HttpStatus.CONFLICT, "Giao dịch đã thanh toán hoặc đã hết hạn"),
    PAYMENT_AMOUNT_MISMATCH(HttpStatus.CONFLICT, "Số tiền thanh toán không khớp"),
    PAYMENT_CALLBACK_INVALID(HttpStatus.BAD_REQUEST, "Phản hồi thanh toán không hợp lệ"),
    PAYMENT_METHOD_UNSUPPORTED(HttpStatus.BAD_REQUEST, "Phương thức thanh toán chưa được hỗ trợ"),
    REFUND_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy yêu cầu hoàn tiền"),
    REFUND_INVALID(HttpStatus.CONFLICT, "Yêu cầu hoàn tiền không hợp lệ hoặc đã xử lý"),
    SHOP_NOT_OWNED(HttpStatus.FORBIDDEN, "Bạn không sở hữu cửa hàng này"),
    SHOP_OWNERSHIP_UNVERIFIABLE(HttpStatus.SERVICE_UNAVAILABLE, "Không thể xác minh quyền sở hữu cửa hàng");
    private final HttpStatus httpStatus;
    private final String message;
}