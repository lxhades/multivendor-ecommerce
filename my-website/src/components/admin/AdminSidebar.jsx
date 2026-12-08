import { LayoutDashboard, UsersRound, Store, Shapes, PackageCheck, ReceiptText, ChartNoAxesCombined, Wallet, Undo2 } from "lucide-react";
import WorkspaceNav from "../common/WorkspaceNav.jsx";
const links = [
  ["/admin", "Tổng quan", LayoutDashboard, true],
  "Tài khoản và gian hàng",
  ["/admin/users", "Người dùng", UsersRound],
  ["/admin/shops", "Cửa hàng", Store],
  "Danh mục hàng hóa",
  ["/admin/categories", "Danh mục", Shapes],
  ["/admin/products", "Duyệt sản phẩm", PackageCheck],
  "Tài chính và hỗ trợ",
  ["/admin/reports", "Doanh thu", ChartNoAxesCombined],
  ["/admin/settlements", "Đối soát", Wallet],
  ["/admin/refunds", "Hoàn tiền", Undo2],
  ["/admin/orders", "Tra cứu đơn", ReceiptText],
];
export default function AdminSidebar() {
  return <WorkspaceNav title="Quản trị hệ thống" label="Điều hướng quản trị" links={links} />;
}
