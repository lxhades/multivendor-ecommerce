import { useState } from "react";
import { useNavigate, useOutletContext } from "react-router-dom";
import { MessageCircle } from "lucide-react";
import { Button } from "@/components/ui/button";
import { openConversation } from "../../api/chat/chatApi.js";
import { authErrorMessage } from "../auth/authHelpers.js";
import { toast } from "../common/toast.js";

/** Mở cuộc trò chuyện với cửa hàng; ẩn với admin và chủ shop. */
export default function ChatButton({ shop }) {
  const auth = useOutletContext()?.auth;
  const navigate = useNavigate();
  const [pending, setPending] = useState(false);
  if (!auth || auth.user?.role === "ADMIN" || (auth.user && auth.user.userId === shop.sellerId)) return null;

  async function open() {
    if (!auth.user) { navigate("/login"); return; }
    setPending(true);
    try {
      const conversation = await openConversation(shop.id);
      navigate(`/messages?c=${encodeURIComponent(conversation.id)}`);
    } catch (failure) {
      toast.error(authErrorMessage(failure, "Chưa mở được khung nhắn tin."));
      setPending(false);
    }
  }

  return <Button type="button" variant="outline" disabled={pending} onClick={() => void open()} className="min-h-11 w-fit">
    <MessageCircle aria-hidden="true" />{pending ? "Đang mở…" : "Nhắn tin"}
  </Button>;
}
