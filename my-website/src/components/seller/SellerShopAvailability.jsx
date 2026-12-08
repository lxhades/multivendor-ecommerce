import { useRef, useState } from "react";
import { Button } from "@/components/ui/button";
import { closeSellerShop, reopenSellerShop } from "../../api/shop/sellerShopApi.js";
import { authErrorMessage } from "../auth/authHelpers.js";
import ConfirmDialog from "../common/ConfirmDialog.jsx";
import { toast } from "../common/toast.js";

/** Tạm đóng hoặc mở lại cửa hàng; chỉ hiện với shop ACTIVE hoặc CLOSED. */
export default function SellerShopAvailability({ shop, onChanged }) {
  const [confirming, setConfirming] = useState(false);
  const [pending, setPending] = useState(false);
  const lock = useRef(false);
  if (shop.status !== "ACTIVE" && shop.status !== "CLOSED") return null;
  const closing = shop.status === "ACTIVE";
  async function change() {
    if (lock.current) return;
    lock.current = true; setPending(true);
    try {
      if (closing) await closeSellerShop(shop.id);
      else await reopenSellerShop(shop.id);
      toast.success(closing ? "Đã đóng cửa hàng." : "Đã mở lại cửa hàng.");
      setConfirming(false);
      onChanged();
    } catch (failure) {
      toast.error(authErrorMessage(failure, "Không đổi được trạng thái cửa hàng."));
    } finally { lock.current = false; setPending(false); }
  }
  return <section className="flex flex-wrap items-center justify-between gap-3 rounded-xl border bg-card p-4">
    <div><h3 className="font-bold">{closing ? "Cửa hàng đang mở" : "Cửa hàng đang đóng"}</h3><p className="text-sm text-muted-foreground">{closing ? "Đóng khi bạn tạm ngừng bán." : "Mở lại để tiếp tục bán."}</p></div>
    <Button type="button" variant={closing ? "outline" : "default"} onClick={() => setConfirming(true)}>{closing ? "Đóng cửa hàng" : "Mở lại cửa hàng"}</Button>
    <ConfirmDialog isOpen={confirming} title={closing ? "Đóng cửa hàng?" : "Mở lại cửa hàng?"} message={closing ? "Cửa hàng sẽ ngừng hoạt động cho đến khi bạn mở lại." : "Cửa hàng sẽ hoạt động trở lại."} confirmText={closing ? "Đóng cửa hàng" : "Mở lại"} isDanger={closing} busy={pending} onConfirm={change} onCancel={() => setConfirming(false)} />
  </section>;
}
