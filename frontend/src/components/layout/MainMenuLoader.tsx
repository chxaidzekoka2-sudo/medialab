import { getLocale, getTranslations } from "next-intl/server";
import { connection } from "next/server";
import { sectionCodes } from "@/api/materials/types";
import { getSections } from "@/api/sections/list";
import { sectionViews } from "@/components/section/sectionInfo";
import { MainMenu } from "./MainMenu";

// განყოფილებების სახელი და რიგი ბაზიდან იკითხება; ბაზა თუ მიუწვდომელია, ძველი სახელები ჩანს.
export async function MainMenuLoader() {
  await connection();
  const [t, locale, sections] = await Promise.all([getTranslations("sections"), getLocale(), getSections().catch(() => null)]);
  const name = (code: Parameters<typeof sectionViews>[0][number]) => t(`${code}.name`);
  return (
    <MainMenu
      sections={sectionViews(sectionCodes, sections, locale, name)}
      stories={sectionViews(["STORIES"], sections, locale, name)[0]}
    />
  );
}
