// ცარიელი ხაზი ახალ აბზაცს იწყებს; ტექსტი HTML-ად არ იკითხება.
export function Paragraphs({ text }: { text: string }) {
  return (
    <div className="flex flex-col gap-4">
      {text.split(/\n{2,}/).map((paragraph, index) => (
        <p key={index} className="text-lead whitespace-pre-line text-ink">{paragraph}</p>
      ))}
    </div>
  );
}
