import type { MaterialDetail } from "@/api/materials/types";
import { Cover } from "@/components/ui/Cover";
import { Paragraphs } from "@/components/ui/Paragraphs";
import { DetailLayout } from "./DetailLayout";

// SEU Stories-ის სტატია ცალკე გვერდზე (BRD 6). ტექსტი HTML-ად არ იკითხება.
export function StoryDetail({ detail }: { detail: MaterialDetail }) {
  const { material, body } = detail;
  return (
    <DetailLayout
      material={material}
      media={material.coverUrl && <Cover image={material.coverUrl} sizes="(min-width: 1024px) 860px, 100vw" preload />}
    >
      {body && <Paragraphs text={body} />}
    </DetailLayout>
  );
}
