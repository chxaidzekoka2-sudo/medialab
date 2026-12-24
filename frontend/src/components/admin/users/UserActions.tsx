"use client";

import { useTranslations } from "next-intl";
import { useState } from "react";
import { useRestoreUser } from "@/api/users/restore";
import { useRevokeUser } from "@/api/users/revoke";
import type { User } from "@/api/users/types";
import { FormAlert } from "@/components/auth/FormAlert";
import { useAuthError } from "@/components/auth/useAuthError";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";

// აქტიურს უფლება უუქმდება; უარყოფილს ან გაუქმებულს უბრუნდება.
export function UserActions({ user }: { user: User }) {
  const t = useTranslations();
  const errorText = useAuthError();
  const [confirming, setConfirming] = useState(false);
  const revoke = useRevokeUser();
  const restore = useRestoreUser();
  const action = user.state === "ACTIVE" ? "revoke" : "restore";
  const busy = revoke.isPending || restore.isPending;

  function open() {
    revoke.reset();
    restore.reset();
    setConfirming(true);
  }

  function confirm() {
    const mutation = action === "revoke" ? revoke : restore;
    mutation.mutate(user.id, { onSettled: () => setConfirming(false) });
  }

  return (
    <div className="flex flex-col items-start gap-1 sm:items-end">
      <Button onClick={open} disabled={busy}>
        {t(`admin.users.${action}`)}
      </Button>
      <FormAlert message={errorText(revoke.error ?? restore.error)} />
      <Modal
        open={confirming}
        title={t(`admin.users.${action}`)}
        closeLabel={t("admin.actions.cancel")}
        onClose={() => setConfirming(false)}
      >
        <p className="mb-4 text-body">
          {t(`admin.users.confirm.${action}`, {
            name: `${user.firstName} ${user.lastName}`,
            role: t(`auth.roles.${user.role}`),
          })}
        </p>
        <div className="flex justify-end">
          <Button onClick={confirm} disabled={busy}>
            {t(`admin.users.${action}`)}
          </Button>
        </div>
      </Modal>
    </div>
  );
}
