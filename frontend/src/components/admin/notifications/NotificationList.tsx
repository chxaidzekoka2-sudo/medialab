"use client";

import { useTranslations } from "next-intl";
import { useEffect, useState } from "react";
import { useNotifications } from "@/api/notifications/list";
import { useReadAllNotifications } from "@/api/notifications/read-all";
import type { NotificationPage } from "@/api/notifications/types";
import { Pager } from "@/components/admin/Pager";
import { formatDateTime } from "@/components/material/format";
import { StateMessage } from "@/components/ui/StateMessage";
import { Link } from "@/i18n/navigation";

type Item = NotificationPage["items"][number];

// სად გადავიდეს: გადამწყვეტი – რიგში, ამტვირთველი – თავის მასალაზე. წაშლილს ბმული არ აქვს.
function hrefFor(n: Item): string | null {
  switch (n.action) {
    case "SUBMITTED":
    case "EDIT_REQUESTED":
      return `/admin/review/${n.materialPublicId}`;
    case "DEACTIVATION_REQUESTED":
    case "DELETION_REQUESTED":
      return "/admin/material-requests";
    case "ROLE_REQUESTED":
      return "/admin/requests";
    case "DELETED":
      return null;
    default:
      return n.materialPublicId ? `/admin/my/${n.materialPublicId}` : null;
  }
}

// საკუთარი შეტყობინებები. გვერდის გახსნა ყველას წაკითხულად ნიშნავს; „ახალი“ ნიშანი ამ გახსნისას რჩება.
export function NotificationList({ firstPage }: { firstPage: NotificationPage }) {
  const t = useTranslations("admin.notifications");
  const states = useTranslations("states");
  const [page, setPage] = useState(0);
  const { data, isError } = useNotifications(page, firstPage);
  const { mutate: readAll } = useReadAllNotifications();

  useEffect(() => {
    if (firstPage.items.some((n) => !n.read)) readAll();
  }, [firstPage, readAll]);

  if (isError) return <StateMessage state="error" text={states("error")} />;
  if (!data) return <StateMessage state="loading" text={states("loading")} />;
  if (data.items.length === 0) return <StateMessage state="empty" text={t("empty")} />;

  const unread = new Set(firstPage.items.filter((n) => !n.read).map((n) => n.id));

  return (
    <>
      <ul className="flex flex-col">
        {data.items.map((n) => (
          <li key={n.id} className="flex flex-col gap-1 border-b border-line py-4">
            <p className="text-body font-bold text-ink">
              {unread.has(n.id) && <span className="mr-2 rounded-base bg-gold px-2 py-0.5 text-eyebrow text-navy">{t("new")}</span>}
              {t(`actions.${n.action}`)}
            </p>
            {hrefFor(n) ? (
              <Link href={hrefFor(n) ?? ""} className="text-body text-navy underline">
                {n.materialTitle ?? t(`actions.${n.action}`)}
              </Link>
            ) : (
              n.materialTitle && <p className="text-body text-ink">{n.materialTitle}</p>
            )}
            {n.comment && <p className="text-body text-ink">„{n.comment}“</p>}
            <p className="text-meta text-muted">{formatDateTime(n.createdAt)}</p>
          </li>
        ))}
      </ul>
      <Pager page={page} totalPages={data.totalPages} onPage={setPage} />
    </>
  );
}
