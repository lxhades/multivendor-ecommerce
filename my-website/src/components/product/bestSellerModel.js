// Ghép bảng xếp hạng với sản phẩm đang bán; sản phẩm đã ẩn thì bỏ qua rồi lấy tiếp.
export function pickBestSellers(ranking, products, limit = 10) {
  const byId = new Map(products.map((product) => [product.id, product]));
  return ranking.filter((entry) => byId.has(entry.productId)).slice(0, limit)
    .map((entry) => ({ product: byId.get(entry.productId), soldQuantity: entry.soldQuantity }));
}
