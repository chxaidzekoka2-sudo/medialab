import { loadSections } from "@/components/section/loadSections";
import { MainMenu } from "./MainMenu";

export async function SectionsMenu() {
  return <MainMenu sections={await loadSections()} />;
}
