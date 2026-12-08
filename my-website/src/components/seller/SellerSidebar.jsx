import { Store, Package, ReceiptText, ChartNoAxesCombined, LayoutDashboard, Boxes, Star, Wallet, MessageCircle } from "lucide-react";
import { useUnreadMessages } from "../chat/useUnreadMessages.js";
import WorkspaceNav from "../common/WorkspaceNav.jsx";
const sections = [
  ["/seller", "Tổng quan", LayoutDashboard, true],
  "Bán hàng",
  ["/seller/orders", "Đơn hàng", ReceiptText],
  ["/seller/messages", "Tin nhắn", MessageCircle],
  ["/seller/products", "Sản phẩm", Package],
  ["/seller/inventory", "Tồn kho", Boxes],
  "Kinh doanh",
  ["/seller/reports", "Thống kê", ChartNoAxesCombined],
  ["/seller/settlements", "Đối soát", Wallet],
  ["/seller/reviews", "Đánh giá", Star],
  "Thiết lập",
  ["/seller/shop", "Cửa hàng", Store],
];
export default function SellerSidebar() {
  const { seller } = useUnreadMessages();
  const links = sections.map((link) => (link[0] === "/seller/messages" ? [...link.slice(0, 3), false, seller] : link));
  return <WorkspaceNav title="Cửa hàng của bạn" label="Điều hướng quản lý cửa hàng" links={links} />;
}
