import { Link } from "react-router-dom";
import { ArrowLeft, PackageCheck, ShoppingBag, Store } from "lucide-react";
import { Button } from "@/components/ui/button";
import Brand from "../common/Brand.jsx";

const authLayoutStyles = {
  page: "app-surface grid min-h-dvh bg-card lg:grid-cols-[minmax(0,5fr)_minmax(0,6fr)]",
  story: "hidden flex-col justify-between gap-10 bg-secondary text-secondary-foreground lg:flex",
  main: "flex min-w-0 flex-col px-4 py-5 sm:px-8",
  form: "m-auto grid w-full max-w-md gap-6 py-8",
};
const benefits = [
  [Store, "Ghé từng cửa hàng và xem sản phẩm của họ"],
  [ShoppingBag, "Mua từ nhiều shop trong cùng một giỏ"],
  [PackageCheck, "Theo dõi trạng thái từng đơn hàng"],
];

export default function AuthLayout({ title, description, children }) {
  return <div className={authLayoutStyles.page}>
    <aside className={authLayoutStyles.story}>
      <div className="awning" aria-hidden="true" />
      <div className="px-12 xl:px-16">
        <h2 className="display-type text-4xl xl:text-5xl">Một con phố,<br />nhiều gian hàng.</h2>
        <ul className="mt-10 grid gap-5">{benefits.map(([Icon, text]) => <li key={text} className="flex items-center gap-4 text-sm text-white/80"><span className="grid size-10 shrink-0 place-items-center rounded-lg bg-white/10"><Icon aria-hidden="true" className="size-5 text-marigold" /></span>{text}</li>)}</ul>
      </div>
      <p className="px-12 pb-8 text-xs text-white/60 xl:px-16">ShopHub</p>
    </aside>
    <div className={authLayoutStyles.main}>
      <nav aria-label="Điều hướng đăng nhập" className="flex items-center justify-between gap-3">
        <Brand />
        <Button asChild variant="ghost"><Link to="/"><ArrowLeft aria-hidden="true" />Trang chủ</Link></Button>
      </nav>
      <main className={authLayoutStyles.form}>
        <div className="grid gap-2">
          <h1 className="text-3xl font-extrabold">{title}</h1>
          <p className="text-sm text-muted-foreground">{description}</p>
        </div>
        {children}
      </main>
    </div>
  </div>;
}
