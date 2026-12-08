import { CircleAlert, Inbox } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { cn } from "@/lib/utils";

export function EmptyState({ title, description, icon: Icon = Inbox, children, className }) {
  return <div className={cn("grid justify-items-center gap-2 rounded-xl border border-dashed border-input bg-card px-6 py-12 text-center", className)}>
    <Icon aria-hidden="true" className="size-8 text-muted-foreground" />
    <p className="font-semibold">{title}</p>
    {description && <p className="max-w-md text-sm text-muted-foreground">{description}</p>}
    {children && <div className="mt-2 flex flex-wrap justify-center gap-2">{children}</div>}
  </div>;
}

export function ErrorState({ message, onRetry, className }) {
  return <div role="alert" className={cn("flex flex-wrap items-center gap-3 rounded-xl border border-destructive/30 bg-destructive-soft p-4 text-sm text-destructive", className)}>
    <CircleAlert aria-hidden="true" className="size-5 shrink-0" />
    <p className="min-w-0 flex-1">{message}</p>
    {onRetry && <Button type="button" variant="outline" size="sm" onClick={onRetry}>Thử lại</Button>}
  </div>;
}

export function CardGridSkeleton({ label, count = 8, className = "grid-cols-2 md:grid-cols-3 lg:grid-cols-4" }) {
  return <div role="status">
    <span className="sr-only">{label}</span>
    <div aria-hidden="true" className={cn("grid gap-4", className)}>
      {Array.from({ length: count }, (_, index) => <div key={index} className="grid gap-3 rounded-xl border bg-card p-3">
        <Skeleton className="aspect-square" /><Skeleton className="h-4 w-4/5" /><Skeleton className="h-5 w-2/5" />
      </div>)}
    </div>
  </div>;
}
