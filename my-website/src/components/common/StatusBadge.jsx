import { Badge } from "@/components/ui/badge";

// Màu theo ý nghĩa trạng thái; nhãn tiếng Việt do từng trang truyền vào.
const tones = {
  ACTIVE: "success", DELIVERED: "success", PAID: "success", APPROVED: "success", COMPLETED: "success",
  LOCKED: "danger",
  PENDING: "warning", PENDING_PAYMENT: "warning", UNPAID: "warning", REFUND_PENDING: "warning", SUSPENDED: "warning",
  CONFIRMED: "info", PROCESSING: "info", SHIPPED: "info",
  CANCELLED: "danger", FAILED: "danger", BANNED: "danger", REJECTED: "danger",
};

export default function StatusBadge({ status, children }) {
  return <Badge variant={tones[status] ?? "neutral"} className="px-2.5 py-1">{children ?? status}</Badge>;
}
