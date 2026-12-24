import { useTranslations } from "next-intl";
import { Link } from "@/i18n/navigation";

// საიტის ქვედა ნაწილი: საინფორმაციო გვერდები და დოკუმენტები (TD-18.8). დიზაინში ეკრანი არ არის.
export function Footer() {
  const t = useTranslations();
  const links = [
    { href: "/about", label: t("nav.about") },
    { href: "/contact", label: t("nav.contact") },
    { href: "/documents/RULES", label: t("documents.RULES") },
    { href: "/documents/EDITORIAL_POLICY", label: t("documents.EDITORIAL_POLICY") },
  ];

  return (
    <footer className="border-t border-line">
      <div className="mx-auto flex max-w-360 flex-col gap-4 px-4 py-8 lg:flex-row lg:items-center lg:justify-between lg:px-20">
        <p className="text-meta text-muted">{t("footer.name")}</p>
        <nav aria-label={t("footer.label")}>
          <ul className="flex flex-wrap gap-x-6 gap-y-2">
            {links.map((link) => (
              <li key={link.href}>
                <Link href={link.href} className="text-meta text-navy hover:underline">
                  {link.label}
                </Link>
              </li>
            ))}
          </ul>
        </nav>
      </div>
    </footer>
  );
}
