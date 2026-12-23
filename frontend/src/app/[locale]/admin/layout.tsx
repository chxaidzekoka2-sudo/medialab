import type { Metadata } from "next";

// პანელი საძიებო სისტემებში არ უნდა მოხვდეს.
export const metadata: Metadata = { robots: { index: false, follow: false } };

export default function AdminLayout({ children }: { children: React.ReactNode }) {
  return <main className="mx-auto max-w-360 px-4 py-12 lg:px-20">{children}</main>;
}
