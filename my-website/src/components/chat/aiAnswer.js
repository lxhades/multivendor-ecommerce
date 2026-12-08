// Tách câu trả lời markdown đơn giản (đoạn, gạch đầu dòng, **đậm**) thành dữ liệu để React hiển thị an toàn.
export function inlineParts(text) {
  return text.split(/\*\*(.+?)\*\*/g)
    .map((value, index) => ({ text: value, bold: index % 2 === 1 }))
    .filter((part) => part.text);
}

export function answerBlocks(answer) {
  const blocks = [];
  for (const raw of String(answer ?? "").split("\n")) {
    const line = raw.trim();
    if (!line) continue;
    const bullet = line.match(/^(?:[-*•]|\d+\.)\s+(.*)$/);
    if (!bullet) {
      blocks.push({ type: "text", parts: inlineParts(line.replace(/^#{1,6}\s+/, "")) });
      continue;
    }
    if (blocks.at(-1)?.type !== "list") blocks.push({ type: "list", items: [] });
    blocks.at(-1).items.push(inlineParts(bullet[1]));
  }
  return blocks;
}

export function assistantError(error) {
  if (error?.code === "ECONNABORTED") return "Trợ lý phản hồi quá lâu. Bạn thử hỏi lại.";
  if (error?.response?.status === 429) return "Bạn hỏi hơi nhanh. Đợi một chút rồi thử lại.";
  return "Chưa kết nối được trợ lý. Bạn thử lại sau.";
}
