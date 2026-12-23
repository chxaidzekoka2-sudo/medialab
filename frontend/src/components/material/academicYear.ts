// სასწავლო წელი სექტემბერში იწყება.
export function academicYear(date: Date) {
  return date.getMonth() >= 8 ? date.getFullYear() : date.getFullYear() - 1;
}
