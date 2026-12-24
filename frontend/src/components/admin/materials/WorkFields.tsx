import { useTranslations } from "next-intl";
import type { AdminMaterial, SectionCode } from "@/api/materials/types";
import { UploadField } from "@/components/admin/UploadField";
import { formatDuration } from "@/components/material/format";
import { TextArea } from "@/components/ui/TextArea";
import { TextField } from "@/components/ui/TextField";
import { PhotosField } from "./PhotosField";

// თავად ნამუშევარი: ველები განყოფილების მიხედვით.
export function WorkFields({ section, item }: { section: SectionCode; item?: AdminMaterial }) {
  const t = useTranslations("admin.materials");
  const duration = (
    <TextField
      name="durationSeconds"
      label={t("duration")}
      defaultValue={item?.durationSeconds ? formatDuration(item.durationSeconds) : ""}
      placeholder="14:20"
    />
  );

  switch (section) {
    case "PRINT_MEDIA":
      return <UploadField name="pdfUrl" kind="PDF" label={t("pdfUrl")} defaultValue={item?.pdfUrl ?? ""} />;
    case "ON_AIR":
      return (
        <>
          <TextField name="audioUrl" label={t("audioUrl")} defaultValue={item?.audioUrl ?? ""} maxLength={500} />
          {duration}
          <TextArea name="transcript" label={t("transcript")} defaultValue={item?.transcript ?? ""} />
        </>
      );
    case "TV":
      return (
        <>
          <TextField name="videoUrl" label={t("videoUrl")} defaultValue={item?.videoUrl ?? ""} maxLength={500} />
          {duration}
        </>
      );
    case "FRAME":
      return <PhotosField label={t("photos")} defaultValue={item?.photos.join("\n") ?? ""} />;
    case "STORIES":
      return <TextArea name="body" label={t("body")} defaultValue={item?.body ?? ""} rows={20} maxLength={100000} />;
  }
}
