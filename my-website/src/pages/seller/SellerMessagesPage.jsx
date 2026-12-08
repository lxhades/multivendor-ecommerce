import { useOutletContext } from "react-router-dom";
import Messenger from "../../components/chat/Messenger.jsx";

export default function SellerMessagesPage() {
  const { auth } = useOutletContext();
  return <div className="grid min-w-0 gap-4">
    <div><h2 className="text-2xl font-extrabold">Tin nhắn</h2><p className="text-sm text-muted-foreground">Trả lời khách hỏi về sản phẩm của bạn.</p></div>
    <Messenger key={auth.user.userId} side="SELLER" />
  </div>;
}
