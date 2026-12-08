// Chu vi 100 nên stroke-dasharray đọc thẳng theo phần trăm.
const radius = 100 / (2 * Math.PI);

export default function OrderStatusDonut({ total, groups }) {
  const arcs = groups.map((group, index) => ({ ...group, start: groups.slice(0, index).reduce((sum, item) => sum + item.share, 0) })).filter((group) => group.share > 0);
  return <div className="flex flex-wrap items-center justify-center gap-5">
    <div className="relative size-40 shrink-0">
      <svg viewBox="0 0 42 42" aria-hidden="true" className="size-full -rotate-90">
        <circle cx="21" cy="21" r={radius} fill="none" stroke="var(--muted)" strokeWidth="7" />
        {arcs.map((group) => <circle key={group.key} cx="21" cy="21" r={radius} fill="none" stroke={group.color} strokeWidth="7" strokeDasharray={`${group.share} ${100 - group.share}`} strokeDashoffset={-group.start} />)}
      </svg>
      <p className="absolute inset-0 grid place-content-center text-center"><strong className="text-2xl font-extrabold tabular-nums">{total.toLocaleString("vi-VN")}</strong><span className="text-xs text-muted-foreground">đơn hàng</span></p>
    </div>
    <ul className="grid min-w-44 flex-1 gap-2 text-sm">
      {groups.map((group) => <li key={group.key} className="flex items-center gap-2">
        <span aria-hidden="true" className="size-3 shrink-0 rounded-full" style={{ background: group.color }} />
        <span className="flex-1">{group.label}</span>
        <span className="text-muted-foreground tabular-nums">{group.count.toLocaleString("vi-VN")}</span>
        <strong className="w-14 text-right tabular-nums">{group.share.toLocaleString("vi-VN", { maximumFractionDigits: 1 })}%</strong>
      </li>)}
    </ul>
  </div>;
}
