import { useRef, useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { completeRefund, getRefunds } from "../../api/payment/paymentApi.js";
import { authErrorMessage } from "../../components/auth/authHelpers.js";
import { EmptyState, ErrorState } from "../../components/common/StateBlock.jsx";
import { toast } from "../../components/common/toast.js";
import { useLoad } from "../../components/common/useLoad.js";
import { orderDate } from "../../components/order/orderHelpers.js";
import { money } from "../../components/product/productHelpers.js";

const tabs = [["PENDING", "Chờ hoàn"], ["COMPLETED", "Đã hoàn"]];

function RefundRow({ refund, onDone }) {
  const [reference, setReference] = useState("");
  const [pending, setPending] = useState(false);
  const lock = useRef(false);

  async function submit(event) {
    event.preventDefault();
    if (lock.current || !reference.trim()) return;
    lock.current = true; setPending(true);
    try {
      await completeRefund(refund.id, reference.trim());
      toast.success("Đã ghi nhận hoàn tiền.");
    } catch (failure) {
      toast.error(authErrorMessage(failure, "Chưa xác nhận được. Kiểm tra lại danh sách trước khi thử tiếp."));
    } finally {
      lock.current = false; setPending(false);
      onDone();
    }
  }

  return <li className="grid gap-3 rounded-xl border bg-card p-4 text-sm lg:grid-cols-[minmax(0,1fr)_auto] lg:items-center">
    <div className="min-w-0">
      <p className="text-lg font-bold text-primary">{money.format(refund.amount)}</p>
      <p>{refund.reason}</p>
      <p className="mt-1 text-xs break-all text-muted-foreground">{refund.orderId ? `Đơn ${refund.orderId}` : `Checkout ${refund.checkoutId}`} · Khách {refund.buyerId}</p>
      <p className="text-xs text-muted-foreground">Yêu cầu lúc {orderDate(refund.createdAt)}{refund.completedAt && ` · Hoàn lúc ${orderDate(refund.completedAt)}, mã ${refund.transferReference}`}</p>
    </div>
    {refund.status === "PENDING" && <form onSubmit={submit} className="flex flex-wrap gap-2">
      <Input aria-label="Mã giao dịch chuyển tiền" placeholder="Mã giao dịch" maxLength={100} value={reference} onChange={(event) => setReference(event.target.value)} className="w-48" />
      <Button type="submit" disabled={pending || !reference.trim()}>Xác nhận đã hoàn</Button>
    </form>}
  </li>;
}

export default function AdminRefundsPage() {
  const [status, setStatus] = useState("PENDING");
  const refunds = useLoad(status, (signal) => getRefunds(status, { signal }), "Không tải được danh sách hoàn tiền.");

  return <div className="grid gap-5">
    <div>
      <h1 className="text-2xl font-bold">Hoàn tiền</h1>
      <p className="text-sm text-muted-foreground">Chuyển tiền cho khách ngoài hệ thống, rồi nhập mã giao dịch để ghi nhận.</p>
    </div>
    <div className="flex gap-2">
      {tabs.map(([value, label]) => <Button key={value} type="button" variant={status === value ? "default" : "outline"} aria-pressed={status === value} onClick={() => setStatus(value)}>{label}</Button>)}
    </div>
    {refunds.error ? <ErrorState message={refunds.error} onRetry={refunds.reload} />
      : !refunds.data ? <Skeleton className="h-28 w-full" />
        : refunds.data.length === 0 ? <EmptyState title={status === "PENDING" ? "Không có khoản nào chờ hoàn" : "Chưa hoàn khoản nào"} />
          : <ul className="grid gap-3">{refunds.data.map((refund) => <RefundRow key={refund.id} refund={refund} onDone={refunds.reload} />)}</ul>}
  </div>;
}
