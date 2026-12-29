import type { MaterialDetail } from "@/api/materials/types";

// შესწორება ან ძველი ვერსია: მასალა გამოქვეყნებულია, ეს შინაარსი კი არა. სურათები სესიით უნდა ჩაიტვირთოს
// და გაზიარების ღილაკი არ ჩანს.
export function asUnpublished(detail: MaterialDetail): MaterialDetail {
  return { ...detail, material: { ...detail.material, publishedAt: null } };
}
