import { useRef, useState } from "react";
import { Navigate, useOutletContext } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { registerSeller } from "../../api/auth/authApi.js";
import { authErrorMessage } from "../../components/auth/authHelpers.js";
import ConfirmDialog from "../../components/common/ConfirmDialog.jsx";
import { toast } from "../../components/common/toast.js";

const steps = [
  ["Mở quyền bán hàng", "Tài khoản có thêm kênh người bán, vẫn mua hàng như trước."],
  ["Gửi hồ sơ cửa hàng", "Điền tên, địa chỉ và thông tin kinh doanh."],
  ["Chờ duyệt", "Quản trị viên duyệt xong thì cửa hàng được hiển thị và bán hàng."],
];

export default function BecomeSellerPage() {
  const { auth } = useOutletContext();
  // Vai trò đổi sang SELLER thì chuyển thẳng tới form đăng ký cửa hàng.
  if (auth.user.role === "SELLER") return <Navigate to="/seller/shop" replace />;
  if (auth.user.role !== "BUYER") return <Navigate to="/profile" replace />;
  return <Upgrade key={auth.user.userId} auth={auth} />;
}

function Upgrade({ auth }) {
  const [confirming, setConfirming] = useState(false);
  const [pending, setPending] = useState(false);
  const lock = useRef(false);

  async function upgrade() {
    if (lock.current) return;
    lock.current = true; setPending(true);
    try {
      await registerSeller();
      await auth.reloadAccount();
      toast.success("Đã mở quyền bán hàng. Hãy gửi hồ sơ cửa hàng.");
    } catch (failure) {
      // API không đổi gì khi tài khoản đã là người bán nên bấm lại vẫn an toàn.
      toast.error(authErrorMessage(failure, "Chưa đăng ký được. Thử lại, hoặc đăng xuất rồi đăng nhập lại."));
    } finally { lock.current = false; setPending(false); setConfirming(false); }
  }

  return <div className="grid gap-5">
    <div><h1 className="text-2xl font-extrabold">Đăng ký bán hàng</h1><p className="text-sm text-muted-foreground">Mở cửa hàng của bạn trên ShopHub.</p></div>
    <ol className="grid gap-3 sm:grid-cols-3">{steps.map(([title, text], index) => <li key={title} className="rounded-xl border bg-card p-4">
      <span className="grid size-8 place-items-center rounded-full bg-marigold text-sm font-extrabold text-marigold-foreground">{index + 1}</span>
      <h2 className="mt-3 font-bold">{title}</h2><p className="mt-1 text-sm text-muted-foreground">{text}</p>
    </li>)}</ol>
    <Button type="button" className="w-fit" disabled={pending} onClick={() => setConfirming(true)}>Đăng ký làm người bán</Button>
    <ConfirmDialog isOpen={confirming} title="Đăng ký làm người bán?" message={`Tài khoản ${auth.user.email} sẽ có thêm quyền bán hàng.`} confirmText="Đăng ký" busy={pending} onConfirm={upgrade} onCancel={() => setConfirming(false)} />
  </div>;
}
