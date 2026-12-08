import { Link } from "react-router-dom";
import { cn } from "@/lib/utils";

export default function Brand({ className }) {
  return <Link to="/" aria-label="ShopHub — Trang chủ" className={cn("flex w-fit shrink-0 items-center gap-2.5 rounded-lg", className)}>
    <span aria-hidden="true" className="grid w-9 overflow-hidden rounded-lg bg-secondary pb-1.5">
      <span className="awning !h-3 [mask-size:18px_100%] [background-size:36px_100%]" />
      <span className="mx-auto mt-1 h-3 w-3.5 rounded-t-sm bg-card" />
    </span>
    <span data-brand-name className="text-lg font-extrabold tracking-tight">ShopHub</span>
  </Link>;
}
