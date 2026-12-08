// Gộp trạng thái checkout (order_service) và giao dịch (payment-service) thành một trạng thái hiển thị.
export function paymentView(checkout, payment) {
  const paid = payment?.status === "SUCCEEDED";
  if (checkout?.status === "COMPLETED") return { kind: "success", title: "Thanh toán thành công", text: "Đơn hàng đã được xác nhận.", done: true };
  if (checkout?.status === "FAILED") return { kind: "failed", title: "Đặt hàng không thành công", text: "Không giữ được hàng nên bạn chưa phải thanh toán.", done: true };
  if (checkout?.status === "EXPIRED") {
    return { kind: "failed", title: "Đã quá hạn thanh toán", text: paid ? "Tiền về sau hạn nên đơn đã hủy. Khoản này sẽ được hoàn lại cho bạn." : "Đơn đã hủy. Bạn có thể đặt lại.", done: true };
  }
  if (paid) return { kind: "waiting", title: "Đã nhận tiền", text: "Đang xác nhận đơn hàng…" };
  if (payment?.status === "EXPIRED") return { kind: "waiting", title: "Đã quá hạn thanh toán", text: "Đang hủy đơn…" };
  if (payment?.status === "PENDING" && checkout?.status === "AWAITING_PAYMENT") {
    return payment.lastAttemptFailed
      ? { kind: "pay", title: "Thanh toán chưa thành công", text: "Đơn vẫn được giữ. Bạn có thể thử lại trước hạn.", action: "Thử lại" }
      : { kind: "pay", title: "Chờ thanh toán", text: "Hàng đã được giữ cho bạn.", action: "Thanh toán ngay" };
  }
  return { kind: "waiting", title: "Đang chuẩn bị thanh toán", text: "Đang xác nhận tồn kho…" };
}
