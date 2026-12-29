import { Suspense } from "react";
import { DocumentLinks } from "@/components/documents/DocumentLinks";

// დიზაინში ქვედა ნაწილი არ არის: მხოლოდ დოკუმენტების ბმულებია. სანამ დოკუმენტი არ არის, ცარიელია.
export function Footer() {
  return (
    <footer className="mx-auto max-w-360 px-4 lg:px-20 [&>ul]:border-t [&>ul]:border-line [&>ul]:py-8">
      <Suspense>
        <DocumentLinks />
      </Suspense>
    </footer>
  );
}
