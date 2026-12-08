import { useOutletContext } from "react-router-dom";
import ProfileAddresses from "../../components/profile/ProfileAddresses.jsx";

export default function AddressesPage() {
  const { auth } = useOutletContext();
  return <>
    <h1 className="sr-only">Địa chỉ nhận hàng</h1>
    <ProfileAddresses key={auth.user.userId} userId={auth.user.userId} />
  </>;
}
