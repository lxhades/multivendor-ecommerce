import { Link, Navigate, useSearchParams } from "react-router-dom";
import { Button } from "@/components/ui/button";
import CategoryList from "../../components/category/CategoryList";
import ProductListPage from "../product/ProductListPage";
import Reveal from "../../components/common/Reveal.jsx";
import ShopMarquee from "../../components/shop/ShopMarquee.jsx";
import HalloweenCreatures from "../../components/common/HalloweenCreatures.jsx";
import BestSellers from "../../components/product/BestSellers.jsx";

const homePageStyles = {
  page: "mx-auto grid w-full max-w-7xl grid-cols-1 gap-12 px-4 py-5 sm:px-6 lg:gap-16 lg:px-8 lg:py-8",
  hero: "grid grid-cols-1 overflow-hidden rounded-2xl bg-secondary text-secondary-foreground md:grid-cols-[minmax(0,1.1fr)_minmax(0,1fr)]",
  title: "display-type text-4xl sm:text-5xl lg:text-6xl",
  description: "max-w-lg text-base text-white/75",
  primary: "cta-glow bg-marigold text-marigold-foreground hover:bg-marigold/90",
  secondary: "border-white/30 bg-transparent text-white hover:border-white hover:bg-white/10 hover:text-white",
  section: "grid gap-5",
  sectionHeader: "flex flex-wrap items-end justify-between gap-3",
  sectionTitle: "text-2xl font-extrabold",
};

export default function HomePage() {
  const [params] = useSearchParams();
  if (["q", "categoryId", "shopId", "minPrice", "maxPrice"].some((name) => params.has(name))) return <Navigate to={`/search?${params}`} replace />;
  return <div className="bg-[#e9e2f1] shadow-[0_5rem_0_0_#e9e2f1]"><HalloweenCreatures /><div className={homePageStyles.page}>
    <section className={homePageStyles.hero}>
      <div className="grid content-center justify-items-start gap-5 p-6 sm:p-9 lg:p-12">
        <h1 className={homePageStyles.title}>Halloween<br /><span className="text-marigold">trên ShopHub</span></h1>
        <p className={homePageStyles.description}>Dạo qua các gian hàng, chọn món cho đêm hội và đặt chung trong một giỏ.</p>
        <div className="flex flex-wrap gap-3">
          <Button asChild size="lg" className={homePageStyles.primary}><Link to="/search">Mua ngay</Link></Button>
          <Button asChild size="lg" variant="outline" className={homePageStyles.secondary}><Link to="/shops">Ghé cửa hàng</Link></Button>
        </div>
      </div>
      <img src="/halloween-market.svg" alt="" width="700" height="620" fetchPriority="high" className="parallax h-48 w-full object-cover md:h-full md:max-h-96" />
    </section>
    <ShopMarquee />
    <Reveal><CategoryList /></Reveal>
    <BestSellers />
    <Reveal as="section" className={homePageStyles.section} aria-label="Khám phá sản phẩm">
      <div className={homePageStyles.sectionHeader}>
        <h2 className={homePageStyles.sectionTitle}>Sản phẩm trên phố</h2>
        <Button asChild variant="outline"><Link to="/search">Xem tất cả</Link></Button>
      </div>
      <ProductListPage />
    </Reveal>
  </div></div>;
}
