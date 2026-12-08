import { useOutletContext } from "react-router-dom";
import ChangePasswordForm from "../../components/profile/ChangePasswordForm.jsx";

export default function PasswordPage() {
  const { auth } = useOutletContext();
  return <>
    <h1 className="sr-only">Đổi mật khẩu</h1>
    <ChangePasswordForm key={`password:${auth.user.userId}`} />
  </>;
}
