import { useEffect, useRef, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { ArrowLeft, MessageCircle, Send } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { cn } from "@/lib/utils";
import { getConversation, getConversations, getMessages, markConversationRead, sendMessage } from "../../api/chat/chatApi.js";
import { authErrorMessage } from "../auth/authHelpers.js";
import { EmptyState, ErrorState } from "../common/StateBlock.jsx";
import { toast } from "../common/toast.js";
import { mergeMessages, messageTime } from "./chatModel.js";
import { usePolling } from "./usePolling.js";

/** Khung nhắn tin dùng chung cho người mua (side=BUYER) và người bán (side=SELLER). */
export default function Messenger({ side }) {
  const [params, setParams] = useSearchParams();
  const selected = params.get("c");
  const [list, setList] = useState({});
  const [opened, setOpened] = useState(null);
  const [attempt, setAttempt] = useState(0);

  usePolling(async (signal) => {
    try {
      const data = await getConversations(side, { signal });
      if (!Array.isArray(data)) throw new Error("Danh sách tin nhắn không hợp lệ.");
      if (!signal.aborted) setList({ items: data });
    } catch (failure) {
      if (!signal.aborted) setList((current) => (current.items ? current : { error: authErrorMessage(failure, "Không tải được tin nhắn.") }));
    }
  }, 20000, `${side}:${attempt}`);

  // Cuộc mới chưa có tin nhắn không nằm trong danh sách, nên tải riêng.
  const inList = list.items?.find((item) => item.id === selected);
  useEffect(() => {
    if (!selected || inList) return;
    const request = new AbortController();
    getConversation(selected, { signal: request.signal })
      .then((data) => { if (!request.signal.aborted) setOpened(data); })
      .catch(() => { if (!request.signal.aborted) setOpened(null); });
    return () => request.abort();
  }, [selected, inList]);
  const current = inList ?? (opened?.id === selected ? opened : null);
  const items = list.items && current && !inList ? [current, ...list.items] : list.items;

  const open = (id) => setParams(id ? { c: id } : {});

  if (list.error) return <ErrorState message={list.error} onRetry={() => { setList({}); setAttempt((value) => value + 1); }} />;
  return <div className="grid h-[min(70dvh,40rem)] min-h-96 min-w-0 overflow-hidden rounded-xl border bg-card md:grid-cols-[17rem_minmax(0,1fr)]">
    <div className={cn("min-h-0 overflow-y-auto border-r", selected && "hidden md:block")}>
      {!items ? <p role="status" className="p-4 text-sm text-muted-foreground">Đang tải tin nhắn…</p>
        : !items.length ? <p className="p-4 text-sm text-muted-foreground">{side === "BUYER" ? "Chưa có cuộc trò chuyện. Bấm \"Nhắn tin\" ở trang sản phẩm hoặc cửa hàng." : "Chưa có khách nào nhắn tin."}</p>
        : <ul className="divide-y">{items.map((item) => <li key={item.id}>
          <button type="button" aria-current={item.id === selected} onClick={() => open(item.id)} className={cn("flex w-full items-start gap-2 p-3 text-left hover:bg-accent/60", item.id === selected && "bg-accent")}>
            <span className="min-w-0 flex-1">
              <span className="block truncate text-sm font-bold">{item.title}</span>
              <span className={cn("block truncate text-sm", item.unread ? "font-semibold" : "text-muted-foreground")}>{item.lastMessage ?? "Chưa có tin nhắn"}</span>
              <span className="block text-xs text-muted-foreground">{messageTime(item.lastMessageAt)}</span>
            </span>
            {item.unread > 0 && item.id !== selected && <span className="min-w-5 shrink-0 rounded-full bg-marigold px-1.5 text-center text-xs font-bold text-marigold-foreground"><span className="sr-only">Chưa đọc: </span>{item.unread > 99 ? "99+" : item.unread}</span>}
          </button>
        </li>)}</ul>}
    </div>
    <div className={cn("min-h-0 min-w-0", !selected && "hidden md:block")}>
      {selected ? <Thread key={selected} id={selected} title={current?.title ?? "Cuộc trò chuyện"} onBack={() => open(null)} />
        : <div className="grid h-full place-items-center p-4"><EmptyState icon={MessageCircle} title="Chọn một cuộc trò chuyện." /></div>}
    </div>
  </div>;
}

function Thread({ id, title, onBack }) {
  const [messages, setMessages] = useState(null);
  const [error, setError] = useState("");
  const [draft, setDraft] = useState("");
  const [pending, setPending] = useState(false);
  const [hasOlder, setHasOlder] = useState(false);
  const box = useRef(null);
  const lock = useRef(false);
  const lastId = useRef(null);
  // Giữ nguyên clientId khi gửi lại cùng nội dung để server không tạo tin trùng.
  const outgoing = useRef(null);

  usePolling(async (signal) => {
    try {
      const after = lastId.current;
      const data = await getMessages(id, after === null ? {} : { after }, { signal });
      if (!Array.isArray(data)) throw new Error("Tin nhắn không hợp lệ.");
      if (signal.aborted) return;
      setError("");
      if (after === null) setHasOlder(data.length === 50);
      setMessages((current) => mergeMessages(current ?? [], data));
      if (data.length) lastId.current = data[data.length - 1].id;
      if (after === null || data.some((message) => !message.mine)) await markConversationRead(id);
    } catch (failure) {
      if (!signal.aborted) setError(authErrorMessage(failure, "Không tải được tin nhắn."));
    }
  }, 4000, id);

  const newest = messages?.at(-1)?.id;
  useEffect(() => { if (box.current) box.current.scrollTop = box.current.scrollHeight; }, [newest]);

  async function loadOlder() {
    try {
      const data = await getMessages(id, { before: messages[0].id });
      setHasOlder(data.length === 50);
      setMessages((current) => mergeMessages(current, data));
    } catch (failure) { toast.error(authErrorMessage(failure, "Không tải được tin cũ.")); }
  }

  async function submit(event) {
    event.preventDefault();
    const content = draft.trim();
    if (!content || lock.current) return;
    if (outgoing.current?.content !== content) outgoing.current = { content, clientId: crypto.randomUUID() };
    lock.current = true; setPending(true);
    try {
      const sent = await sendMessage(id, outgoing.current.clientId, content);
      // Không dời lastId: tin của người kia gửi trước đó vẫn phải được lần tải sau lấy về.
      setMessages((current) => mergeMessages(current ?? [], [sent]));
      outgoing.current = null;
      setDraft("");
    } catch (failure) {
      toast.error(authErrorMessage(failure, "Chưa gửi được tin nhắn. Bấm gửi lại."));
    } finally { lock.current = false; setPending(false); }
  }

  return <div className="flex h-full min-h-0 flex-col">
    <div className="flex items-center gap-2 border-b px-3 py-2">
      <Button type="button" variant="ghost" size="sm" className="md:hidden" aria-label="Quay lại danh sách" onClick={onBack}><ArrowLeft aria-hidden="true" /></Button>
      <h2 className="min-w-0 truncate font-bold">{title}</h2>
    </div>
    <div ref={box} role="log" aria-label="Nội dung trò chuyện" className="min-h-0 flex-1 space-y-2 overflow-y-auto bg-background p-3">
      {error && <p role="alert" className="text-center text-sm text-destructive">{error}</p>}
      {!messages && !error && <p role="status" className="text-center text-sm text-muted-foreground">Đang tải…</p>}
      {hasOlder && <div className="text-center"><Button type="button" variant="outline" size="sm" onClick={() => void loadOlder()}>Xem tin cũ hơn</Button></div>}
      {messages && !messages.length && <p className="text-center text-sm text-muted-foreground">Hãy gửi lời chào đầu tiên.</p>}
      {messages?.map((message) => <div key={message.id} className={cn("flex", message.mine ? "justify-end" : "justify-start")}>
        <div className={cn("max-w-[80%] rounded-2xl px-3 py-2 text-sm", message.mine ? "bg-primary text-primary-foreground" : "border bg-card")}>
          <p className="break-words whitespace-pre-wrap">{message.content}</p>
          <p className={cn("mt-1 text-right text-[11px]", message.mine ? "text-white/70" : "text-muted-foreground")}>{messageTime(message.createdAt)}</p>
        </div>
      </div>)}
    </div>
    <form onSubmit={submit} className="flex items-end gap-2 border-t p-3">
      <Textarea aria-label="Nội dung tin nhắn" placeholder="Nhập tin nhắn…" rows={1} maxLength={1000} value={draft} onChange={(event) => setDraft(event.target.value)}
        onKeyDown={(event) => { if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing) { event.preventDefault(); event.currentTarget.form.requestSubmit(); } }}
        className="max-h-32 min-h-11 flex-1 resize-none" />
      <Button type="submit" disabled={pending || !draft.trim()} aria-label="Gửi tin nhắn" className="min-h-11"><Send aria-hidden="true" /></Button>
    </form>
  </div>;
}
