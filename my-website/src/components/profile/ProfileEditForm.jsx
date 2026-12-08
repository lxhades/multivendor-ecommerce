import { Button } from "@/components/ui/button";
import { Field, FieldGroup, FieldLabel, FieldSet } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { useEffect, useId, useRef, useState } from "react";
import { updateProfile } from "../../api/auth/authApi.js";
import { authErrorMessage } from "../auth/authHelpers.js";
import { toast } from "../common/toast.js";
import { readProfileInput } from "./profileModel.js";

const profileEditFormStyles = { form: "grid gap-5", row: "grid gap-4 sm:grid-cols-2", actions: "flex flex-wrap gap-2", input: "min-h-11" };

export default function ProfileEditForm({ user, onSaved, onCancel }) {
  const id = useId();
  const [pending, setPending] = useState(false);
  const lock = useRef(false);
  const controller = useRef(null);
  useEffect(() => () => controller.current?.abort(), []);

  async function submit(event) {
    event.preventDefault();
    if (lock.current) return;
    let input;
    try { input = readProfileInput(new FormData(event.currentTarget)); }
    catch (failure) { toast.error(failure.message); return; }
    lock.current = true; setPending(true);
    const request = new AbortController(); controller.current = request;
    try {
      const saved = await updateProfile(input, { signal: request.signal });
      if (!request.signal.aborted) { toast.success("Đã cập nhật hồ sơ."); onSaved(saved ?? input); }
    } catch (failure) {
      if (!request.signal.aborted) toast.error(authErrorMessage(failure, "Không cập nhật được hồ sơ."));
    } finally { lock.current = false; if (!request.signal.aborted) setPending(false); }
  }

  return <form onSubmit={submit} aria-busy={pending} className={profileEditFormStyles.form}>
    <FieldSet disabled={pending}><FieldGroup>
      <div className={profileEditFormStyles.row}>
        <Field><FieldLabel htmlFor={`${id}-name`}>Họ và tên</FieldLabel><Input id={`${id}-name`} className={profileEditFormStyles.input} name="fullName" required maxLength={100} defaultValue={user.fullName ?? ""} autoComplete="name" /></Field>
        <Field><FieldLabel htmlFor={`${id}-phone`}>Số điện thoại</FieldLabel><Input id={`${id}-phone`} className={profileEditFormStyles.input} name="phone" type="tel" required pattern="0[0-9]{9}" maxLength={10} title="10 chữ số, bắt đầu bằng 0" defaultValue={user.phone ?? ""} autoComplete="tel-national" /></Field>
      </div>
      <Field><FieldLabel htmlFor={`${id}-avatar`}>Đường dẫn ảnh đại diện (tùy chọn)</FieldLabel><Input id={`${id}-avatar`} className={profileEditFormStyles.input} name="avatarUrl" type="url" maxLength={500} defaultValue={user.avatarUrl ?? ""} placeholder="https://…" /></Field>
      <div className={profileEditFormStyles.actions}>
        <Button type="submit">{pending ? "Đang lưu…" : "Lưu thay đổi"}</Button>
        <Button type="button" variant="outline" onClick={onCancel}>Hủy</Button>
      </div>
    </FieldGroup></FieldSet>
  </form>;
}
