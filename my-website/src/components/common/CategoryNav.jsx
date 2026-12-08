import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getCategories } from "../../api/category/categoryApi.js";
import { categorySearchPath } from "./catalogPaths.js";

export default function CategoryNav() {
  const [categories, setCategories] = useState([]);
  useEffect(() => {
    const request = new AbortController();
    getCategories({ signal: request.signal, skipAuth: true }).then((data) => {
      if (request.signal.aborted || !Array.isArray(data)) return;
      setCategories(data.filter((item) => item.status === "ACTIVE" && !item.parentId && item.slug).sort((a, b) => (a.displayOrder ?? 0) - (b.displayOrder ?? 0)));
    }).catch(() => { /* Thanh phụ: lỗi thì ẩn, trang chủ và bộ lọc đã có thông báo riêng. */ });
    return () => request.abort();
  }, []);
  if (!categories.length) return null;
  return <nav aria-label="Danh mục" className="flex min-w-0 flex-1 gap-1 overflow-x-auto border-l pl-4">
    {categories.map((category) => <Link key={category.id} to={categorySearchPath(category, new URLSearchParams({ categoryId: category.id, includeChildren: "true" }))} className="flex min-h-10 shrink-0 items-center rounded-lg px-3 text-sm text-muted-foreground hover:bg-accent hover:text-accent-foreground">{category.name}</Link>)}
  </nav>;
}
