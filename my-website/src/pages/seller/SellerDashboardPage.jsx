import { Link } from "react-router-dom";
import { Banknote, Package, ReceiptText, Truck } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { getSellerOrderPage } from "../../api/order/sellerOrderApi.js";
import { getSellerSalesReport } from "../../api/order/sellerReportApi.js";
import { getSellerProducts } from "../../api/product/sellerProductApi.js";
import { ErrorState } from "../../components/common/StateBlock.jsx";
import StatusBadge from "../../components/common/StatusBadge.jsx";
import { useLoad } from "../../components/common/useLoad.js";
import { orderDate, orderStatuses } from "../../components/order/orderHelpers.js";
import { money } from "../../components/product/productHelpers.js";
import SellerReportChart from "../../components/seller/SellerReportChart.jsx";
import SellerShopGate from "../../components/seller/SellerShopGate.jsx";
import { validateSellerOrderPage } from "../../components/seller/sellerOrderHelpers.js";
import { initialReportRange, validateSellerReport } from "../../components/seller/sellerReportHelpers.js";

export default function SellerDashboardPage() {
  return <SellerShopGate>{(shop) => <Dashboard key={shop.id} shop={shop} />}</SellerShopGate>;
}

function Dashboard({ shop }) {
  const filters = { ...initialReportRange(), groupBy: "DAY" };
  const sales = useLoad(`sales:${shop.id}`, async (signal) => validateSellerReport(await getSellerSalesReport(shop.id, { ...filters, variantPage: 0, variantSize: 20 }, { signal }), shop.id, filters, "sales", 0), "Không tải được doanh thu.");
  const recent = useLoad(`recent:${shop.id}`, async (signal) => validateSellerOrderPage(await getSellerOrderPage(shop.id, { page: 0, size: 5 }, { signal }), shop.id, 0, 5), "Không tải được đơn hàng.");
  const waiting = useLoad(`waiting:${shop.id}`, async (signal) => validateSellerOrderPage(await getSellerOrderPage(shop.id, { page: 0, size: 5, status: "CONFIRMED" }, { signal }), shop.id, 0, 5), "Không tải được đơn chờ giao.");
  const products = useLoad(`products:${shop.id}`, async (signal) => {
    const list = await getSellerProducts(shop.id, { signal });
    if (!Array.isArray(list)) throw new Error("Danh sách sản phẩm không hợp lệ.");
    return list.filter((product) => !product.deletedAt);
  }, "Không tải được sản phẩm.");
  const names = new Map((products.data ?? []).map((product) => [product.id, product.name]));
  const best = (sales.data?.bestSellingVariants ?? []).slice(0, 5);

  const stats = [
    ["Doanh thu tháng này", sales, sales.data && money.format(sales.data.summary.revenue), Banknote, "/seller/reports"],
    ["Đơn đã giao tháng này", sales, sales.data?.summary.deliveredOrders.toLocaleString("vi-VN"), ReceiptText, "/seller/reports"],
    ["Đơn chờ giao", waiting, waiting.data?.totalElements.toLocaleString("vi-VN"), Truck, "/seller/orders"],
    ["Sản phẩm", products, products.data?.length.toLocaleString("vi-VN"), Package, "/seller/products"],
  ];

  return <div className="grid min-w-0 gap-5">
    <div><h2 className="text-2xl font-extrabold">Tổng quan</h2><p className="text-sm text-muted-foreground">{shop.name}</p></div>
    <ul className="grid grid-cols-2 gap-3 xl:grid-cols-4">{stats.map(([label, source, value, Icon, to]) => <li key={label}>
      <Link to={to} className="grid h-full gap-2 rounded-xl border bg-card p-4 transition-colors hover:border-primary/40">
        <span className="flex items-center justify-between gap-2 text-sm text-muted-foreground">{label}<Icon aria-hidden="true" className="size-4 shrink-0 text-primary" /></span>
        {source.loading ? <Skeleton className="h-8 w-2/3" /> : <strong className="text-xl break-words tabular-nums sm:text-2xl">{source.error ? "—" : value}</strong>}
      </Link>
    </li>)}</ul>

    {sales.error ? <ErrorState message={sales.error} onRetry={sales.reload} /> : sales.data ? <SellerReportChart report={sales.data} kind="sales" /> : <Skeleton className="h-64" />}

    <div className="grid items-start gap-5 xl:grid-cols-[minmax(0,3fr)_minmax(0,2fr)]">
      <Panel title="Đơn hàng gần đây" to="/seller/orders">
        {recent.error ? <ErrorState message={recent.error} onRetry={recent.reload} /> : !recent.data ? <Skeleton className="h-40" /> : !recent.data.orders.length ? <p className="text-sm text-muted-foreground">Chưa có đơn hàng.</p>
          : <ul className="divide-y">{recent.data.orders.map((order) => <li key={order.id} className="flex flex-wrap items-center justify-between gap-2 py-3">
            <div className="min-w-0"><p className="truncate text-sm font-semibold">{order.items[0]?.productName || "Đơn hàng"}</p><p className="text-xs text-muted-foreground">{orderDate(order.createdAt)}</p></div>
            <div className="flex items-center gap-3"><StatusBadge status={order.orderStatus}>{orderStatuses[order.orderStatus] ?? order.orderStatus}</StatusBadge><strong className="text-sm tabular-nums">{money.format(order.totalAmount)}</strong></div>
          </li>)}</ul>}
      </Panel>
      <Panel title="Bán chạy tháng này" to="/seller/reports">
        {sales.loading ? <Skeleton className="h-40" /> : !best.length ? <p className="text-sm text-muted-foreground">{sales.error ? "Chưa tải được dữ liệu." : "Chưa có sản phẩm nào được giao trong tháng."}</p>
          : <ol className="divide-y">{best.map((item) => <li key={item.variantId} className="flex items-center justify-between gap-3 py-3">
            <div className="min-w-0"><p className="truncate text-sm font-semibold">{names.get(item.productId) || item.productName || "Sản phẩm"}</p><p className="text-xs text-muted-foreground">Đã bán {item.soldQuantity.toLocaleString("vi-VN")}</p></div>
            <strong className="shrink-0 text-sm tabular-nums">{money.format(item.revenue)}</strong>
          </li>)}</ol>}
      </Panel>
    </div>
  </div>;
}

function Panel({ title, to, children }) {
  return <section className="min-w-0 rounded-xl border bg-card p-4">
    <div className="mb-2 flex items-center justify-between gap-2"><h3 className="font-bold">{title}</h3><Button asChild variant="ghost" size="sm"><Link to={to}>Xem tất cả</Link></Button></div>
    {children}
  </section>;
}
