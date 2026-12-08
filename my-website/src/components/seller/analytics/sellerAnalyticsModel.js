// Tính toán thuần cho trang thống kê người bán.
export const analyticsRanges = {
  7: { label: "7 ngày", groupBy: "DAY" },
  30: { label: "30 ngày", groupBy: "DAY" },
  90: { label: "90 ngày", groupBy: "WEEK" },
  365: { label: "1 năm", groupBy: "MONTH" },
};

export function addDays(date, days) {
  return new Date(Date.parse(`${date}T00:00:00Z`) + days * 86400000).toISOString().slice(0, 10);
}

/** Kỳ hiện tại kết thúc hôm nay và kỳ liền trước có cùng số ngày. */
export function comparisonRanges(today, days) {
  const from = addDays(today, 1 - days);
  return { current: { from, to: today }, previous: { from: addDays(from, -days), to: addDays(from, -1) } };
}

/** Phần trăm thay đổi; null khi kỳ trước bằng 0 vì không so sánh được. */
export function percentChange(current, previous) {
  if (!previous) return null;
  return Math.round(((current - previous) / previous) * 1000) / 10;
}

/** Ghép doanh thu hai kỳ theo vị trí tính từ cuối (số nhóm tuần/tháng có thể lệch nhau). */
export function revenueSeries(current, previous) {
  const offset = previous.length - current.length;
  return current.map((period, index) => ({
    periodStart: period.periodStart,
    periodEnd: period.periodEnd,
    value: period.revenue,
    previous: previous[index + offset]?.revenue ?? null,
  }));
}

/** Mốc trên của trục tung: 1, 2, 2.5, 5 hoặc 10 nhân lũy thừa của 10. */
export function niceMax(value) {
  if (!(value > 0)) return 4;
  const power = 10 ** Math.floor(Math.log10(value));
  return [1, 2, 2.5, 5, 10].find((step) => step * power >= value) * power;
}

export const statusGroups = [
  { key: "done", label: "Đã giao", color: "var(--primary)", statuses: ["DELIVERED"] },
  { key: "waiting", label: "Đang xử lý", color: "var(--marigold)", statuses: ["PENDING", "PENDING_PAYMENT", "CONFIRMED", "PROCESSING"] },
  { key: "shipping", label: "Đang giao", color: "var(--info)", statuses: ["SHIPPED"] },
  { key: "cancelled", label: "Đã hủy", color: "var(--destructive)", statuses: ["CANCELLED"] },
];

export function groupStatusCounts(counts) {
  const groups = statusGroups.map((group) => ({ ...group, count: group.statuses.reduce((sum, status) => sum + (counts[status] ?? 0), 0) }));
  const total = groups.reduce((sum, group) => sum + group.count, 0);
  return { total, groups: groups.map((group) => ({ ...group, share: total ? (group.count / total) * 100 : 0 })) };
}

/** Điểm trung bình của shop, trọng số theo số đánh giá từng sản phẩm. */
export function shopRating(summaries) {
  const count = summaries.reduce((sum, item) => sum + (item.totalElements || 0), 0);
  if (!count) return { count: 0, average: null };
  const total = summaries.reduce((sum, item) => sum + (item.totalElements ? item.averageRating * item.totalElements : 0), 0);
  return { count, average: total / count };
}
