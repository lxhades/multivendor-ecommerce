import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { toast } from "../common/toast.js";
import { useEffect, useRef, useState } from "react";
import { Link, useNavigate, useOutletContext } from "react-router-dom";
import { Minus, Plus } from "lucide-react";
import { loadCartItem, cartError } from "./cartRequests.js";
import { flyToCart } from "./flyToCart.js";
import { MAX_QUANTITY, validQuantity } from "./cartModel.js";

export default function AddToCart({ product, variant, availableQuantity }) {
  const { cart } = useOutletContext();
  const [quantity, setQuantity] = useState("1");
  const [pending, setPending] = useState(false);
  const controller = useRef(null);
  const navigate = useNavigate();
  const lock = useRef(false);
  useEffect(() => () => controller.current?.abort(), []);
  const inCart = cart.items.find((item) => item.variantId === variant.id)?.quantity ?? 0;
  const remaining = Math.max(0, Math.min(MAX_QUANTITY, availableQuantity) - inCart);

  async function add(event) {
    event.preventDefault();
    const checkout = event.nativeEvent.submitter?.value === "checkout";
    if (lock.current || !cart.ready) return;
    const amount = Number(quantity);
    if (!validQuantity(amount)) { toast.error("Nhập số lượng là số nguyên dương hợp lệ."); return; }
    const request = new AbortController();
    controller.current = request; lock.current = true; setPending(true);
    try {
      const { snapshot, availableQuantity: freshStock } = await loadCartItem(product.id, variant.id, { signal: request.signal });
      if (request.signal.aborted) return;
      if (cart.add(snapshot, amount, freshStock)) {
        if (checkout) navigate("/cart?checkout=1");
        else { flyToCart(document.querySelector("[data-fly-source]")); setQuantity("1"); }
      }
    } catch (failure) { if (!request.signal.aborted) toast.error(cartError(failure)); }
    finally { lock.current = false; if (!request.signal.aborted) setPending(false); controller.current = null; }
  }

  return <form onSubmit={add} aria-busy={pending} className="grid gap-3 border-t border-border/60 pt-4">
    {inCart > 0 && <p className="text-sm text-muted-foreground">Đã có {inCart.toLocaleString("vi-VN")} sản phẩm này trong giỏ.</p>}
    <div className="flex flex-wrap items-end gap-3">
      <div className="grid gap-2 text-sm font-semibold">
        <label htmlFor={`quantity-${variant.id}`}>Số lượng</label>
        <div className="flex gap-1">
          <Button type="button" variant="outline" size="icon" aria-label="Giảm số lượng" disabled={pending || !cart.ready || Number(quantity) <= 1} onClick={() => setQuantity(String(Math.max(1, Math.floor(Number(quantity) || 1) - 1)))}><Minus aria-hidden="true" /></Button>
          <Input id={`quantity-${variant.id}`} type="number" min="1" max={remaining || 1} step="1" required value={quantity} onChange={(event) => setQuantity(event.target.value)} disabled={pending || !cart.ready || remaining === 0} className="w-20 text-center" />
          <Button type="button" variant="outline" size="icon" aria-label="Tăng số lượng" disabled={pending || !cart.ready || Number(quantity) >= remaining} onClick={() => setQuantity(String(Math.min(remaining, Math.floor(Number(quantity) || 0) + 1)))}><Plus aria-hidden="true" /></Button>
        </div>
      </div>
    </div>
    <div className="grid gap-2 sm:grid-cols-2">
      <Button type="submit" variant="outline" size="lg" disabled={pending || !cart.ready || remaining === 0}>{pending ? "Đang kiểm tra…" : "Thêm vào giỏ"}</Button>
      <Button type="submit" value="checkout" size="lg" disabled={pending || !cart.ready || remaining === 0} className="cta-glow bg-marigold text-marigold-foreground hover:bg-marigold/90">Thêm và thanh toán giỏ</Button>
    </div>
    {!cart.ready && <p className="text-sm text-muted-foreground">Vui lòng xác minh phiên tài khoản trước khi thêm vào giỏ.</p>}
    {cart.ready && remaining === 0 && availableQuantity > 0 && <p className="text-sm text-muted-foreground">Số lượng trong giỏ đã đạt tồn kho hiện có.</p>}
    {inCart > 0 && <Link to="/cart" className="inline-flex min-h-11 w-fit items-center rounded text-sm font-semibold text-primary underline">Xem giỏ hàng</Link>}
    {cart.warning && <p role="alert" className="text-sm text-warning">{cart.warning}</p>}
  </form>;
}
