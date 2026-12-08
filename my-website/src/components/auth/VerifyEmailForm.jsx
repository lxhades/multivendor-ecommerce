import { Button } from "@/components/ui/button";
import { Field, FieldGroup, FieldLabel, FieldSet } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { useEffect, useId, useRef, useState } from "react";
import { resendVerification, verifyEmail } from "../../api/auth/authApi.js";
import { toast } from "../common/toast.js";
import { OTP_LENGTH, readEmail, readOtpCode, resendSecondsLeft, verifyErrorMessage } from "./emailVerificationModel.js";

const verifyEmailFormStyles = {
  form: "grid gap-5",
  hint: "text-sm leading-7 text-muted-foreground",
  input: "min-h-12",
  code: "min-h-14 text-center text-2xl font-semibold tracking-[0.5em]",
  submit: "min-h-12 w-full",
  resend: "min-h-11 w-fit justify-self-center text-sm",
};

/** Nhập mã OTP gửi qua email. `autoSendOnMount`: gửi mã ngay khi vào từ đăng nhập (tài khoản chưa xác thực). */
export default function VerifyEmailForm({ initialEmail = "", codeAlreadySent = true, onVerified }) {
  const id = useId();
  const [email, setEmail] = useState(initialEmail);
  const [pending, setPending] = useState(false);
  const [sentAt, setSentAt] = useState(() => (codeAlreadySent ? Date.now() : 0));
  const [now, setNow] = useState(() => Date.now());
  const lock = useRef(false);
  const controller = useRef(null);
  useEffect(() => () => controller.current?.abort(), []);
  useEffect(() => {
    const timer = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(timer);
  }, []);
  const secondsLeft = sentAt ? resendSecondsLeft(sentAt, now) : 0;

  async function run(action, success) {
    if (lock.current) return;
    lock.current = true; setPending(true);
    const request = new AbortController(); controller.current = request;
    try {
      await action(request.signal);
      if (!request.signal.aborted) success();
    } catch (failure) {
      if (!request.signal.aborted) toast.error(failure.response ? verifyErrorMessage(failure) : failure.message);
    } finally {
      lock.current = false;
      if (!request.signal.aborted) setPending(false);
    }
  }

  function submit(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    void run(async (signal) => {
      const body = { email: readEmail(email), code: readOtpCode(form.get("code")) };
      await verifyEmail(body, { signal });
    }, () => { toast.success("Xác thực email thành công. Bạn có thể đăng nhập."); onVerified(email.trim()); });
  }

  function resend() {
    void run(async (signal) => { await resendVerification(readEmail(email), { signal }); },
      () => { setSentAt(Date.now()); setNow(Date.now()); toast.success("Nếu email hợp lệ, mã mới đã được gửi. Hãy kiểm tra cả thư rác."); });
  }

  return <form onSubmit={submit} aria-busy={pending} className={verifyEmailFormStyles.form}>
    <p className={verifyEmailFormStyles.hint}>Nhập mã {OTP_LENGTH} chữ số vừa gửi tới email của bạn. Mã có hiệu lực trong vài phút.</p>
    <FieldSet disabled={pending}><FieldGroup>
      <Field><FieldLabel htmlFor={`${id}-email`}>Email</FieldLabel>
        <Input id={`${id}-email`} className={verifyEmailFormStyles.input} type="email" autoComplete="email" required maxLength={100} value={email} onChange={(e) => setEmail(e.target.value)} /></Field>
      <Field><FieldLabel htmlFor={`${id}-code`}>Mã xác thực</FieldLabel>
        <Input id={`${id}-code`} className={verifyEmailFormStyles.code} name="code" inputMode="numeric" autoComplete="one-time-code" required maxLength={OTP_LENGTH + 2} placeholder="______" /></Field>
      <Button type="submit" className={verifyEmailFormStyles.submit}>{pending ? "Đang xử lý…" : "Xác thực email"}</Button>
    </FieldGroup></FieldSet>
    <Button type="button" variant="link" disabled={pending || secondsLeft > 0} onClick={resend} className={verifyEmailFormStyles.resend}>
      {secondsLeft > 0 ? `Gửi lại mã sau ${secondsLeft} giây` : "Gửi lại mã"}
    </Button>
  </form>;
}
