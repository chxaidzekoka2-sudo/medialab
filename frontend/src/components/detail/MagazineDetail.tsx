import { useTranslations } from "next-intl";
import type { MaterialDetail } from "@/api/materials/types";
import { StateMessage } from "@/components/ui/StateMessage";
import { DetailLayout } from "./DetailLayout";
import { MagazineViewer } from "./magazine/MagazineViewer";

export function MagazineDetail({ detail }: { detail: MaterialDetail }) {
  const t = useTranslations("magazine");

  const viewer = detail.pdfUrl ? (
    <MagazineViewer url={detail.pdfUrl} />
  ) : (
    <StateMessage state="error" text={t("unavailable")} />
  );

  return <DetailLayout material={detail.material} media={viewer} />;
}
