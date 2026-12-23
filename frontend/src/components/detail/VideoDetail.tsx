import { useTranslations } from "next-intl";
import type { MaterialDetail } from "@/api/materials/types";
import { StateMessage } from "@/components/ui/StateMessage";
import { DetailLayout } from "./DetailLayout";
import { youtubeId } from "./youtube";

export function VideoDetail({ detail }: { detail: MaterialDetail }) {
  const t = useTranslations("video");
  const id = youtubeId(detail.videoUrl);

  const player = id ? (
    <iframe
      src={`https://www.youtube-nocookie.com/embed/${id}`}
      title={detail.material.title}
      allow="encrypted-media; picture-in-picture; fullscreen"
      allowFullScreen
      referrerPolicy="strict-origin-when-cross-origin"
      className="aspect-video w-full rounded-base bg-surface"
    />
  ) : (
    <StateMessage state="error" text={t("unavailable")} />
  );

  return <DetailLayout material={detail.material} media={player} />;
}
