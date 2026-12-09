import { orderDate } from "./orderHelpers.js";

const steps = [
  { key: "placed", label: "Đã đặt", icon: "🧾" },
  { key: "processing", label: "Đang xử lý", icon: "📦" },
  { key: "shipping", label: "Đang giao", icon: "🚚" },
  { key: "delivered", label: "Đã giao", icon: "✅" },
];
const reached = { PENDING_PAYMENT: 0, PENDING: 0, CONFIRMED: 1, PROCESSING: 1, SHIPPED: 2, DELIVERED: 3 };

export default function OrderTimeline({ order }) {
  if (order.orderStatus === "CANCELLED") return <p role="status" className="rounded-xl border border-destructive/30 bg-destructive-soft p-4 text-sm text-destructive">Đơn hàng đã hủy lúc {orderDate(order.updatedAt)}.</p>;
  const current = reached[order.orderStatus] ?? 0;
  return <ol aria-label="Tiến độ đơn hàng" className="grid grid-cols-4 gap-2 rounded-xl border border-border p-4">
    {steps.map((step, index) => {
      const done = index <= current;
      return <li key={step.key} aria-current={index === current ? "step" : undefined} className="relative grid justify-items-center gap-1 text-center">
        {index > 0 && <span aria-hidden="true" className={`absolute right-1/2 top-5 h-0.5 w-full -translate-y-1/2 ${index <= current ? "bg-primary" : "bg-border"}`} />}
        <span aria-hidden="true" className={`relative z-[1] grid size-10 place-items-center rounded-full border-2 text-lg ${done ? "border-primary bg-primary/10" : "border-border bg-card opacity-60"}`}>{step.icon}</span>
        <span className={`text-xs font-semibold sm:text-sm ${done ? "text-foreground" : "text-muted-foreground"}`}>{step.label}</span>
        <span className="text-[11px] text-muted-foreground">{index === 0 ? orderDate(order.createdAt) : index === current ? orderDate(order.updatedAt) : ""}</span>
      </li>;
    })}
  </ol>;
}
