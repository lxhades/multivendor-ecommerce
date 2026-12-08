import { useState } from "react";
import { getUnreadMessages } from "../../api/chat/chatApi.js";
import { usePolling } from "./usePolling.js";

/** Số tin chưa đọc theo hai phía { buyer, seller }; lỗi thì giữ số cũ. */
export function useUnreadMessages(enabled = true) {
  const [unread, setUnread] = useState({ buyer: 0, seller: 0 });
  usePolling(async (signal) => {
    if (!enabled) return;
    const data = await getUnreadMessages({ signal });
    if (!signal.aborted && Number.isFinite(data?.buyer)) setUnread(data);
  }, 20000, enabled);
  return unread;
}
