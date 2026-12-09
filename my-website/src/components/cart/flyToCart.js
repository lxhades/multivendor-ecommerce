// Ảnh sản phẩm bay theo đường cong tới biểu tượng giỏ hàng (Web Animations API).
export function flyToCart(source) {
  const target = document.querySelector("[data-cart-icon]");
  if (!source || !target || matchMedia("(prefers-reduced-motion: reduce)").matches) return;
  const from = source.getBoundingClientRect(), to = target.getBoundingClientRect();
  if (!from.width || !to.width) return;
  const ghost = source.cloneNode(false);
  Object.assign(ghost.style, { position: "fixed", left: `${from.left}px`, top: `${from.top}px`, width: `${from.width}px`, height: `${from.height}px`, margin: 0, zIndex: 100, pointerEvents: "none", borderRadius: "12px", objectFit: "contain", background: "white" });
  ghost.setAttribute("aria-hidden", "true");
  document.body.append(ghost);
  const dx = to.left + to.width / 2 - (from.left + from.width / 2), dy = to.top + to.height / 2 - (from.top + from.height / 2);
  const end = `translate(${dx}px, ${dy}px) scale(.1)`;
  const mid = `translate(${dx * 0.5}px, ${dy * 0.5 - 90}px) scale(.5)`;
  ghost.animate([{ transform: "none", opacity: 1 }, { transform: mid, opacity: 0.9, offset: 0.55 }, { transform: end, opacity: 0.4 }], { duration: 700, easing: "cubic-bezier(.4,0,.2,1)" }).finished.catch(() => {}).finally(() => ghost.remove());
}
