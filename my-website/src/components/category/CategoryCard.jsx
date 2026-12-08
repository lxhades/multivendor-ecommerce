import { useState } from "react";
import { Shapes } from "lucide-react";
import { cn } from "@/lib/utils";
import { isMediaUrl } from "../product/productHelpers.js";
const categoryStyles = {
  card: "flex min-h-16 w-full min-w-0 items-center gap-3 rounded-xl border p-2 pr-3 text-left transition-colors",
  selected: "border-primary bg-accent text-accent-foreground",
  idle: "border-border bg-card text-foreground hover:border-primary/40 hover:bg-accent/50",
  imageWrap: "grid size-12 shrink-0 place-items-center overflow-hidden rounded-lg bg-muted",
  image: "size-full object-contain p-1",
  title: "line-clamp-2 text-sm leading-5 font-semibold",
};

export default function CategoryCard({category,selected=false,onSelect}) {
  const [failedUrl,setFailedUrl] = useState(null);
  const image = isMediaUrl(category.imageUrl) ? category.imageUrl : null;
  return <button type="button" aria-pressed={selected} onClick={() => onSelect(category.id)} className={cn(categoryStyles.card,selected ? categoryStyles.selected : categoryStyles.idle)}><span className={categoryStyles.imageWrap}>{image && failedUrl !== image ? <img src={image} alt="" loading="lazy" decoding="async" onError={() => setFailedUrl(image)} className={categoryStyles.image} /> : <Shapes className="size-6 text-primary" aria-hidden="true" />}</span><span className={categoryStyles.title}>{category.name}</span></button>;
}
