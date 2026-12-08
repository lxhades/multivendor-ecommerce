import { Button } from "@/components/ui/button";
import { useEffect, useRef, useState } from "react";
import { resubmitShopRegistration } from "../../api/shop/sellerShopApi.js";
import { getSession } from "../../api/auth/authSession.js";
import { authErrorMessage } from "../auth/authHelpers.js";
import { toast } from "../common/toast.js";
import { readBusinessInfo } from "../shop/shopRegistrationModel.js";
import BusinessInfoFields from "./BusinessInfoFields.jsx";

/** Sửa hồ sơ kinh doanh và nộp lại khi shop đang chờ duyệt hoặc bị từ chối. */
export default function SellerRegistrationForm({ shop, sellerId, onSaved, onBusyChange }) {
  const [pending, setPending] = useState(false);
  const [error, setError] = useState("");
  const lock = useRef(false);
  const requestRef = useRef(null);
  useEffect(() => () => requestRef.current?.abort(), []);

  async function submit(event) {
    event.preventDefault();
    if (lock.current || getSession()?.userId !== sellerId) return;
    let business;
    try { business = readBusinessInfo(new FormData(event.currentTarget)); }
    catch (failure) { setError(failure.message); toast.error(failure.message); return; }
    lock.current = true; setPending(true); setError(""); onBusyChange(true);
    const request = new AbortController(); requestRef.current = request;
    try {
      const saved = await resubmitShopRegistration(shop.id, business, { signal: request.signal });
      if (request.signal.aborted || getSession()?.userId !== sellerId) return;
      if (saved?.id !== shop.id || saved.sellerId !== sellerId) throw new Error("Chưa xác minh được kết quả nộp hồ sơ. Hãy tải lại thông tin.");
      toast.success("Đã nộp lại hồ sơ, vui lòng chờ admin duyệt.");
      onSaved(saved);
    } catch (failure) {
      if (request.signal.aborted) return;
      const message = authErrorMessage(failure, "Không nộp được hồ sơ. Vui lòng thử lại.");
      setError(message); toast.error(message);
    } finally {
      lock.current = false;
      if (!request.signal.aborted) { setPending(false); onBusyChange(false); }
      requestRef.current = null;
    }
  }

  return <form onSubmit={submit} aria-busy={pending} className="rounded-xl border border-border bg-card p-5 sm:p-7">
    <h3 className="text-lg font-bold">Hồ sơ kinh doanh</h3>
    <p className="mt-1 text-sm text-muted-foreground">Chỉnh sửa và nộp lại hồ sơ để admin xem xét.</p>
    <fieldset disabled={pending} className="mt-5 grid gap-5">
      <BusinessInfoFields business={shop.business} />
      <Button variant="default" type="submit" className="min-h-12 w-fit rounded-lg bg-primary px-5 text-sm font-bold text-white hover:bg-primary/90 disabled:opacity-50">{pending ? "Đang nộp…" : shop.status === "REJECTED" ? "Nộp lại hồ sơ" : "Cập nhật hồ sơ"}</Button>
    </fieldset>
    {error && <p role="alert" className="mt-4 text-sm text-destructive">{error}</p>}
  </form>;
}
