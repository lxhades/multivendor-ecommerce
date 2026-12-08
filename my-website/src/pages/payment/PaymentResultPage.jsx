import { useEffect, useRef, useState } from "react";
import { CircleCheck, CircleX, Clock, CreditCard } from "lucide-react";
import { Link, useSearchParams } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { getCheckout } from "../../api/order/checkoutApi.js";
import { getPayment, startPayment } from "../../api/payment/paymentApi.js";
import { authErrorMessage } from "../../components/auth/authHelpers.js";
import { toast } from "../../components/common/toast.js";
import { orderDate } from "../../components/order/orderHelpers.js";
import { paymentView } from "../../components/payment/paymentModel.js";
import { money } from "../../components/product/productHelpers.js";

const icons = { success: [CircleCheck, "text-success"], failed: [CircleX, "text-destructive"], pay: [CreditCard, "text-primary"], waiting: [Clock, "text-muted-foreground"] };

// Trang trạng thái thanh toán. Chỉ tin dữ liệu hỏi từ backend, URL chỉ mang mã checkout.
export default function PaymentResultPage() {
  const [params] = useSearchParams();
  const checkoutId = params.get("checkoutId");
  const [state, setState] = useState({});
  const [attempt, setAttempt] = useState(0);
  const [pending, setPending] = useState(false);
  const lock = useRef(false);

  useEffect(() => {
    if (!checkoutId) return undefined;
    const request = new AbortController();
    let timer;
    async function poll() {
      try {
        const checkout = await getCheckout(checkoutId, { signal: request.signal });
        // payment-service nhận lệnh qua Kafka nên có thể chưa có giao dịch ngay.
        const payment = await getPayment(checkoutId, { signal: request.signal }).catch((failure) => {
          if (failure.response?.status === 404) return null;
          throw failure;
        });
        if (request.signal.aborted) return;
        setState({ checkout, payment });
        if (!paymentView(checkout, payment).done) timer = setTimeout(poll, 2500);
      } catch (failure) {
        if (!request.signal.aborted) setState({ error: authErrorMessage(failure, "Không kiểm tra được trạng thái thanh toán.") });
      }
    }
    void poll();
    return () => { request.abort(); clearTimeout(timer); };
  }, [checkoutId, attempt]);

  async function pay() {
    if (lock.current) return;
    lock.current = true; setPending(true);
    try {
      const { paymentUrl } = await startPayment(checkoutId);
      window.location.assign(paymentUrl);
    } catch (failure) {
      toast.error(authErrorMessage(failure, "Chưa mở được cổng thanh toán."));
      lock.current = false; setPending(false);
      setAttempt((value) => value + 1);
    }
  }

  if (!checkoutId) return <p role="alert" className="text-sm text-destructive">Thiếu mã đặt hàng. <Link to="/orders" className="underline">Xem đơn mua</Link></p>;
  if (state.error) return <div role="alert" className="grid justify-items-start gap-3 text-sm text-destructive"><p>{state.error}</p><Button variant="outline" type="button" onClick={() => { setState({}); setAttempt((value) => value + 1); }}>Thử lại</Button></div>;
  if (!state.checkout) return <p role="status" className="text-sm text-muted-foreground">Đang kiểm tra thanh toán…</p>;

  const view = paymentView(state.checkout, state.payment);
  const [Icon, color] = icons[view.kind];
  return <section aria-live="polite" className="mx-auto grid max-w-lg justify-items-center gap-3 rounded-2xl border bg-card p-6 text-center sm:p-8">
    <Icon aria-hidden="true" className={`size-12 ${color}`} />
    <h1 className="text-xl font-bold">{view.title}</h1>
    <p className="text-sm text-muted-foreground">{view.text}</p>
    {state.payment && <p className="text-2xl font-bold text-primary">{money.format(state.payment.amount)}</p>}
    {view.kind === "pay" && <p className="text-xs text-muted-foreground">Hạn thanh toán: {orderDate(state.payment.expiresAt)}</p>}
    <p className="text-xs break-all text-muted-foreground">Mã đặt hàng: {checkoutId}</p>
    <div className="mt-2 flex flex-wrap justify-center gap-2">
      {view.kind === "pay" && <Button type="button" size="lg" disabled={pending} onClick={() => void pay()}>{pending ? "Đang mở cổng…" : view.action}</Button>}
      <Button asChild variant="outline" size="lg"><Link to="/orders">Xem đơn mua</Link></Button>
    </div>
  </section>;
}
