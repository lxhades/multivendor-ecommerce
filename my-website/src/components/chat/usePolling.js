import { useEffect, useRef } from "react";

/** Gọi `task` ngay rồi lặp sau mỗi `interval`; tạm dừng khi tab bị ẩn, không chồng request. */
export function usePolling(task, interval, key) {
  const latest = useRef(task);
  useEffect(() => { latest.current = task; });
  useEffect(() => {
    const request = new AbortController();
    let timer;
    let running = false;
    async function tick() {
      clearTimeout(timer);
      if (running || request.signal.aborted || document.hidden) return;
      running = true;
      try { await latest.current(request.signal); }
      catch { /* task tự hiển thị lỗi; lần sau thử lại */ }
      running = false;
      if (!request.signal.aborted) timer = setTimeout(tick, interval);
    }
    document.addEventListener("visibilitychange", tick);
    void tick();
    return () => { request.abort(); clearTimeout(timer); document.removeEventListener("visibilitychange", tick); };
  }, [interval, key]);
}
