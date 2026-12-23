import { useTranslations } from "next-intl";
import type { AdminMaterial, SectionCode } from "@/api/materials/types";
import { formatDuration } from "@/components/material/format";
import { TextArea } from "@/components/ui/TextArea";
import { TextField } from "@/components/ui/TextField";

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
      return <TextField name="pdfUrl" label={t("pdfUrl")} defaultValue={item?.pdfUrl ?? ""} maxLength={500} />;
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
      return <TextArea name="photos" label={t("photos")} defaultValue={item?.photos.join("\n") ?? ""} />;
  }
}
