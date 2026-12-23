import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { Link } from "@/i18n/navigation";

export function AdminHeading({ title, backHref, backLabel }: { title: string; backHref: string; backLabel: string }) {
  return (
    <div>
      <Link href={backHref} className="inline-flex items-center gap-2 text-meta text-navy underline">
        <ArrowBackIcon fontSize="small" />
        {backLabel}
      </Link>
      <h1 className="mt-4 font-heading text-section text-navy">{title}</h1>
    </div>
  );
}
