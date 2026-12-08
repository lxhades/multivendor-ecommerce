import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { useEffect, useRef, useState } from "react";
import { approveShop, rejectShop } from "../../api/shop/adminShopApi.js";
import { getSession } from "../../api/auth/authSession.js";
import { authErrorMessage } from "../auth/authHelpers.js";
import { toast } from "../common/toast.js";
import { businessSections } from "../shop/shopRegistrationModel.js";

/** Hồ sơ đăng ký của shop PENDING kèm nút duyệt / từ chối (từ chối bắt buộc có lý do). */
export default function AdminShopReviewPanel({ shop, adminId, onReviewed }) {
  const [mode, setMode] = useState(null);
  const [reason, setReason] = useState("");
  const [pending, setPending] = useState(false);
  const [error, setError] = useState("");
  const lock = useRef(false);
  const controller = useRef(null);
  useEffect(() => () => controller.current?.abort(), []);
  const pendingReview = shop.status === "PENDING";

  async function run(action, success) {
    if (lock.current || getSession()?.userId !== adminId) return;
    lock.current = true; setPending(true); setError("");
    const request = new AbortController(); controller.current = request;
    try {
      const saved = await action(request.signal);
      if (request.signal.aborted) return;
      if (saved?.id !== shop.id) throw new Error("Chưa xác minh được kết quả. Hãy tải lại.");
      toast.success(success); onReviewed(saved);
    } catch (failure) {
      if (request.signal.aborted) return;
      const message = authErrorMessage(failure, "Không xử lý được yêu cầu."); setError(message); toast.error(message);
    } finally { lock.current = false; if (!request.signal.aborted) setPending(false); }
  }

  function decide(event) {
    event.preventDefault();
    const approving = mode === "approve";
    const text = reason.trim();
    if (!text) { setError(approving ? "Nhập lý do duyệt." : "Nhập lý do từ chối."); return; }
    void run((signal) => (approving ? approveShop : rejectShop)(shop.id, text, { signal }), approving ? "Đã duyệt shop." : "Đã từ chối hồ sơ. Seller có thể sửa và nộp lại.");
  }

  const sections = businessSections(shop.business);
  return <section aria-label="Hồ sơ đăng ký cửa hàng" className="grid gap-4 rounded-xl border border-primary/25 bg-accent/40 p-4">
    <h3 className="font-bold">Hồ sơ đăng ký {pendingReview ? "chờ duyệt" : "(đã bị từ chối)"}</h3>
    {!shop.business ? <p className="text-sm text-muted-foreground">Shop này không có hồ sơ kinh doanh (đăng ký trước khi có quy trình duyệt).</p> : <>
      {sections.map(([title, rows]) => <div key={title}><h4 className="text-xs font-semibold uppercase text-muted-foreground">{title}</h4>
        <dl className="mt-2 grid gap-3 text-sm sm:grid-cols-3">{rows.map(([label, value]) => <div key={label}><dt className="text-xs text-muted-foreground">{label}</dt><dd className="mt-1 break-all font-medium">{value || "—"}</dd></div>)}</dl></div>)}
      <div><h4 className="text-xs font-semibold uppercase text-muted-foreground">Ảnh giấy phép</h4>
        <a href={shop.business.licenseImageUrl} target="_blank" rel="noopener noreferrer" className="mt-2 inline-flex min-h-11 items-center break-all text-sm font-semibold text-primary underline">Mở ảnh giấy phép</a></div>
    </>}
    <p className="text-sm"><span className="text-xs text-muted-foreground">Địa chỉ: </span>{shop.address}</p>
    {shop.status === "REJECTED" && <p className="rounded-lg bg-destructive-soft p-3 text-sm text-destructive">Lý do từ chối: {shop.rejectionReason || "—"}</p>}
    {pendingReview && !mode && <div className="flex flex-wrap gap-3">
      <Button type="button" onClick={() => setMode("approve")} className="min-h-11 rounded-lg px-4 text-sm font-bold">Duyệt shop</Button>
      <Button type="button" variant="outline" onClick={() => setMode("reject")} className="min-h-11 rounded-lg border-destructive/30 px-4 text-sm font-semibold text-destructive">Từ chối</Button></div>}
    {pendingReview && mode && <form onSubmit={decide} className="grid gap-3 rounded-lg border border-border bg-card p-4">
      <p className="text-sm">{mode === "approve" ? `Duyệt "${shop.name}"? Shop sẽ hiển thị công khai và bán được hàng.` : `Từ chối "${shop.name}"? Seller có thể sửa hồ sơ và nộp lại.`}</p>
      <label className="grid gap-2 text-sm font-semibold">{mode === "approve" ? "Lý do duyệt (bắt buộc)" : "Lý do từ chối (bắt buộc)"}<Textarea value={reason} onChange={(event) => setReason(event.target.value)} maxLength={500} rows={3} required disabled={pending} /></label>
      <div className="flex flex-wrap gap-3"><Button type="button" variant="outline" disabled={pending} onClick={() => { setMode(null); setReason(""); setError(""); }} className="min-h-11 px-4">Hủy</Button>
        <Button type="submit" variant={mode === "approve" ? "default" : "destructive"} disabled={pending} className="min-h-11 px-4 font-bold">{pending ? "Đang gửi…" : mode === "approve" ? "Xác nhận duyệt" : "Xác nhận từ chối"}</Button></div></form>}
    {error && <p role="alert" className="text-sm text-destructive">{error}</p>}
  </section>;
}
