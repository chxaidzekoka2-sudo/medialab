import type { ComponentProps } from "react";
import { createNavigation } from "next-intl/navigation";
import { routing } from "./routing";

const navigation = createNavigation(routing);

export const { redirect, usePathname, useRouter } = navigation;

// საიტის ბმულზე გადასვლისას გვერდის შიგთავსი რბილად იცვლება (layout: <ViewTransition update={{ page }}>).
// ნაწილების ჩატვირთვისას (Suspense) ანიმაცია არ ეშვება, მხოლოდ ბმულზე დაჭერისას.
export function Link({ transitionTypes = ["page"], ...props }: ComponentProps<typeof navigation.Link>) {
  return <navigation.Link transitionTypes={transitionTypes} {...props} />;
}
