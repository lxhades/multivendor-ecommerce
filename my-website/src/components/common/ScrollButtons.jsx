import { useEffect, useState } from "react";
import { ChevronDown, ChevronUp } from "lucide-react";
import { cn } from "@/lib/utils";

const button = "grid size-11 place-items-center rounded-full border bg-card text-primary shadow-md transition-[opacity,transform,background-color] duration-200 ease-out hover:bg-primary hover:text-primary-foreground active:scale-95";

// Nút nổi: lên đầu trang / xuống cuối trang. Chỉ hiện nút còn có ích ở vị trí hiện tại.
export default function ScrollButtons() {
  const [state, setState] = useState({ up: false, down: false });
  useEffect(() => {
    let frame = 0;
    function update() {
      frame = 0;
      const max = document.documentElement.scrollHeight - window.innerHeight;
      const up = window.scrollY > 300, down = max > 600 && window.scrollY < max - 300;
      setState((current) => current.up === up && current.down === down ? current : { up, down });
    }
    function schedule() { if (!frame) frame = requestAnimationFrame(update); }
    update();
    window.addEventListener("scroll", schedule, { passive: true });
    window.addEventListener("resize", schedule);
    const observer = new ResizeObserver(schedule);
    observer.observe(document.body);
    return () => { cancelAnimationFrame(frame); window.removeEventListener("scroll", schedule); window.removeEventListener("resize", schedule); observer.disconnect(); };
  }, []);
  function go(top) {
    const reduce = matchMedia("(prefers-reduced-motion: reduce)").matches;
    window.scrollTo({ top, behavior: reduce ? "auto" : "smooth" });
  }
  return <div className="fixed right-4 bottom-[calc(9.5rem+env(safe-area-inset-bottom))] z-40 grid gap-2 md:right-6 md:bottom-24">
    <button type="button" aria-label="Lên đầu trang" tabIndex={state.up ? 0 : -1} onClick={() => go(0)} className={cn(button, !state.up && "pointer-events-none translate-y-2 opacity-0")}><ChevronUp aria-hidden="true" className="size-5" /></button>
    <button type="button" aria-label="Xuống cuối trang" tabIndex={state.down ? 0 : -1} onClick={() => go(document.documentElement.scrollHeight)} className={cn(button, !state.down && "pointer-events-none translate-y-2 opacity-0")}><ChevronDown aria-hidden="true" className="size-5" /></button>
  </div>;
}
