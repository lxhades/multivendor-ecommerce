import { useEffect, useRef, useState } from "react";
import { RotateCcw, SendHorizontal, Sparkles, X } from "lucide-react";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";
import { askAssistant, clearAssistant } from "../../api/chat/aiApi.js";
import { answerBlocks, assistantError } from "./aiAnswer.js";

const suggestions = ["Gợi ý quà tặng dưới 300.000 đ", "Sàn có những danh mục nào?", "Tìm đèn bàn để đọc sách"];

const renderParts = (parts) => parts.map((part, index) => (part.bold ? <strong key={index}>{part.text}</strong> : part.text));

function Answer({ text }) {
  return <div className="grid gap-1.5">
    {answerBlocks(text).map((block, index) => (block.type === "list"
      ? <ul key={index} className="grid list-disc gap-1 pl-4">{block.items.map((parts, item) => <li key={item}>{renderParts(parts)}</li>)}</ul>
      : <p key={index}>{renderParts(block.parts)}</p>))}
  </div>;
}

// Popup trợ lý mua sắm. Hội thoại giữ trong lúc còn ở trang, backend nhớ ngữ cảnh theo conversationId.
export default function AiChatPopup({ hidden }) {
  const [open, setOpen] = useState(false);
  const [messages, setMessages] = useState([]);
  const [draft, setDraft] = useState("");
  const [pending, setPending] = useState(false);
  const [error, setError] = useState("");
  const conversation = useRef(null);
  const turn = useRef(0);
  const log = useRef(null);
  const input = useRef(null);
  const trigger = useRef(null);

  useEffect(() => { if (open && !hidden) input.current?.focus(); }, [open, hidden]);
  useEffect(() => { log.current?.scrollTo({ top: log.current.scrollHeight }); }, [messages, pending, error, open]);

  async function ask(text) {
    const message = text.trim();
    if (!message || pending) return;
    const current = ++turn.current;
    setDraft("");
    setError("");
    setPending(true);
    setMessages((list) => [...list, { role: "user", text: message }]);
    try {
      const reply = await askAssistant(message, conversation.current);
      if (current !== turn.current) return;
      conversation.current = reply.conversationId;
      setMessages((list) => [...list, { role: "assistant", text: reply.answer || "Mình chưa có câu trả lời cho câu này." }]);
    } catch (failure) {
      if (current !== turn.current) return;
      setError(assistantError(failure));
      setDraft(message);
      setMessages((list) => list.slice(0, -1));
    } finally {
      if (current === turn.current) setPending(false);
    }
  }

  function restart() {
    turn.current += 1;
    if (conversation.current) clearAssistant(conversation.current).catch(() => {});
    conversation.current = null;
    setMessages([]);
    setError("");
    setPending(false);
    input.current?.focus();
  }

  function close() {
    setOpen(false);
    // Nút mở chỉ xuất hiện lại sau khi popup đóng.
    requestAnimationFrame(() => trigger.current?.focus());
  }

  if (hidden) return null;
  const floating = "fixed right-4 bottom-[calc(4.5rem+env(safe-area-inset-bottom))] z-50 md:right-6 md:bottom-6";

  if (!open) return <button ref={trigger} type="button" onClick={() => setOpen(true)} aria-haspopup="dialog"
    className={cn(floating, "flex h-13 items-center gap-2 rounded-full bg-secondary px-4 text-sm font-bold text-secondary-foreground shadow-lg outline-none transition-transform focus-visible:ring-3 focus-visible:ring-ring active:scale-97")}>
    <Sparkles aria-hidden="true" className="size-5 text-marigold" />Hỏi trợ lý AI
  </button>;

  return <section role="dialog" aria-label="Trợ lý mua sắm AI" onKeyDown={(event) => { if (event.key === "Escape") close(); }}
    className={cn(floating, "flex h-[min(34rem,calc(100dvh-10rem))] w-[calc(100vw-2rem)] max-w-96 flex-col overflow-hidden rounded-2xl border bg-card text-card-foreground shadow-2xl")}>
    <header className="flex items-center gap-2 bg-secondary py-2 pr-2 pl-4 text-secondary-foreground">
      <Sparkles aria-hidden="true" className="size-5 shrink-0 text-marigold" />
      <h2 className="min-w-0 flex-1 truncate text-sm font-bold">Trợ lý mua sắm</h2>
      <button type="button" onClick={restart} disabled={messages.length === 0} aria-label="Cuộc trò chuyện mới" title="Cuộc trò chuyện mới" className="grid size-10 place-items-center rounded-lg hover:bg-white/10 disabled:opacity-40"><RotateCcw aria-hidden="true" className="size-4" /></button>
      <button type="button" onClick={close} aria-label="Đóng trợ lý" title="Đóng" className="grid size-10 place-items-center rounded-lg hover:bg-white/10"><X aria-hidden="true" className="size-5" /></button>
    </header>

    <div ref={log} role="log" aria-live="polite" className="flex min-h-0 flex-1 flex-col gap-3 overflow-y-auto overscroll-contain p-3 text-sm wrap-anywhere">
      {messages.length === 0 && <div className="grid justify-items-start gap-2">
        <p className="text-muted-foreground">Bạn đang tìm gì? Hỏi về sản phẩm, giá hoặc danh mục.</p>
        {suggestions.map((text) => <button key={text} type="button" onClick={() => void ask(text)} className="min-h-10 rounded-lg border px-3 text-left hover:bg-accent hover:text-accent-foreground">{text}</button>)}
      </div>}
      {messages.map((message, index) => <div key={index} className={cn("max-w-[85%] rounded-xl px-3 py-2", message.role === "user" ? "self-end bg-primary text-primary-foreground" : "self-start bg-muted")}>
        <span className="sr-only">{message.role === "user" ? "Bạn: " : "Trợ lý: "}</span>
        {message.role === "user" ? <p className="whitespace-pre-wrap">{message.text}</p> : <Answer text={message.text} />}
      </div>)}
      {pending && <p role="status" className="self-start text-muted-foreground">Trợ lý đang trả lời…</p>}
      {error && <p role="alert" className="text-destructive">{error}</p>}
    </div>

    <form onSubmit={(event) => { event.preventDefault(); void ask(draft); }} className="flex items-end gap-2 border-t p-2">
      <textarea ref={input} value={draft} onChange={(event) => setDraft(event.target.value)} rows={1} maxLength={1000} aria-label="Câu hỏi cho trợ lý" placeholder="Nhập câu hỏi…"
        onKeyDown={(event) => { if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing) { event.preventDefault(); void ask(draft); } }}
        className="field-sizing-content max-h-24 min-h-11 min-w-0 flex-1 resize-none rounded-lg border bg-background px-3 py-2.5 text-base outline-none focus-visible:ring-3 focus-visible:ring-ring sm:text-sm" />
      <Button type="submit" size="icon" className="size-11 shrink-0" disabled={pending || !draft.trim()} aria-label="Gửi câu hỏi"><SendHorizontal aria-hidden="true" className="size-4" /></Button>
    </form>
  </section>;
}
