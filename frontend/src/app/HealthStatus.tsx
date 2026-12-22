import { connection } from "next/server";
import { getHealth } from "@/api/system/health";

export async function HealthStatus() {
  await connection(); // ყოველ მოთხოვნაზე მოწმდება
  const health = await getHealth().then(
    () => "ფრონტი, ბექი და ბაზა ერთმანეთს ხედავს",
    (error: Error) => error.message,
  );
  return <p className="mt-3 text-body text-ink">{health}</p>;
}
