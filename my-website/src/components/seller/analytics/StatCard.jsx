import { TrendingDown, TrendingUp } from "lucide-react";
import { cn } from "@/lib/utils";

/** `higherIsBetter=false` đảo màu cho chỉ số như tỷ lệ hủy. */
export default function StatCard({ icon: Icon, label, value, change, unit = "%", higherIsBetter = true, hint, featured }) {
  const good = change > 0 === higherIsBetter;
  const Trend = change > 0 ? TrendingUp : TrendingDown;
  return <div className={cn("min-w-0 rounded-xl border p-4", featured ? "border-primary bg-primary text-primary-foreground" : "bg-card")}>
    <p className="flex items-center gap-2 text-sm font-semibold">
      <span className={cn("grid size-9 shrink-0 place-items-center rounded-lg", featured ? "bg-white/15 text-marigold" : "bg-accent text-primary")}><Icon aria-hidden="true" className="size-5" /></span>
      {label}
    </p>
    <p className="mt-3 text-xl font-extrabold break-words tabular-nums 2xl:text-2xl">{value}</p>
    {change !== undefined && change !== null && <p className={cn("mt-1 flex items-center gap-1 text-sm font-bold", featured ? "text-white" : change === 0 ? "text-muted-foreground" : good ? "text-success" : "text-destructive")}>
      {change !== 0 && <Trend aria-hidden="true" className="size-4" />}
      {change > 0 ? "+" : ""}{change.toLocaleString("vi-VN")}{unit}
    </p>}
    <p className={cn("mt-1 text-xs", featured ? "text-white/75" : "text-muted-foreground")}>{hint}</p>
  </div>;
}
