import type { MaterialDetail } from "@/api/materials/types";
import { Cover } from "@/components/ui/Cover";
import { Paragraphs } from "@/components/ui/Paragraphs";
import { DetailLayout } from "./DetailLayout";

// SEU Stories-ის სტატია: ყდა, მოკლე აღწერა და ტექსტი.
export function StoryDetail({ detail }: { detail: MaterialDetail }) {
  const { material, body } = detail;
  return (
    <DetailLayout
      material={material}
      media={
        <Cover image={material.coverUrl} sizes="(min-width: 1024px) 830px, 100vw" preload unpublished={!material.publishedAt} />
      }
    >
      {body && (
        <div className="border-t border-line pt-6">
          <Paragraphs text={body} />
        </div>
      )}
    </DetailLayout>
  );
}
