import { useEffect, useRef, useState } from "react";
import { money } from "../../product/productHelpers.js";
import { periodLabel } from "../sellerReportHelpers.js";
import { niceMax } from "./sellerAnalyticsModel.js";

const height = 260;
const pad = { top: 12, right: 12, bottom: 28, left: 52 };
const compact = new Intl.NumberFormat("vi-VN", { notation: "compact", maximumFractionDigits: 1 });
const shortDate = (value, groupBy) => {
  const [year, month, day] = value.split("-");
  return groupBy === "MONTH" ? `${month}/${year.slice(2)}` : `${day}/${month}`;
};

// Vẽ theo pixel thật (đo bề rộng) để chữ không co lại trên màn hình nhỏ.
export default function RevenueLineChart({ series, report }) {
  const compared = series.some((item) => item.previous !== null);
  const box = useRef(null);
  const [width, setWidth] = useState(0);
  const [active, setActive] = useState(null);
  useEffect(() => {
    const observer = new ResizeObserver(([entry]) => setWidth(Math.floor(entry.contentRect.width)));
    observer.observe(box.current);
    return () => observer.disconnect();
  }, []);

  const max = niceMax(Math.max(...series.flatMap((point) => [point.value, point.previous ?? 0])));
  const inner = Math.max(0, width - pad.left - pad.right);
  const x = (index) => pad.left + (series.length === 1 ? inner / 2 : (index / (series.length - 1)) * inner);
  const y = (value) => pad.top + (1 - value / max) * (height - pad.top - pad.bottom);
  const line = (key) => series.map((point, index) => (point[key] === null ? null : `${x(index)},${y(point[key])}`)).filter(Boolean).join(" ");
  const labelStep = Math.max(1, Math.ceil(series.length / Math.max(2, Math.floor(inner / 56))));
  const point = active === null ? null : series[active];

  function move(event) {
    const offset = event.clientX - event.currentTarget.getBoundingClientRect().left - pad.left;
    setActive(Math.min(series.length - 1, Math.max(0, Math.round((offset / (inner || 1)) * (series.length - 1)))));
  }
  function key(event) {
    if (event.key !== "ArrowLeft" && event.key !== "ArrowRight") return;
    event.preventDefault();
    const step = event.key === "ArrowLeft" ? -1 : 1;
    setActive((current) => Math.min(series.length - 1, Math.max(0, (current ?? series.length - 1) + step)));
  }

  return <div className="min-w-0">
    {compared && <ul className="mb-2 flex flex-wrap gap-4 text-xs text-muted-foreground">
      <li className="flex items-center gap-2"><span aria-hidden="true" className="h-0.5 w-5 bg-primary" />Kỳ này</li>
      <li className="flex items-center gap-2"><span aria-hidden="true" className="w-5 border-t-2 border-dashed border-primary/40" />Kỳ trước</li>
    </ul>}
    <div ref={box} className="relative" style={{ height }}>
      {width > 0 && <svg width={width} height={height} tabIndex={0} role="img" aria-label="Biểu đồ doanh thu. Dùng phím mũi tên trái, phải để xem từng kỳ." onPointerMove={move} onPointerDown={move} onPointerLeave={() => setActive(null)} onKeyDown={key} onBlur={() => setActive(null)} className="block touch-pan-y rounded-lg">
        {[0, 1, 2, 3, 4].map((tick) => <g key={tick}>
          <line x1={pad.left} x2={width - pad.right} y1={y((max * tick) / 4)} y2={y((max * tick) / 4)} stroke="var(--border)" />
          <text x={pad.left - 8} y={y((max * tick) / 4) + 4} textAnchor="end" fontSize="11" fill="var(--muted-foreground)">{compact.format((max * tick) / 4)}</text>
        </g>)}
        {series.map((item, index) => (series.length - 1 - index) % labelStep === 0 && <text key={item.periodStart} x={x(index)} y={height - 8} textAnchor={index === series.length - 1 && series.length > 1 ? "end" : "middle"} fontSize="11" fill="var(--muted-foreground)">{shortDate(item.periodStart, report.groupBy)}</text>)}
        <polygon points={`${x(0)},${y(0)} ${line("value")} ${x(series.length - 1)},${y(0)}`} fill="var(--primary)" opacity="0.1" />
        <polyline points={line("previous")} fill="none" stroke="var(--primary)" strokeOpacity="0.4" strokeWidth="2" strokeDasharray="5 5" />
        <polyline points={line("value")} fill="none" stroke="var(--primary)" strokeWidth="2.5" strokeLinejoin="round" />
        {series.length <= 31 && series.map((item, index) => <circle key={item.periodStart} cx={x(index)} cy={y(item.value)} r="3" fill="var(--card)" stroke="var(--primary)" strokeWidth="2" />)}
        {point && <>
          <line x1={x(active)} x2={x(active)} y1={pad.top} y2={y(0)} stroke="var(--primary)" strokeDasharray="3 3" />
          <circle cx={x(active)} cy={y(point.value)} r="5" fill="var(--primary)" />
        </>}
      </svg>}
      {point && <div aria-live="polite" className="pointer-events-none absolute top-1 z-10 w-48 rounded-lg border bg-card p-2 text-xs shadow-md" style={{ left: Math.min(Math.max(0, x(active) - 96), Math.max(0, width - 192)) }}>
        <p className="text-muted-foreground">{periodLabel(point, report)}</p>
        <p className="font-bold text-primary tabular-nums">{money.format(point.value)}</p>
        {point.previous !== null && <p className="text-muted-foreground tabular-nums">Kỳ trước: {money.format(point.previous)}</p>}
      </div>}
    </div>
  </div>;
}
