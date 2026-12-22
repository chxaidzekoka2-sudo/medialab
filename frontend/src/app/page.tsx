// დროებითი გვერდი თემის შესამოწმებლად. PUB-001 ეკრანის აწყობისას შეიცვლება.
import Image from "next/image";
import { Suspense } from "react";
import { HealthStatus } from "./HealthStatus";

const colors = [
  ["navy", "bg-navy"],
  ["gold", "bg-gold"],
  ["orange", "bg-orange"],
  ["sky", "bg-sky"],
  ["indigo", "bg-indigo"],
  ["ink", "bg-ink"],
  ["muted", "bg-muted"],
  ["line", "bg-line"],
  ["surface", "bg-surface"],
] as const;

export default function Home() {
  return (
    <main className="mx-auto max-w-page px-20 py-12">
      <Image src="/seu-logo.png" alt="SEU" width={216} height={146} />
      <h1 className="mt-8 font-heading text-display text-navy">ახალი ნამუშევრები</h1>
      <p className="mt-3 text-lead text-muted">
        სტუდენტების ჟურნალები, რადიოსიუჟეტები, ტელესიუჟეტები და ფოტორეპორტაჟები.
      </p>
      <Suspense>
        <HealthStatus />
      </Suspense>
      <ul className="mt-8 flex flex-wrap gap-6">
        {colors.map(([name, className]) => (
          <li key={name} className="text-meta">
            <div className={`${className} h-20 w-28 rounded-base`} />
            {name}
          </li>
        ))}
      </ul>
    </main>
  );
}
