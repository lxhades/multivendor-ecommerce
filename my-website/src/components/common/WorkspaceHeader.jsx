import { ExternalLink } from "lucide-react";
import { Link } from "react-router-dom";
import { Button } from "@/components/ui/button";
import AccountMenu from "../auth/AccountMenu.jsx";
import Brand from "./Brand.jsx";

export default function WorkspaceHeader({ auth, area }) {
  return <header className="sticky top-0 z-40 border-b bg-card">
    <a href="#main-content" className="sr-only focus:not-sr-only focus:absolute focus:left-3 focus:top-3 focus:z-50 focus:rounded-lg focus:bg-card focus:p-3">Đến nội dung chính</a>
    <div className="mx-auto flex min-h-16 max-w-[96rem] items-center gap-3 px-4 sm:px-6">
      <Brand className="max-sm:[&_[data-brand-name]]:hidden" />
      <span className="rounded-full bg-accent px-3 py-1 text-xs font-semibold whitespace-nowrap text-accent-foreground">{area}</span>
      <div className="ml-auto flex items-center gap-2">
        <Button asChild variant="ghost" className="hidden md:inline-flex"><Link to="/">Xem cửa hàng<ExternalLink aria-hidden="true" /></Link></Button>
        <AccountMenu auth={auth} />
      </div>
    </div>
  </header>;
}
