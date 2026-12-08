import { ChevronLeft, ChevronRight } from "lucide-react";
import { Button } from "@/components/ui/button";

export default function Pagination({ page, totalPages, onPage, label }) {
  const last = Math.max(1, totalPages);
  const pages = [...new Set([1, page - 1, page, page + 1, last].filter((value) => value >= 1 && value <= last))].sort((a, b) => a - b);
  return <nav aria-label={label} className="flex flex-wrap items-center justify-center gap-2">
    <Button type="button" variant="outline" size="icon" aria-label="Trang trước" disabled={page <= 1} onClick={() => onPage(page - 1)}><ChevronLeft aria-hidden="true" /></Button>
    {pages.map((value, index) => <span key={value} className="flex items-center gap-2">
      {index > 0 && value - pages[index - 1] > 1 && <span aria-hidden="true" className="text-muted-foreground">…</span>}
      <Button type="button" size="icon" variant={value === page ? "default" : "outline"} aria-label={`Trang ${value}`} aria-current={value === page ? "page" : undefined} onClick={() => onPage(value)}>{value}</Button>
    </span>)}
    <Button type="button" variant="outline" size="icon" aria-label="Trang sau" disabled={page >= last} onClick={() => onPage(page + 1)}><ChevronRight aria-hidden="true" /></Button>
  </nav>;
}
