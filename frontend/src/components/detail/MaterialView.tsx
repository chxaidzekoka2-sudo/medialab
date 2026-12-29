import type { MaterialDetail } from "@/api/materials/types";
import { AudioDetail } from "./AudioDetail";
import { DetailLayout } from "./DetailLayout";
import { MagazineDetail } from "./MagazineDetail";
import { PhotoGallery } from "./PhotoGallery";
import { StoryDetail } from "./StoryDetail";
import { VideoDetail } from "./VideoDetail";

// მასალის გვერდი განყოფილების მიხედვით: საჯაროდაც და რედაქტორის განხილვაშიც.
export function MaterialView({ detail }: { detail: MaterialDetail }) {
  switch (detail.material.section.code) {
    case "ON_AIR":
      return <AudioDetail detail={detail} />;
    case "TV":
      return <VideoDetail detail={detail} />;
    case "FRAME":
      return (
        <DetailLayout
          material={detail.material}
          media={<PhotoGallery photos={detail.photos} unpublished={!detail.material.publishedAt} />}
        />
      );
    case "PRINT_MEDIA":
      return <MagazineDetail detail={detail} />;
    case "STORIES":
      return <StoryDetail detail={detail} />;
  }
}
