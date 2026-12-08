import { useRef, useState } from "react";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { adjustSellerStock, getSellerInventory, getSellerStockMovements, increaseSellerStock } from "../../api/inventory/inventoryApi.js";
import { getSellerProducts } from "../../api/product/sellerProductApi.js";
import { authErrorMessage } from "../../components/auth/authHelpers.js";
import Pagination from "../../components/common/Pagination.jsx";
import { EmptyState, ErrorState } from "../../components/common/StateBlock.jsx";
import { toast } from "../../components/common/toast.js";
import { useLoad } from "../../components/common/useLoad.js";
import { orderDate } from "../../components/order/orderHelpers.js";
import { variantName } from "../../components/product/productHelpers.js";
import SellerShopGate from "../../components/seller/SellerShopGate.jsx";
import { validateVariantStock } from "../../components/seller/sellerInventoryModel.js";

const movementTypes = { INBOUND: "Nhập kho", OUTBOUND: "Xuất kho", ADJUSTMENT: "Điều chỉnh", RESERVE: "Giữ hàng", RELEASE: "Nhả hàng" };
const number = (value) => value.toLocaleString("vi-VN");
const signed = (value) => (value > 0 ? `+${number(value)}` : number(value));

export default function SellerInventoryPage() {
  return <SellerShopGate>{(shop) => <Inventory key={shop.id} shop={shop} />}</SellerShopGate>;
}

/** Tên sản phẩm và phân loại theo variantId; thiếu thì hiển thị mã. */
function variantLabels(products) {
  return new Map((products ?? []).flatMap((product) => (product.variants ?? []).map((variant) => [variant.id, { product: product.name, variant: variantName(variant), sku: variant.sku }])));
}

function Inventory({ shop }) {
  const [view, setView] = useState("stock");
  const products = useLoad(`products:${shop.id}`, (signal) => getSellerProducts(shop.id, { signal }), "Không tải được sản phẩm.");
  const labels = variantLabels(Array.isArray(products.data) ? products.data : []);
  const label = (variantId) => labels.get(variantId) ?? { product: "Phân loại chưa rõ tên", variant: variantId, sku: "" };
  return <div className="grid min-w-0 gap-4">
    <div><h2 className="text-2xl font-extrabold">Tồn kho</h2><p className="text-sm text-muted-foreground">{shop.name}</p></div>
    <div role="group" aria-label="Chế độ xem" className="flex gap-2">
      {[["stock", "Số lượng hiện tại"], ["history", "Lịch sử xuất nhập"]].map(([value, text]) => <Button key={value} type="button" variant={view === value ? "default" : "outline"} aria-pressed={view === value} onClick={() => setView(value)}>{text}</Button>)}
    </div>
    {view === "stock" ? <Stock shopId={shop.id} label={label} /> : <History shopId={shop.id} label={label} />}
  </div>;
}

