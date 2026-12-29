import { z } from "zod";

export const sectionCodes = ["PRINT_MEDIA", "ON_AIR", "TV", "FRAME", "STORIES"] as const;
export type SectionCode = (typeof sectionCodes)[number];

export const authorKinds = ["STUDENT", "LECTURER", "STAFF"] as const;
export type AuthorKind = (typeof authorKinds)[number];
export const maxCourse = 6;

export const materialSchema = z.object({
  publicId: z.string(),
  section: z.object({ code: z.enum(sectionCodes), brand: z.string(), nameGe: z.string() }),
  title: z.string(),
  description: z.string(),
  publishedAt: z.string(),
  coverUrl: z.string().nullable(),
  durationSeconds: z.number().nullable(),
  photoCount: z.number().nullable(),
  authors: z.array(z.object({ firstName: z.string(), lastName: z.string(), role: z.string(), supervisor: z.boolean() })),
});

export const materialDetailSchema = z.object({
  // publishedAt ცარიელია რედაქტორის განხილვაში, გამოქვეყნებამდე.
  material: materialSchema.extend({ publishedAt: z.string().nullable(), academicYear: z.number(), semester: z.enum(["FALL", "SPRING"]) }),
  audioUrl: z.string().startsWith("https://").nullable(),
  transcript: z.string().nullable(),
  videoUrl: z.string().nullable(),
  photos: z.array(z.string()),
  pdfUrl: z.string().nullable(),
  body: z.string().nullable(),
});

// რომელი ველები განსხვავდება ორ ვერსიას შორის.
export const changedFieldsSchema = z.array(
  z.enum([
    "title",
    "description",
    "coverUrl",
    "academicYear",
    "semester",
    "authors",
    "pdfUrl",
    "audioUrl",
    "transcript",
    "body",
    "videoUrl",
    "durationSeconds",
    "photos",
  ]),
);

const versionRowSchema = z.object({
  number: z.number(),
  title: z.string(),
  replacedAt: z.string(),
  replacedByName: z.string(),
});

export const versionPageSchema = z.object({ items: z.array(versionRowSchema), page: z.number(), totalPages: z.number() });

// მეილი, ვინ არის, პროგრამა და კურსი მხოლოდ პანელშია, საჯაროდ არ ჩანს.
export const formAuthorSchema = z.object({
  firstName: z.string(),
  lastName: z.string(),
  role: z.string(),
  supervisor: z.boolean(),
  email: z.string().nullable(),
  kind: z.enum(authorKinds).nullable(),
  program: z.string().nullable(),
  course: z.number().nullable(),
});

export type FormAuthor = z.infer<typeof formAuthorSchema>;

export const versionSchema = z.object({
  version: versionRowSchema,
  detail: materialDetailSchema,
  changed: changedFieldsSchema,
  authors: z.array(formAuthorSchema),
});

export type VersionPage = z.infer<typeof versionPageSchema>;
export type Version = z.infer<typeof versionSchema>;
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
  profile?: string;
};

export const yearsSchema = z.array(z.number());

export const materialStatuses = ["DRAFT", "PENDING", "RETURNED", "REJECTED", "PUBLISHED", "DEACTIVATED"] as const;
export type MaterialStatus = (typeof materialStatuses)[number];

export const removalKinds = ["DEACTIVATE", "DELETE"] as const;
export type RemovalKind = (typeof removalKinds)[number];
export type RemovalInput = { publicId: string; kind: RemovalKind };

// შესწორება და მოხსნის ან წაშლის მოთხოვნა. removal removalComment-ის გარეშე: მოთხოვნა ელოდება.
const changeSchema = z.object({
  editStatus: z.enum(["DRAFT", "PENDING", "RETURNED", "REJECTED"]).nullable(),
  editComment: z.string().nullable(),
  removal: z.enum(removalKinds).nullable(),
  removalComment: z.string().nullable(),
});
export type MaterialChange = z.infer<typeof changeSchema>;

export const adminMaterialPageSchema = z.object({
  items: z.array(
    z.object({
      publicId: z.string(),
      title: z.string(),
      sectionBrand: z.string(),
      status: z.enum(materialStatuses),
      publishedAt: z.string().nullable(),
      change: changeSchema,
    }),
  ),
  page: z.number(),
  totalPages: z.number(),
});

const file = z.string().trim().max(500).regex(/^(|https:\/\/\S+|\/(?!\/)\S*)$/);
const youtube = /^(|https:\/\/(www\.|m\.)?(youtube\.com\/(watch\?(\S*&)?v=|embed\/|shorts\/|live\/)|youtu\.be\/)[\w-]{11}([?&#]\S*)?)$/;

// ერთი ჩანაწერის ბმული; ფლეილისტი და მოკლე on.soundcloud.com ფლეერში არ ირთვება.
const soundcloud = /^(|https:\/\/(www\.|m\.)?soundcloud\.com\/[\w-]+\/(?!(sets|tracks|albums|likes|reposts)([\/?#]|$))[\w-]+(\/s-\w+)?\/?([?#]\S*)?)$/;

// ფორმის შემოწმება; იგივე წესები ბექშიც მოწმდება.
export const materialInputSchema = z.object({
  section: z.enum(sectionCodes),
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
        email: z.string().trim().max(200).default(""),
        kind: z.enum(authorKinds).nullable().default(null),
        program: z.string().trim().max(200).default(""),
        course: z.number().int().min(1).max(maxCourse).nullable().default(null),
      }),
    )
    .max(10),
  pdfUrl: file,
  audioUrl: z.string().trim().max(500).regex(soundcloud),
  transcript: z.string().max(100000),
  body: z.string().max(100000),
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
});

export const adminMaterialSchema = z.object({
  publicId: z.string(),
  section: z.enum(sectionCodes),
  title: z.string(),
  description: z.string(),
  academicYear: z.number(),
  semester: z.enum(["FALL", "SPRING"]),
  status: z.enum(materialStatuses),
  coverUrl: z.string().nullable(),
  authors: z.array(formAuthorSchema),
  pdfUrl: z.string().nullable(),
  audioUrl: z.string().nullable(),
  transcript: z.string().nullable(),
  videoUrl: z.string().nullable(),
  durationSeconds: z.number().nullable(),
  photos: z.array(z.string()),
  body: z.string().nullable(),
  decisionComment: z.string().nullable(),
  change: changeSchema,
});

export type AdminMaterialPage = z.infer<typeof adminMaterialPageSchema>;
export type AdminMaterial = z.infer<typeof adminMaterialSchema>;
export type MaterialInput = z.infer<typeof materialInputSchema>;
