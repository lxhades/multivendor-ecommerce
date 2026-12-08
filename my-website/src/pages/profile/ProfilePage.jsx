import { useOutletContext, useSearchParams } from "react-router-dom";
import ProfileInfo from "../../components/profile/ProfileInfo.jsx";

export default function ProfilePage() {
  const { auth } = useOutletContext();
  const [params, setParams] = useSearchParams();
  const editing = params.get("edit") === "1";
  return <>
    <h1 className="sr-only">Hồ sơ cá nhân</h1>
    <ProfileInfo user={auth.user} onUpdated={auth.updateUser} editing={editing} onEditingChange={(next) => setParams(next ? { edit: "1" } : {}, { replace: true })} />
  </>;
}
