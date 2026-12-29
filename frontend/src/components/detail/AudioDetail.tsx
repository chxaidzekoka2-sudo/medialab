import { useTranslations } from "next-intl";
import type { MaterialDetail } from "@/api/materials/types";
import { listAuthors } from "@/components/material/format";
import { soundcloudTrack } from "@/components/player/soundcloud";
import { Cover } from "@/components/ui/Cover";
import { StateMessage } from "@/components/ui/StateMessage";
import { AudioPlayer } from "./AudioPlayer";
import { DetailLayout } from "./DetailLayout";
import { Transcript } from "./Transcript";

// PUB-006.
export function AudioDetail({ detail }: { detail: MaterialDetail }) {
  const t = useTranslations("audio");
  const { material, audioUrl, transcript } = detail;
  const url = soundcloudTrack(audioUrl);

  const player = url ? (
    <AudioPlayer
      track={{
        id: material.publicId,
        title: material.title,
        authors: listAuthors(material),
        coverUrl: material.coverUrl,
        url,
        durationMs: (material.durationSeconds ?? 0) * 1000,
      }}
    />
  ) : (
    <StateMessage state="error" text={t("unavailable")} />
  );

  return (
    <DetailLayout
      material={material}
      media={player}
      aside={material.coverUrl && <Cover image={material.coverUrl} sizes="(min-width: 1024px) 730px, 100vw" squareOnDesktop unpublished={!material.publishedAt} />}
    >
      <Transcript text={transcript} />
    </DetailLayout>
  );
}
