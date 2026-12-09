import "./HalloweenCreatures.css";

const creatureList = {
  pumpkin: { className: "hw-pumpkin", glyph: "🎃" },
  ghost: { className: "hw-ghost", glyph: "👻" },
  spider: { className: "hw-spider", glyph: "🕷️" },
};

/**
 * Ma, bí ngô, nhện ẩn hiện định kỳ trên màn hình (trang trí, không chặn thao tác).
 * Dùng: <HalloweenCreatures /> hoặc <HalloweenCreatures show={["ghost", "spider"]} />.
 */
export default function HalloweenCreatures({ show = Object.keys(creatureList) }) {
  return <div aria-hidden="true">
    {show.filter((name) => creatureList[name]).map((name) => {
      const { className, glyph } = creatureList[name];
      return <span key={name} className={`hw-creature ${className}`}>{glyph}</span>;
    })}
  </div>;
}
