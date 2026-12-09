import { useEffect, useRef, useState } from "react";
import { LocateFixed, Maximize2, Minimize2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { toAddressFields } from "./profileModel.js";

const defaultCenter = [10.7769, 106.7009];

// Đổi tọa độ thành địa chỉ bằng Nominatim (OpenStreetMap, miễn phí, ~1 lượt/giây).
async function reverseGeocode(lat, lng, signal) {
  const params = new URLSearchParams({ format: "jsonv2", lat, lon: lng, zoom: "18", addressdetails: "1", "accept-language": "vi" });
  const response = await fetch(`https://nominatim.openstreetmap.org/reverse?${params}`, { signal });
  if (!response.ok) throw new Error("geocode");
  return response.json();
}

/** Chọn vị trí trên OpenStreetMap rồi gọi onPick({ location, detail }). Không cần API key. */
export default function AddressMapPicker({ onPick }) {
  const box = useRef(null);
  const map = useRef(null);
  const marker = useRef(null);
  const request = useRef(null);
  const [status, setStatus] = useState("loading");
  const [message, setMessage] = useState("Bấm vào bản đồ để chọn vị trí nhận hàng.");
  const pickRef = useRef(null);
  const observer = useRef(null);
  const saved = useRef({ center: defaultCenter, zoom: 14, pin: null });
  const [large, setLarge] = useState(false);

  function pick(lat, lng) {
    marker.current?.setLatLng([lat, lng]).addTo(map.current);
    map.current.panTo([lat, lng]);
    request.current?.abort();
    const controller = request.current = new AbortController();
    setMessage("Đang lấy địa chỉ…");
    reverseGeocode(lat, lng, controller.signal).then((result) => {
      if (controller.signal.aborted) return;
      if (!result?.address) { setMessage("Không tìm thấy địa chỉ tại vị trí này, vui lòng nhập tay."); return; }
      onPick(toAddressFields(result));
      setMessage(`Đã chọn: ${result.display_name}. Bạn có thể sửa lại bên dưới.`);
    }).catch(() => { if (!controller.signal.aborted) setMessage("Không lấy được địa chỉ từ bản đồ, vui lòng nhập tay."); });
  }
  useEffect(() => { pickRef.current = pick; });

  // Đổi kích thước thì dựng lại bản đồ trong khung mới (giữ nguyên tâm, mức zoom và ghim) thay vì chỉnh khung đang chạy.
  useEffect(() => {
    let cancelled = false;
    Promise.all([import("leaflet"), import("leaflet/dist/leaflet.css")]).then(([{ default: L }]) => {
      if (cancelled || !box.current) return;
      const view = saved.current;
      map.current = L.map(box.current, { center: view.center, zoom: view.zoom, scrollWheelZoom: large });
      L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", { maxZoom: 19, attribution: "© OpenStreetMap" }).addTo(map.current);
      marker.current = L.circleMarker(view.pin ?? defaultCenter, { radius: 9, color: "#fff", weight: 3, fillColor: "#542a78", fillOpacity: 1 });
      if (view.pin) marker.current.addTo(map.current);
      map.current.on("click", (event) => pickRef.current(event.latlng.lat, event.latlng.lng));
      // Khung có thể chưa có kích thước cuối khi vừa dựng, nên tính lại sau khi bố cục xong.
      requestAnimationFrame(() => map.current?.invalidateSize());
      observer.current = new ResizeObserver(() => map.current?.invalidateSize());
      observer.current.observe(box.current);
      setStatus("ready");
    }).catch(() => { if (!cancelled) setStatus("failed"); });
    return () => {
      cancelled = true; observer.current?.disconnect(); request.current?.abort();
      if (map.current) {
        const center = map.current.getCenter();
        saved.current = { center: [center.lat, center.lng], zoom: map.current.getZoom(), pin: marker.current?.getLatLng ? (map.current.hasLayer(marker.current) ? [marker.current.getLatLng().lat, marker.current.getLatLng().lng] : saved.current.pin) : saved.current.pin };
        map.current.remove(); map.current = null;
      }
    };
  }, [large]);

  function locate() {
    if (!navigator.geolocation) { setMessage("Trình duyệt không hỗ trợ định vị."); return; }
    navigator.geolocation.getCurrentPosition(
      ({ coords }) => { map.current.setView([coords.latitude, coords.longitude], 17); pick(coords.latitude, coords.longitude); },
      () => setMessage("Không lấy được vị trí hiện tại. Hãy cho phép định vị hoặc bấm trực tiếp trên bản đồ."),
      { enableHighAccuracy: true, timeout: 10000 });
  }

  if (status === "failed") return <p role="alert" className="rounded-lg bg-warning-soft p-3 text-xs text-warning sm:col-span-2">Không tải được bản đồ. Bạn vẫn có thể nhập địa chỉ tay.</p>;
  return <div className="grid gap-2 sm:col-span-2">
    <div className="flex flex-wrap items-center justify-between gap-2"><span className="text-sm font-semibold">Chọn trên bản đồ</span>
      <div className="flex gap-2"><Button type="button" variant="outline" size="sm" aria-pressed={large} onClick={() => setLarge((value) => !value)}>{large ? <Minimize2 aria-hidden="true" /> : <Maximize2 aria-hidden="true" />}{large ? "Thu nhỏ" : "Phóng to bản đồ"}</Button><Button type="button" variant="outline" size="sm" disabled={status !== "ready"} onClick={locate}><LocateFixed aria-hidden="true" />Vị trí của tôi</Button></div></div>
    <div key={large ? "large" : "small"} ref={box} role="application" aria-label="Bản đồ chọn địa chỉ" className={`z-0 w-full overflow-hidden rounded-lg border bg-muted ${large ? "h-[65dvh]" : "h-80"}`} />
    <p role="status" className="text-xs break-words text-muted-foreground">{status === "loading" ? "Đang tải bản đồ…" : message}</p>
  </div>;
}
