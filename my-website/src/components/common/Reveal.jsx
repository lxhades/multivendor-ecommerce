import { useEffect, useRef, useState } from "react";

// Hiện dần khi cuộn tới, chỉ một lần. Không có IntersectionObserver thì hiện ngay.
export default function Reveal({ as: Tag = "div", delay = 0, className = "", children, ...props }) {
  const ref = useRef(null);
  const [visible, setVisible] = useState(() => typeof IntersectionObserver === "undefined");
  useEffect(() => {
    const node = ref.current;
    if (visible || !node) return;
    const observer = new IntersectionObserver(([entry]) => { if (entry.isIntersecting) { setVisible(true); observer.disconnect(); } }, { rootMargin: "0px 0px -80px 0px" });
    observer.observe(node);
    return () => observer.disconnect();
  }, [visible]);
  return <Tag ref={ref} data-visible={visible} style={delay ? { transitionDelay: `${delay}ms` } : undefined} className={`reveal ${className}`} {...props}>{children}</Tag>;
}
