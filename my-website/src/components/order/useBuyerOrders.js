import { useEffect, useState } from "react";
import { getBuyerOrders } from "../../api/order/orderApi.js";
import { authErrorMessage } from "../auth/authHelpers.js";
import { validateBuyerOrder } from "./orderHelpers.js";

/** Đơn của người mua, mới nhất trước. Dùng cho trang đơn mua và thông báo. */
export function useBuyerOrders(buyerId) {
  const [result, setResult] = useState(null);
  const [attempt, setAttempt] = useState(0);
  useEffect(() => {
    const request = new AbortController();
    getBuyerOrders({ signal: request.signal }).then((orders) => {
      if (request.signal.aborted) return;
      if (!Array.isArray(orders)) throw new Error("Danh sách đơn hàng không hợp lệ.");
      const checked = orders.map((order) => validateBuyerOrder(order, buyerId));
      setResult({ orders: checked.toSorted((a, b) => (Date.parse(b.createdAt) || 0) - (Date.parse(a.createdAt) || 0)) });
    }).catch((failure) => {
      if (!request.signal.aborted) setResult({ error: authErrorMessage(failure, "Không tải được danh sách đơn hàng.") });
    });
    return () => request.abort();
  }, [buyerId, attempt]);
  function refresh() { setResult(null); setAttempt((value) => value + 1); }
  return { result, refresh };
}
