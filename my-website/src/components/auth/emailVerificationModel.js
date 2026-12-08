export const OTP_LENGTH = 6;
export const RESEND_COOLDOWN_SECONDS = 60;

/** Giữ lại chữ số, bắt buộc đủ 6 số. */
export function readOtpCode(value) {
  const code = String(value ?? "").replace(/\s+/g, "");
  if (!new RegExp(`^[0-9]{${OTP_LENGTH}}$`).test(code)) throw new Error(`Mã xác thực gồm ${OTP_LENGTH} chữ số.`);
  return code;
}

export function readEmail(value) {
  const email = String(value ?? "").trim();
  if (!email || email.length > 100 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) throw new Error("Vui lòng nhập email hợp lệ.");
  return email;
}

/** Backend trả 403 kèm thông điệp EMAIL_NOT_VERIFIED khi đăng nhập tài khoản chưa xác thực. */
export function isEmailNotVerified(error) {
  return error?.response?.status === 403 && /chưa được xác thực/i.test(String(error.response?.data?.message ?? ""));
}

/** Số giây còn lại trước khi được gửi lại mã (0 nếu đã hết thời gian chờ). */
export function resendSecondsLeft(sentAt, now, cooldown = RESEND_COOLDOWN_SECONDS) {
  return Math.max(0, Math.ceil(cooldown - (now - sentAt) / 1000));
}

export function verifyErrorMessage(error) {
  const status = error?.response?.status;
  const message = error?.response?.data?.message;
  if (status === 429 || status === 400 || status === 409) return message || "Không xác thực được email.";
  if (status >= 500) return "Máy chủ đang gặp sự cố. Vui lòng thử lại sau.";
  return message || (error?.response ? "Không xác thực được email." : "Không kết nối được máy chủ. Vui lòng thử lại.");
}
