import ArticleOutlinedIcon from '@mui/icons-material/ArticleOutlined';
import DescriptionOutlinedIcon from '@mui/icons-material/DescriptionOutlined';
import HeadphonesOutlinedIcon from '@mui/icons-material/HeadphonesOutlined';
import PhotoCameraOutlinedIcon from '@mui/icons-material/PhotoCameraOutlined';
import TvOutlinedIcon from '@mui/icons-material/TvOutlined';
import type { SectionCode } from "@/api/materials/types";

const icons = {
  PRINT_MEDIA: DescriptionOutlinedIcon,
  ON_AIR: HeadphonesOutlinedIcon,
  TV: TvOutlinedIcon,
  FRAME: PhotoCameraOutlinedIcon,
  STORIES: ArticleOutlinedIcon,
};

export function SectionIcon({ code, fontSize }: { code: SectionCode; fontSize?: "inherit" | "medium" }) {
  const Icon = icons[code];
  return <Icon fontSize={fontSize} />;
}
