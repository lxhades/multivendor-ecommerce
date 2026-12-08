import axiosClient from "../axiosClient.js";

const base = "/api/ai/chat";
const GUEST_KEY = "market-lane-ai-guest";

// Khách chưa đăng nhập cần mã riêng, nếu không mọi khách dùng chung một bộ nhớ hội thoại.
function guestId() {
  let id = sessionStorage.getItem(GUEST_KEY);
  if (!id) {
    id = crypto.randomUUID?.() ?? `${Date.now()}-${Math.random().toString(36).slice(2)}`;
    sessionStorage.setItem(GUEST_KEY, id);
  }
  return id;
}

const config = () => ({ headers: { "X-Guest-Id": guestId() } });

// Mô hình trả lời chậm hơn API thường nên cần timeout dài hơn.
export const askAssistant = async (message, conversationId) =>
  (await axiosClient.post(base, { message, conversationId }, { ...config(), timeout: 60000 })).data;

export const clearAssistant = (conversationId) =>
  axiosClient.delete(`${base}/${encodeURIComponent(conversationId)}`, config());
