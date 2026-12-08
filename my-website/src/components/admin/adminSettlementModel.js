export const settlementStatuses = {
  PENDING_REVIEW: ["Chờ duyệt", "warning"],
  APPROVED: ["Đã duyệt, chờ chuyển tiền", "info"],
  ON_HOLD: ["Tạm giữ", "danger"],
  PAID: ["Đã thanh toán", "success"],
};

/** Ngày đầu và cuối của kỳ "yyyy-MM". */
export function periodRange(period) {
  const [year, month] = period.split("-").map(Number);
  const last = new Date(Date.UTC(year, month, 0)).getUTCDate();
  return { from: `${period}-01`, to: `${period}-${String(last).padStart(2, "0")}` };
}

/** "yyyy-MM" lùi `count` tháng so với ngày "yyyy-MM-dd". */
export function monthsBefore(today, count) {
  const [year, month] = today.split("-").map(Number);
  return new Date(Date.UTC(year, month - 1 - count, 1)).toISOString().slice(0, 7);
}
