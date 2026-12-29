#!/bin/bash
# ბაზისა და ატვირთული ფაილების სარეზერვო ასლი (restic, დაშიფრული).
#   schedule        ყოველდღე 03:00-ზე
#   now             ახლავე
#   list            არსებული ასლები
#   restore ID      აღდგენა; ID სიიდან ან latest. ბაზის ახლანდელ მონაცემს ცვლის!
set -euo pipefail

backup() {
  restic cat config > /dev/null 2>&1 || restic init
  mkdir -p /dump
  # ჯერ ბაზა, მერე ფაილები: ბაზაში ნახსენები ყველა ფაილი ასლში აუცილებლად მოხვდება.
  pg_dump --format=custom --file=/dump/db.dump
  restic backup --host media /dump /uploads
  rm /dump/db.dump
  restic forget --host media --keep-daily 30 --keep-monthly 12 --prune
  touch /backups/last-success
  echo "ასლი გაკეთდა: $(date)"
}

restore() {
  rm -rf /restore
  restic restore "$1" --target /restore
  # ან მთლიანად აღდგება, ან არაფერი შეიცვლება.
  pg_restore --clean --if-exists --no-owner --single-transaction --exit-on-error --dbname="$PGDATABASE" /restore/dump/db.dump
  # ახალი ფაილები არ იშლება, აკლებული ბრუნდება.
  cp -a /restore/uploads/. /uploads/
  rm -rf /restore
  echo "აღდგა: $1"
}

schedule() {
  # პირველი გაშვებისას ან გამოტოვებული ასლის შემთხვევაში 03:00-ს არ ველოდებით.
  if [ -z "$(find /backups/last-success -mmin -1560 2> /dev/null)" ]; then
    "$0" now || echo "ასლი ვერ გაკეთდა" >&2
  fi
  while true; do
    next=$(date -d "03:00" +%s)
    if [ "$next" -le "$(date +%s)" ]; then next=$(date -d "tomorrow 03:00" +%s); fi
    sleep $((next - $(date +%s)))
    "$0" now || echo "ასლი ვერ გაკეთდა" >&2
  done
}

case "${1:-}" in
  schedule) schedule ;;
  now) backup ;;
  list) restic snapshots ;;
  restore) restore "${2:?მიუთითეთ ასლის ID ან latest}" ;;
  *) echo "გამოყენება: schedule | now | list | restore ID" >&2; exit 1 ;;
esac
