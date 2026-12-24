export function FormAlert({ message }: { message: string | null }) {
  return (
    message && (
      <p role="alert" className="text-meta font-bold text-ink">
        {message}
      </p>
    )
  );
}