function Stock({ shopId, label }) {
  const [editing, setEditing] = useState(null);
  const [term, setTerm] = useState("");
  const stock = useLoad(`stock:${shopId}`, async (signal) => {
    const list = await getSellerInventory(shopId, { signal });
    if (!Array.isArray(list)) throw new Error("Danh sách tồn kho không hợp lệ.");
    return list.map((row) => validateVariantStock(row, shopId, row?.productId));
  }, "Không tải được tồn kho.");
  if (stock.error) return <ErrorState message={stock.error} onRetry={stock.reload} />;
  if (!stock.data) return <div role="status"><span className="sr-only">Đang tải tồn kho…</span><Skeleton className="h-64" /></div>;
  const keyword = term.trim().toLocaleLowerCase("vi");
  const rows = stock.data.filter((row) => !keyword || Object.values(label(row.variantId)).join(" ").toLocaleLowerCase("vi").includes(keyword));
  return <>
    <Input type="search" aria-label="Tìm phân loại" placeholder="Tìm theo tên sản phẩm, phân loại hoặc SKU" value={term} onChange={(event) => setTerm(event.target.value)} />
    {!rows.length ? <EmptyState title={stock.data.length ? "Không có phân loại phù hợp." : "Chưa có bản ghi tồn kho."} description={stock.data.length ? undefined : "Tồn kho được tạo khi sản phẩm có phân loại."} />
      : <div className="overflow-x-auto rounded-xl border bg-card"><table className="stack-table w-full text-left text-sm">
        <caption className="sr-only">Tồn kho theo phân loại</caption>
        <thead><tr>{["Sản phẩm", "Trong kho", "Đang giữ", "Có thể bán", "Thao tác"].map((text) => <th key={text} scope="col" className="px-4">{text}</th>)}</tr></thead>
        <tbody className="divide-y">{rows.map((row) => {
          const info = label(row.variantId);
          return <tr key={row.id}>
            <td data-label="Sản phẩm" className="px-4"><p className="font-semibold break-words">{info.product}</p><p className="text-xs break-all text-muted-foreground">{info.variant}{info.sku ? ` · SKU ${info.sku}` : ""}</p></td>
            <td data-label="Trong kho" className="px-4 tabular-nums">{number(row.onHandQuantity)}</td>
            <td data-label="Đang giữ" className="px-4 tabular-nums">{number(row.reservedQuantity)}</td>
            <td data-label="Có thể bán" className={`px-4 font-bold tabular-nums ${row.availableQuantity === 0 ? "text-destructive" : ""}`}>{number(row.availableQuantity)}</td>
            <td data-label="Thao tác" className="px-4"><div className="flex flex-wrap gap-2">
              <Button type="button" size="sm" onClick={() => setEditing({ row, mode: "increase" })}>Nhập hàng</Button>
              <Button type="button" size="sm" variant="outline" onClick={() => setEditing({ row, mode: "adjust" })}>Đặt lại số lượng</Button>
            </div></td>
          </tr>;
        })}</tbody>
      </table></div>}
    {editing && <StockDialog {...editing} info={label(editing.row.variantId)} onClose={() => setEditing(null)} onSaved={() => { setEditing(null); stock.reload(); }} />}
  </>;
}

function StockDialog({ row, mode, info, onClose, onSaved }) {
  const [pending, setPending] = useState(false);
  const lock = useRef(false);
  const increase = mode === "increase";
  async function submit(event) {
    event.preventDefault();
    if (lock.current) return;
    const form = new FormData(event.currentTarget);
    const quantity = Number(form.get("quantity"));
    const note = String(form.get("note") ?? "").trim();
    if (!Number.isSafeInteger(quantity) || quantity < (increase ? 1 : row.reservedQuantity)) { toast.error(increase ? "Số lượng nhập phải là số nguyên dương." : `Số lượng không được thấp hơn ${number(row.reservedQuantity)} đang giữ cho đơn hàng.`); return; }
    if (increase && !note) { toast.error("Nhập lý do nhập kho."); return; }
    lock.current = true; setPending(true);
    try {
      if (increase) await increaseSellerStock(row.variantId, { quantity, note });
      else await adjustSellerStock(row.variantId, quantity);
      toast.success(increase ? "Đã nhập kho." : "Đã cập nhật số lượng.");
      onSaved();
    } catch (failure) {
      // Không tự gửi lại: yêu cầu có thể đã được ghi nhận dù mất phản hồi.
      toast.error(authErrorMessage(failure, "Chưa xác nhận được kết quả. Kiểm tra lại tồn kho trước khi gửi lại."));
      lock.current = false; setPending(false);
    }
  }
  return <Dialog open onOpenChange={(open) => { if (!open && !pending) onClose(); }}>
    <DialogContent>
      <DialogHeader><DialogTitle>{increase ? "Nhập hàng" : "Đặt lại số lượng trong kho"}</DialogTitle><DialogDescription>{info.product} · {info.variant}. Trong kho hiện có {number(row.onHandQuantity)}.</DialogDescription></DialogHeader>
      <form onSubmit={submit} className="grid gap-4">
        <label className="grid gap-2 text-sm font-semibold">{increase ? "Số lượng nhập thêm" : "Số lượng mới"}<Input name="quantity" type="number" step="1" min={increase ? 1 : row.reservedQuantity} defaultValue={increase ? "" : row.onHandQuantity} required disabled={pending} /></label>
        {increase && <label className="grid gap-2 text-sm font-semibold">Lý do<Input name="note" maxLength={500} required placeholder="Ví dụ: nhập lô mới" disabled={pending} /></label>}
        <div className="flex justify-end gap-2"><Button type="button" variant="outline" onClick={onClose} disabled={pending}>Hủy</Button><Button type="submit" disabled={pending}>{pending ? "Đang lưu…" : "Lưu"}</Button></div>
      </form>
    </DialogContent>
  </Dialog>;
}

