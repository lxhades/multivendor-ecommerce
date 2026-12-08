import { useState } from "react";
import { Link } from "react-router-dom";
import { ImageOff, Store } from "lucide-react";
import { Card, CardHeader, CardTitle, CardDescription, CardFooter } from "@/components/ui/card";
import { productPath } from "../common/catalogPaths.js";
import { isVideo, mediaUrls, money } from "./productHelpers.js";
const productCardStyles = {
  card: "group h-full min-w-0 gap-0 overflow-hidden py-0 transition-[border-color,box-shadow] hover:border-primary/40 hover:shadow-raised",
  link: "flex h-full flex-col rounded-xl",
  imageWrap: "grid aspect-square place-items-center overflow-hidden border-b bg-card p-3",
  image: "size-full object-contain transition-transform duration-300 motion-safe:group-hover:scale-[1.04]",
  empty: "flex flex-col items-center gap-2 text-xs text-muted-foreground",
  header: "flex min-w-0 flex-col items-stretch gap-1.5 px-3 pt-3 sm:px-4",
  title: "min-h-10 text-sm font-medium [&>h3]:line-clamp-2 [&>h3]:leading-5",
  shop: "flex min-w-0 items-center gap-1.5 text-xs",
  footer: "mt-auto flex flex-wrap items-baseline justify-between gap-x-2 px-3 pt-2 pb-3 sm:px-4 sm:pb-4",
  price: "text-base font-extrabold text-primary tabular-nums sm:text-lg",
  sold: "text-xs text-muted-foreground",
};
export default function ProductCard({ product }) {
  const [failed, setFailed] = useState(false);
  const image = mediaUrls(product.mediaJson).find((url) => !isVideo(url));
  return <Card className={productCardStyles.card}>
    <Link to={productPath(product)} className={productCardStyles.link}>
      <div className={productCardStyles.imageWrap}>{image && !failed ? <img src={image} alt={product.name} loading="lazy" decoding="async" onError={() => setFailed(true)} className={productCardStyles.image} /> : <span className={productCardStyles.empty}><ImageOff className="size-7" aria-hidden="true" />Chưa có ảnh</span>}</div>
      <CardHeader className={productCardStyles.header}>
        <CardTitle className={productCardStyles.title}><h3>{product.name}</h3></CardTitle>
        {product.shopName && <CardDescription className={productCardStyles.shop}><Store className="size-3.5 shrink-0" aria-hidden="true" /><span className="truncate">{product.shopName}</span></CardDescription>}
      </CardHeader>
      <CardFooter className={productCardStyles.footer}>
        <p className={productCardStyles.price}>{typeof product.minPrice === "number" ? money.format(product.minPrice) : "Chưa có giá"}</p>
        {typeof product.soldCount === "number" && product.soldCount > 0 && <p className={productCardStyles.sold}>Đã bán {product.soldCount.toLocaleString("vi-VN")}</p>}
      </CardFooter>
    </Link>
  </Card>;
}
