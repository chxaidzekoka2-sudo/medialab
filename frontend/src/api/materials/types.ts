import { z } from "zod";

// ოთხი განყოფილება (BRD 3). SEU Stories მათგან გამიჯნულია, მაგრამ მასალის იგივე გზას გადის.
export const sectionCodes = ["PRINT_MEDIA", "ON_AIR", "TV", "FRAME"] as const;
export const allSectionCodes = [...sectionCodes, "STORIES"] as const;
export type SectionCode = (typeof allSectionCodes)[number];

export const materialSchema = z.object({
  publicId: z.string(),
  section: z.object({ code: z.enum(allSectionCodes), brand: z.string(), nameGe: z.string() }),
  title: z.string(),
  description: z.string(),
  publishedAt: z.string(),
  coverUrl: z.string().nullable(),
  durationSeconds: z.number().nullable(),
  photoCount: z.number().nullable(),
  authors: z.array(z.object({ firstName: z.string(), lastName: z.string(), role: z.string(), supervisor: z.boolean() })),
});

export const materialDetailSchema = z.object({
  material: materialSchema.extend({ academicYear: z.number(), semester: z.enum(["FALL", "SPRING"]) }),
  audioUrl: z.string().startsWith("https://").nullable(),
  transcript: z.string().nullable(),
  videoUrl: z.string().nullable(),
  photos: z.array(z.string()),
  pdfUrl: z.string().nullable(),
  body: z.string().nullable(),
});

export type MaterialDetail = z.infer<typeof materialDetailSchema>;

export const materialPageSchema = z.object({
  items: z.array(materialSchema),
  page: z.number(),
  totalPages: z.number(),
  totalItems: z.number(),
});

export type Material = z.infer<typeof materialSchema>;
export type MaterialPage = z.infer<typeof materialPageSchema>;

export const semesters = ["FALL", "SPRING"] as const;
export type Semester = (typeof semesters)[number];

export type MaterialsParams = {
  size: number;
  section?: SectionCode;
  year?: number;
  semester?: Semester;
  author?: string;
  home?: boolean; // მთავარი გვერდის ნაკადი: SEU Stories-ის გარეშე
  profile?: string; // სტუდენტის პროფილის კოდი: მისი ატვირთული და ავტორად მითითებული
};

export const yearsSchema = z.array(z.number());

export const materialStatuses = ["DRAFT", "PENDING", "RETURNED", "REJECTED", "PUBLISHED", "DEACTIVATED"] as const;
export const requestKinds = ["EDIT", "DEACTIVATE", "DELETE"] as const;
export type RequestKind = (typeof requestKinds)[number];
export type MaterialStatus = (typeof materialStatuses)[number];

export const adminMaterialPageSchema = z.object({
  items: z.array(
    z.object({
      publicId: z.string(),
      title: z.string(),
      sectionBrand: z.string(),
      status: z.enum(materialStatuses),
      publishedAt: z.string().nullable(),
      ownerName: z.string().nullable(),
      requestKind: z.enum(requestKinds).nullable(),
      decisionComment: z.string().nullable(),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

const file = z.string().trim().max(500).regex(/^(|https:\/\/\S+|\/(?!\/)\S*)$/);
// აუდიო მხოლოდ SoundCloud-იდან (TD-18.7); იგივე წესი ბექშიცაა (MaterialRequest.SOUNDCLOUD).
export const soundCloudUrl = /^https:\/\/(www\.|m\.)?soundcloud\.com\/[\w-]+\/[\w-]+(\/[\w-]+)?\/?([?#]\S*)?$/;
const youtube = /^(|https:\/\/(www\.|m\.)?(youtube\.com\/(watch\?(\S*&)?v=|embed\/|shorts\/|live\/)|youtu\.be\/)[\w-]{11}([?&#]\S*)?)$/;

// ფორმის შემოწმება; იგივე წესები ბექშიც მოწმდება.
export const materialInputSchema = z.object({
  section: z.enum(allSectionCodes),
  title: z.string().trim().min(1).max(200),
  description: z.string().trim().max(20000),
  academicYear: z.coerce.number().int().min(2000).max(2100),
  semester: z.enum(["FALL", "SPRING"]),
  coverUrl: file,
  authors: z
    .array(
      z.object({
        firstName: z.string().trim().min(1).max(100),
        lastName: z.string().trim().min(1).max(100),
        role: z.string().trim().min(1).max(100),
        supervisor: z.boolean().default(false),
        // არასავალდებულო SEU-ს მეილი: ნამუშევარი ამ სტუდენტის პროფილშიც ჩანს. დომენს ბექი ამოწმებს.
        email: z.string().trim().max(254).regex(/^(|[^@\s]+@[^@\s]+)$/).default(""),
      }),
    )
    .max(10),
  pdfUrl: file,
  audioUrl: z.string().trim().max(500).regex(soundCloudUrl).or(z.literal("")),
  transcript: z.string().max(100000),
  videoUrl: z.string().trim().max(500).regex(youtube),
  // „წთ:წმ“ წამებად; ცარიელი ნიშნავს, რომ ხანგრძლივობა უცნობია.
  durationSeconds: z
    .string()
    .trim()
    .regex(/^(|\d{1,3}:[0-5]\d)$/)
    .transform((value) => {
      const [minutes, seconds] = value.split(":").map(Number);
      return value ? minutes * 60 + seconds : null;
    })
    .refine((value) => value !== 0),
  // ყოველ ხაზზე ერთი ფოტოს ბმული; თანმიმდევრობა ინახება.
  photos: z
    .string()
    .transform((value) => value.split("\n").map((line) => line.trim()).filter(Boolean))
    .pipe(z.array(file).max(60)),
  body: z.string().max(100000),
});

export const adminMaterialSchema = z.object({
  publicId: z.string(),
  section: z.enum(allSectionCodes),
  title: z.string(),
  description: z.string(),
  academicYear: z.number(),
  semester: z.enum(["FALL", "SPRING"]),
  status: z.enum(materialStatuses),
  coverUrl: z.string().nullable(),
  authors: z.array(z.object({ firstName: z.string(), lastName: z.string(), role: z.string(), supervisor: z.boolean(), email: z.string().nullable() })),
  pdfUrl: z.string().nullable(),
  audioUrl: z.string().nullable(),
  transcript: z.string().nullable(),
  videoUrl: z.string().nullable(),
  durationSeconds: z.number().nullable(),
  photos: z.array(z.string()),
  body: z.string().nullable(),
  ownerName: z.string().nullable(),
  mine: z.boolean(),
  decisionComment: z.string().nullable(),
  requestKind: z.enum(requestKinds).nullable(),
});

// დასადასტურებელი: რედაქტორის რიგი (PUBLISH, EDIT) და ადმინის რიგი (DEACTIVATE, DELETE).
export const queuePageSchema = z.object({
  items: z.array(
    z.object({
      publicId: z.string(),
      title: z.string(),
      sectionBrand: z.string(),
      ownerName: z.string().nullable(),
      kind: z.enum(["PUBLISH", ...requestKinds]),
      since: z.string().nullable(),
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
  totalItems: z.number(),
});

export type QueuePage = z.infer<typeof queuePageSchema>;
export type QueueRow = QueuePage["items"][number];
export type AdminMaterialRow = AdminMaterialPage["items"][number];

export type AdminMaterialPage = z.infer<typeof adminMaterialPageSchema>;
export type AdminMaterial = z.infer<typeof adminMaterialSchema>;
export type MaterialInput = z.infer<typeof materialInputSchema>;
