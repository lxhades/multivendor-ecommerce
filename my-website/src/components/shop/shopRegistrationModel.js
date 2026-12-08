export const registrationStatusLabels = { PENDING: "Chờ duyệt", REJECTED: "Bị từ chối" };

export function isRegistrationStatus(status) {
  return Object.hasOwn(registrationStatusLabels, status);
}

const BUSINESS_FIELDS = ["ownerName", "businessLicenseNumber", "licenseImageUrl", "taxCode", "bankName", "bankAccountNumber", "bankAccountName"];

/** Đọc và kiểm tra hồ sơ kinh doanh, khớp ràng buộc của BusinessInfoRequest ở backend. */
export function readBusinessInfo(form) {
  const info = Object.fromEntries(BUSINESS_FIELDS.map((name) => [name, String(form.get(name) ?? "").trim()]));
  if (!info.ownerName) throw new Error("Nhập tên chủ cửa hàng.");
  if (info.ownerName.length > 100) throw new Error("Tên chủ cửa hàng tối đa 100 ký tự.");
  if (!info.businessLicenseNumber) throw new Error("Nhập số giấy phép kinh doanh.");
  if (info.businessLicenseNumber.length > 50) throw new Error("Số giấy phép kinh doanh tối đa 50 ký tự.");
  if (!info.licenseImageUrl) throw new Error("Nhập đường dẫn ảnh giấy phép kinh doanh.");
  if (info.licenseImageUrl.length > 500) throw new Error("Đường dẫn ảnh giấy phép quá dài.");
  if (!/^https?:\/\/\S+$/.test(info.licenseImageUrl)) throw new Error("Đường dẫn ảnh giấy phép phải bắt đầu bằng http:// hoặc https://.");
  if (!/^\d{10}(-?\d{3})?$/.test(info.taxCode)) throw new Error("Mã số thuế gồm 10 hoặc 13 chữ số.");
  if (!info.bankName) throw new Error("Nhập tên ngân hàng.");
  if (info.bankName.length > 100) throw new Error("Tên ngân hàng tối đa 100 ký tự.");
  if (!/^\d{6,30}$/.test(info.bankAccountNumber)) throw new Error("Số tài khoản chỉ gồm chữ số (6 đến 30 số).");
  if (!info.bankAccountName) throw new Error("Nhập tên chủ tài khoản.");
  if (info.bankAccountName.length > 100) throw new Error("Tên chủ tài khoản tối đa 100 ký tự.");
  return info;
}

export function readRejectReason(value) {
  const reason = String(value ?? "").trim();
  if (!reason) throw new Error("Nhập lý do từ chối để seller biết cần sửa gì.");
  if (reason.length > 500) throw new Error("Lý do từ chối tối đa 500 ký tự.");
  return reason;
}

/** Hồ sơ nộp gồm ba nhóm để admin đối chiếu nhanh. */
export function businessSections(business) {
  if (!business) return [];
  return [
    ["Chủ cửa hàng", [["Họ tên chủ cửa hàng", business.ownerName]]],
    ["Giấy phép", [["Số giấy phép kinh doanh", business.businessLicenseNumber], ["Mã số thuế", business.taxCode]]],
    ["Ngân hàng nhận tiền", [["Ngân hàng", business.bankName], ["Số tài khoản", business.bankAccountNumber], ["Chủ tài khoản", business.bankAccountName]]],
  ];
}
