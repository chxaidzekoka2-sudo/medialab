import { AppRouterCacheProvider } from "@mui/material-nextjs/v16-appRouter";
import type { Metadata } from "next";
import localFont from "next/font/local";
import { notFound } from "next/navigation";
import { hasLocale, NextIntlClientProvider } from "next-intl";
import { getTranslations } from "next-intl/server";
import { Suspense, ViewTransition } from "react";
import { AudioPlayerProvider } from "@/components/audio/AudioPlayerProvider";
import { Footer } from "@/components/layout/Footer";
import { Header } from "@/components/layout/Header";
import { NavigationProgress } from "@/components/layout/NavigationProgress";
import { QueryProvider } from "@/components/layout/QueryProvider";
import { ThemeScript } from "@/components/layout/ThemeScript";
import { routing } from "@/i18n/routing";
import "../globals.css";

const firago = localFont({
  variable: "--font-firago",
  display: "swap",
  src: [
    { path: "../fonts/FiraGO-Regular.woff2", weight: "400" },
    { path: "../fonts/FiraGO-Medium.woff2", weight: "500" },
    { path: "../fonts/FiraGO-SemiBold.woff2", weight: "600" },
    { path: "../fonts/FiraGO-Bold.woff2", weight: "700" },
  ],
});

const banner = localFont({
  variable: "--font-banner",
  display: "swap",
  src: "../fonts/BPGBannerCaps.woff2",
  weight: "400",
});

export function generateStaticParams() {
  return routing.locales.map((locale) => ({ locale }));
}

export async function generateMetadata(): Promise<Metadata> {
  const t = await getTranslations("meta");
  return { title: t("title"), description: t("description") };
}

export default async function LocaleLayout({ children, params }: LayoutProps<"/[locale]">) {
  const { locale } = await params;
  if (!hasLocale(routing.locales, locale)) notFound();

  return (
    // lang="ka" ენის სტანდარტული კოდია ბრაუზერისთვის; მისამართში ენა არის /ge.
    <html
      lang={locale === "ge" ? "ka" : locale}
      className={`${firago.variable} ${banner.variable} antialiased`}
      data-theme="light"
      suppressHydrationWarning
    >
      <head>
        <ThemeScript />
      </head>
      <body>
        {/* MUI ხატულების სტილები სერვერზე სწორად ჩაისვას */}
        <AppRouterCacheProvider>
          <NextIntlClientProvider>
            <QueryProvider>
              <AudioPlayerProvider>
                <Suspense>
                  <NavigationProgress />
                </Suspense>
                <Header />
                {/* ბმულზე გადასვლისას შიგთავსი რბილად იცვლება (globals.css: .page; ტიპს ამატებს i18n/navigation-ის Link). */}
                <ViewTransition update={{ page: "page", default: "none" }} default="none">
                  {children}
                </ViewTransition>
                <Footer />
              </AudioPlayerProvider>
            </QueryProvider>
          </NextIntlClientProvider>
        </AppRouterCacheProvider>
      </body>
    </html>
  );
}
