/** Đọc form sửa hồ sơ, khớp ràng buộc của PUT /auth/me. */
export function readProfileInput(form) {
  const fullName = String(form.get("fullName") ?? "").trim();
  const phone = String(form.get("phone") ?? "").trim();
  const avatarUrl = String(form.get("avatarUrl") ?? "").trim();
  if (!fullName) throw new Error("Tên không được để trống.");
  if (fullName.length > 100) throw new Error("Tên tối đa 100 ký tự.");
  if (!/^0[0-9]{9}$/.test(phone)) throw new Error("Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.");
  if (avatarUrl.length > 500) throw new Error("Đường dẫn ảnh đại diện quá dài.");
  if (avatarUrl && !/^https?:\/\/\S+$/.test(avatarUrl)) throw new Error("Đường dẫn ảnh phải bắt đầu bằng http:// hoặc https://.");
  return { fullName, phone, avatarUrl };
}
