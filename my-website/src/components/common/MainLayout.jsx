import StorefrontScroll from "./StorefrontScroll.jsx";
import { useCart } from "../cart/useCart.js";
import { Outlet, useLocation } from "react-router-dom";
import WorkspaceHeader from "./WorkspaceHeader.jsx";
import Header from "./Header.jsx";
import Footer from "./Footer.jsx";
import ScrollButtons from "./ScrollButtons.jsx";
import AiChatPopup from "../chat/AiChatPopup.jsx";

export default function MainLayout({ auth }) {
  const owner = auth.checking || auth.sessionError ? null : auth.user?.userId ?? "guest";
  return <CartLayout key={owner ?? "pending"} auth={auth} owner={owner} />;
}

function CartLayout({ auth, owner }) {
  const cart = useCart(owner);
  const { pathname } = useLocation();
  const area = /^\/seller(\/|$)/.test(pathname) ? "Kênh người bán" : /^\/admin(\/|$)/.test(pathname) ? "Quản trị" : null;
  return (
    <div className="app-surface flex min-h-dvh flex-col bg-background text-foreground">
      <StorefrontScroll />
      {area ? <WorkspaceHeader auth={auth} area={area} /> : <Header auth={auth} cart={cart} />}
      <main id="main-content" tabIndex={-1} className="min-w-0 flex-1 outline-none">
        <Outlet context={{ auth, cart }} /> 
        
      </main>
      {!area && <Footer />}
      <ScrollButtons />
      {/* Chỉ ở khu mua sắm; ẩn ở trang tin nhắn để không che ô nhập. */}
      {!area && auth.user?.role !== "ADMIN" && <AiChatPopup hidden={pathname === "/messages"} />}
    </div>
  );
}