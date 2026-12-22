import type { Metadata } from "next";
import localFont from "next/font/local";
import "./globals.css";

const firago = localFont({
  variable: "--font-firago",
  display: "swap",
  src: [
    { path: "./fonts/FiraGO-Regular.woff2", weight: "400" },
    { path: "./fonts/FiraGO-Medium.woff2", weight: "500" },
    { path: "./fonts/FiraGO-SemiBold.woff2", weight: "600" },
    { path: "./fonts/FiraGO-Bold.woff2", weight: "700" },
  ],
});

const banner = localFont({
  variable: "--font-banner",
  display: "swap",
  src: "./fonts/BPGBannerCaps.woff2",
  weight: "400",
});

export const metadata: Metadata = {
  title: "SEU მედიაპლატფორმა",
  description: "სტუდენტური ნამუშევრები",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    // lang="ka" ენის სტანდარტული კოდია ბრაუზერისთვის; მისამართში ენა იქნება /ge.
    <html lang="ka" className={`${firago.variable} ${banner.variable} antialiased`}>
      <body>{children}</body>
    </html>
  );
}
