import { Input } from "@/components/ui/input";

const inputClass = "min-h-12 w-full min-w-0 rounded-lg border border-input bg-card px-3 text-sm";
const labelClass = "grid gap-2 text-sm font-semibold";
const hintClass = "text-xs font-normal text-muted-foreground";

/** Các ô hồ sơ kinh doanh (không kiểm soát); đọc bằng readBusinessInfo(FormData). */
export default function BusinessInfoFields({ business }) {
  return <div className="grid gap-5">
    <fieldset className="grid gap-4 lg:grid-cols-2"><legend className="mb-3 text-sm font-bold">Chủ cửa hàng và giấy phép</legend>
      <label className={labelClass}>Họ tên chủ cửa hàng<Input name="ownerName" defaultValue={business?.ownerName ?? ""} required maxLength={100} autoComplete="name" className={inputClass} /></label>
      <label className={labelClass}>Số giấy phép kinh doanh<Input name="businessLicenseNumber" defaultValue={business?.businessLicenseNumber ?? ""} required maxLength={50} className={inputClass} /></label>
      <label className={labelClass}>Mã số thuế<Input name="taxCode" defaultValue={business?.taxCode ?? ""} required inputMode="numeric" pattern="\d{10}(-?\d{3})?" title="10 hoặc 13 chữ số" maxLength={14} className={inputClass} /><span className={hintClass}>10 hoặc 13 chữ số.</span></label>
      <label className={labelClass}>Đường dẫn ảnh giấy phép<Input name="licenseImageUrl" type="url" defaultValue={business?.licenseImageUrl ?? ""} required maxLength={500} placeholder="https://…" className={inputClass} /><span className={hintClass}>Dán đường dẫn http(s) tới ảnh giấy phép đã tải lên nơi lưu trữ của bạn.</span></label>
    </fieldset>
    <fieldset className="grid gap-4 lg:grid-cols-3"><legend className="mb-3 text-sm font-bold">Tài khoản ngân hàng nhận doanh thu</legend>
      <label className={labelClass}>Ngân hàng<Input name="bankName" defaultValue={business?.bankName ?? ""} required maxLength={100} placeholder="Vietcombank" className={inputClass} /></label>
      <label className={labelClass}>Số tài khoản<Input name="bankAccountNumber" defaultValue={business?.bankAccountNumber ?? ""} required inputMode="numeric" pattern="\d{6,30}" title="6 đến 30 chữ số" maxLength={30} className={inputClass} /></label>
      <label className={labelClass}>Tên chủ tài khoản<Input name="bankAccountName" defaultValue={business?.bankAccountName ?? ""} required maxLength={100} className={inputClass} /></label>
    </fieldset>
  </div>;
}
