type Props = { state: "loading" | "empty" | "error"; text: string };

// სიის სამი მდგომარეობა: იტვირთება, ცარიელია, შეცდომა.
export function StateMessage({ state, text }: Props) {
  return (
    <p
      role={state === "error" ? "alert" : "status"}
      className="rounded-base bg-surface px-6 py-10 text-center text-body text-muted"
    >
      {text}
    </p>
  );
}
