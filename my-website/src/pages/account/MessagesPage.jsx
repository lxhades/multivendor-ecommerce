import { useOutletContext } from "react-router-dom";
import Messenger from "../../components/chat/Messenger.jsx";

export default function MessagesPage() {
  const { auth } = useOutletContext();
  return <div className="grid min-w-0 gap-4">
    <h1 className="text-2xl font-extrabold">Tin nhắn</h1>
    {auth.user.role === "ADMIN" ? <p className="text-sm text-muted-foreground">Tài khoản quản trị không dùng tin nhắn.</p> : <Messenger key={auth.user.userId} side="BUYER" />}
  </div>;
}
