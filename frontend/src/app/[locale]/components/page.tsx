// კომპონენტების სანახავი გვერდი: მხოლოდ npm run dev-ში იხსნება.
import { notFound } from "next/navigation";
import { Showcase } from "./Showcase";

export default function ComponentsPage() {
  if (process.env.NODE_ENV === "production") notFound();
  return <Showcase />;
}
