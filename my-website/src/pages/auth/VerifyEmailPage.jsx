import { Navigate, useLocation, useNavigate } from "react-router-dom";
import AuthLayout from "../../components/auth/AuthLayout";
import VerifyEmailForm from "../../components/auth/VerifyEmailForm.jsx";

export default function VerifyEmailPage({ auth }) {
  const navigate = useNavigate();
  const { state } = useLocation();
  if (auth.user) return <Navigate to="/" replace />;
  return <AuthLayout title="Xác thực email" description="Hoàn tất đăng ký bằng mã OTP gửi qua email.">
    <VerifyEmailForm initialEmail={state?.email ?? ""} codeAlreadySent={state?.codeSent !== false}
      onVerified={(email) => navigate("/login", { replace: true, state: { registered: true, email, returnToCheckout: Boolean(state?.returnToCheckout) } })} />
  </AuthLayout>;
}