function History({ shopId, label }) {
  const [type, setType] = useState("");
  const [page, setPage] = useState(0);
  const history = useLoad(`movements:${shopId}:${type}:${page}`, async (signal) => {
    const data = await getSellerStockMovements({ shopId, page, size: 20, ...(type && { type }) }, { signal });
    if (!Array.isArray(data?.items) || !Number.isSafeInteger(data.total)) throw new Error("Lịch sử kho không hợp lệ.");
    return data;
  }, "Không tải được lịch sử kho.");
  const totalPages = history.data ? Math.ceil(history.data.total / 20) : 0;
  return <>
    <label className="flex flex-wrap items-center gap-3 text-sm font-semibold">Loại giao dịch
      <select value={type} onChange={(event) => { setType(event.target.value); setPage(0); }} className="rounded-lg border border-input bg-card px-3">
        <option value="">Tất cả</option>{Object.entries(movementTypes).map(([value, text]) => <option key={value} value={value}>{text}</option>)}
      </select>
    </label>
    {history.error ? <ErrorState message={history.error} onRetry={history.reload} /> : !history.data ? <div role="status"><span className="sr-only">Đang tải lịch sử…</span><Skeleton className="h-64" /></div>
      : !history.data.items.length ? <EmptyState title="Chưa có giao dịch kho." />
      : <div className="overflow-x-auto rounded-xl border bg-card"><table className="stack-table w-full text-left text-sm">
        <caption className="sr-only">Lịch sử xuất nhập kho</caption>
        <thead><tr>{["Thời gian", "Sản phẩm", "Loại", "Thay đổi trong kho", "Thay đổi đang giữ", "Còn lại", "Ghi chú"].map((text) => <th key={text} scope="col" className="px-4">{text}</th>)}</tr></thead>
        <tbody className="divide-y">{history.data.items.map((row) => <tr key={row.id}>
          <td data-label="Thời gian" className="px-4">{orderDate(row.createdAt)}</td>
          <td data-label="Sản phẩm" className="px-4"><p className="break-words">{label(row.variantId).product}</p><p className="text-xs break-all text-muted-foreground">{label(row.variantId).variant}</p></td>
          <td data-label="Loại" className="px-4">{movementTypes[row.type] ?? row.type}</td>
          <td data-label="Trong kho" className="px-4 tabular-nums">{signed(row.onHandDelta)}</td>
          <td data-label="Đang giữ" className="px-4 tabular-nums">{signed(row.reservedDelta)}</td>
          <td data-label="Có thể bán" className="px-4 tabular-nums">{number(row.availableAfter)}</td>
          <td data-label="Ghi chú" className="px-4 break-words text-muted-foreground">{row.note || (row.referenceType === "ORDER" ? "Theo đơn hàng" : "—")}</td>
        </tr>)}</tbody>
      </table></div>}
    {totalPages > 1 && <Pagination label="Phân trang lịch sử kho" page={page + 1} totalPages={totalPages} onPage={(value) => setPage(value - 1)} />}
  </>;
}
