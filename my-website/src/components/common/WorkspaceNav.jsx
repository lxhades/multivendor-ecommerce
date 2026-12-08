import { NavLink } from "react-router-dom";
import { cn } from "@/lib/utils";

// Điều hướng dùng chung cho kênh người bán và quản trị: sidebar trên desktop, dải cuộn ngang trên mobile.
export default function WorkspaceNav({ label, title, links }) {
  return <aside className="min-w-0 self-start lg:sticky lg:top-22 lg:rounded-xl lg:bg-secondary lg:p-3 lg:text-secondary-foreground">
    <p className="mb-2 hidden px-3 text-sm font-bold lg:block">{title}</p>
    <nav aria-label={label} className="-mx-4 flex gap-1 overflow-x-auto px-4 pb-2 sm:-mx-6 sm:px-6 lg:mx-0 lg:grid lg:px-0 lg:pb-0">
      {links.map((link) => {
        // Chuỗi trong links là tiêu đề nhóm, chỉ hiện ở sidebar desktop.
        if (typeof link === "string") return <p key={link} className="hidden px-3 pt-3 pb-1 text-xs text-white/60 lg:block">{link}</p>;
        const [to, text, Icon, end, badge] = link;
        return <NavLink key={to} to={to} end={Boolean(end)} className={({ isActive }) => cn("flex min-h-11 shrink-0 items-center gap-3 whitespace-nowrap rounded-lg px-3 text-sm font-semibold transition-colors", isActive ? "bg-marigold text-marigold-foreground" : "text-muted-foreground hover:bg-accent hover:text-accent-foreground lg:text-white/75 lg:hover:bg-white/10 lg:hover:text-white")}>
          <Icon className="size-4 shrink-0" aria-hidden="true" />{text}
          {badge > 0 && <span className="ml-auto min-w-5 rounded-full border border-secondary/30 bg-white px-1.5 text-center text-xs font-bold text-secondary"><span className="sr-only">Chưa đọc: </span>{badge > 99 ? "99+" : badge}</span>}
        </NavLink>;
      })}
    </nav>
  </aside>;
}
