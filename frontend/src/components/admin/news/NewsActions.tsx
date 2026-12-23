"use client";

import { useDeactivateNews } from "@/api/news/deactivate";
import { usePublishNews } from "@/api/news/publish";
import type { NewsStatus } from "@/api/news/types";
import { StatusActions } from "@/components/admin/StatusActions";

export function NewsActions(props: { publicId: string; title: string; status: NewsStatus }) {
  return <StatusActions {...props} publish={usePublishNews()} deactivate={useDeactivateNews()} />;
}
