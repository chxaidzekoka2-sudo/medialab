import { useTranslations } from "next-intl";
import { StateMessage } from "@/components/ui/StateMessage";

export default function NotFound() {
  const t = useTranslations("states");
  return (
    <main className="mx-auto max-w-360 px-4 py-12 lg:px-20">
      <StateMessage state="empty" text={t("notFound")} />
    </main>
  );
}
