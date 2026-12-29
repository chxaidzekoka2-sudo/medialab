import type { Metadata } from "next";
import { useTranslations } from "next-intl";
import { getTranslations } from "next-intl/server";
import { notFound } from "next/navigation";
import { connection } from "next/server";
import { Suspense } from "react";
import { getMe } from "@/api/auth/me";
import { getMaterials } from "@/api/materials/list";
import { getProfile } from "@/api/profiles/detail";
import { ShareLink } from "@/components/detail/ShareLink";
import { OwnerNote } from "@/components/profile/OwnerNote";
import { ProfileWorks } from "@/components/profile/ProfileWorks";
import { StateMessage } from "@/components/ui/StateMessage";

type Props = PageProps<"/[locale]/u/[profileCode]">;

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  await connection();
  const { profileCode } = await params;
  const profile = await getProfile(profileCode).catch(() => null);
  return profile ? { title: `${profile.firstName} ${profile.lastName}` } : {};
}

async function Content({ params }: { params: Props["params"] }) {
  await connection();
  const { profileCode } = await params;
  const t = await getTranslations();
  const works = { profile: profileCode, size: 12 };
  const data = await Promise.all([getProfile(profileCode), getMaterials(works), getMe().catch(() => null)]).catch(() => null);

  if (!data) return <StateMessage state="error" text={t("profile.error")} />;
  const [profile, firstPage, me] = data;
  if (!profile) notFound();

  return (
    <div className="flex flex-col gap-8">
      <div className="flex flex-wrap items-start justify-between gap-4 border-b border-line pb-8">
        <div className="min-w-0">
          <h1 className="font-heading text-section break-words text-navy lg:text-display">
            {profile.firstName} {profile.lastName}
          </h1>
          <p className="mt-3 text-lead text-muted">{t("profile.subtitle")}</p>
        </div>
        <ShareLink />
      </div>
      {me?.state === "ACTIVE" && me.profileCode === profileCode && <OwnerNote />}
      <section>
        <ProfileWorks params={works} firstPage={firstPage} />
      </section>
    </div>
  );
}

export default function ProfilePage({ params }: Props) {
  const t = useTranslations("states");

  return (
    <main className="mx-auto max-w-360 px-4 py-12 lg:px-20">
      <Suspense fallback={<StateMessage state="loading" text={t("loading")} />}>
        <Content params={params} />
      </Suspense>
    </main>
  );
}
