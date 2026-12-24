import OpenInNewIcon from '@mui/icons-material/OpenInNew';
import { useTranslations } from "next-intl";
import type { MaterialDetail } from "@/api/materials/types";
import { InlinePlayer } from "@/components/audio/InlinePlayer";
import { isSoundCloud } from "@/components/audio/soundcloud";
import { listAuthors } from "@/components/material/format";
import { Cover } from "@/components/ui/Cover";
import { StateMessage } from "@/components/ui/StateMessage";
import { DetailLayout } from "./DetailLayout";
import { Transcript } from "./Transcript";

// PUB-006, PUB-007.
export function AudioDetail({ detail }: { detail: MaterialDetail }) {
  const t = useTranslations("audio");
  const { material, audioUrl, transcript } = detail;

  // SoundCloud-ის ფლეერი (TD-18.7). ძველი, სხვა სერვისის ბმული ახალ ჩანართში იხსნება.
  const player = audioUrl && isSoundCloud(audioUrl) ? (
    <InlinePlayer
      track={{
        publicId: material.publicId,
        title: material.title,
        authors: listAuthors(material),
        coverUrl: material.coverUrl,
        audioUrl,
        durationSeconds: material.durationSeconds,
      }}
    />
  ) : audioUrl ? (
    <div className="rounded-base bg-surface p-6">
      <a
        href={audioUrl}
        target="_blank"
        rel="noopener noreferrer"
        className="inline-flex items-center gap-2 text-body font-bold text-navy underline"
      >
        {t("listen")}
        <OpenInNewIcon fontSize="small" />
      </a>
      <p className="mt-1 text-meta text-muted">{t("newTab")}</p>
    </div>
  ) : (
    <StateMessage state="error" text={t("unavailable")} />
  );

  return (
    <DetailLayout
      material={material}
      media={player}
      aside={material.coverUrl && <Cover image={material.coverUrl} sizes="(min-width: 1024px) 730px, 100vw" squareOnDesktop />}
    >
      <Transcript text={transcript} />
    </DetailLayout>
  );
}
