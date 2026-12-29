#!/bin/bash
# ამოწმებს, რომ მთელი საიტი Docker-ში ეშვება და ასლიდან აღდგება. სერვერზე, სადაც საიტი უკვე მუშაობს, ნუ გაუშვებთ:
# 80 და 443 პორტები თავისუფალი უნდა იყოს. ცალკე სახელით ეშვება და ბოლოს მხოლოდ თავისას შლის.
set -euo pipefail
cd "$(dirname "$0")"

work=$(mktemp -d)
mkdir "$work/certs" "$work/backups"
openssl req -x509 -newkey rsa:2048 -nodes -days 1 -subj "/CN=localhost" \
  -keyout "$work/certs/privkey.pem" -out "$work/certs/fullchain.pem" 2> /dev/null
cat > "$work/env" <<ENV
DOMAIN=localhost
DB_PASSWORD=smoke$RANDOM$RANDOM
ADMIN_EMAIL=smoke@seu.edu.ge
ADMIN_PASSWORD=smoke$RANDOM$RANDOM
BACKUP_DIR=$work/backups
BACKUP_PASSWORD=smoke$RANDOM
CERT_DIR=$work/certs
ENV_FILE=$work/env
ENV
source "$work/env"

dc() { docker compose -p seu-media-smoke --env-file "$work/env" "$@"; }
finish() {
  code=$?
  if [ $code -ne 0 ]; then dc ps; dc logs --tail 40; fi
  dc down --volumes > /dev/null 2>&1
  docker run --rm -v "$work:/work" postgres:18 bash -c "rm -rf /work/*"
  rmdir "$work"
  exit $code
}
trap finish EXIT

web() { curl -sk -b "$work/cookies" -c "$work/cookies" "$@"; }
status() { web -o /dev/null -w "%{http_code}" "$1"; }
expect() { if [ "$2" = "$3" ]; then echo "ok    $1"; else echo "FAIL  $1: $2, უნდა იყოს $3"; exit 1; fi; }

dc up -d --build --wait

expect "http გადადის https-ზე" "$(curl -s -o /dev/null -w "%{http_code} %{redirect_url}" http://localhost/ge)" "301 https://localhost/ge"
expect "მთავარი გვერდი" "$(status https://localhost/ge)" 200
expect "ბექი და ბაზა" "$(status https://localhost/api/health)" 200
expect "HSTS" "$(web -I https://localhost/ge | grep -ci '^strict-transport-security')" 1
expect "ბაზა გარედან დახურულია" "$(dc port db 5432 2> /dev/null | grep -c '[1-9][0-9]*$' || true)" 0

web -o /dev/null https://localhost/api/auth/csrf
token() { awk '$6 == "XSRF-TOKEN" { print $7 }' "$work/cookies"; }
login=$(web -o /dev/null -w "%{http_code}" -H "X-XSRF-TOKEN: $(token)" -H "Content-Type: application/json" \
  -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$ADMIN_PASSWORD\"}" https://localhost/api/auth/login)
expect "პირველი ადმინისტრატორი შედის" "${login:0:1}" 2
expect "cookie მხოლოდ https-ით იგზავნება" "$(awk '$6 == "JSESSIONID" { print $4 }' "$work/cookies")" TRUE
expect "ადმინის პანელის მონაცემი" "$(status https://localhost/api/admin/users)" 200

web -o /dev/null https://localhost/api/auth/csrf
echo '<svg xmlns="http://www.w3.org/2000/svg" width="10" height="10"><rect width="10" height="10"/></svg>' > "$work/logo.svg"
file=$(web -H "X-XSRF-TOKEN: $(token)" -F kind=LOGO -F "file=@$work/logo.svg;type=image/svg+xml" https://localhost/api/files \
  | grep -o '/api/files/[^"]*' || true)
expect "ფაილი აიტვირთა" "$(status "https://localhost$file")" 200

# აღდგენა: ვაფუჭებთ ბაზასა და ფაილებს და ასლიდან ვაბრუნებთ.
count() { dc exec -T db psql -U seu_media -d seu_media -tAc "SELECT count(*) FROM section"; }
sections=$(count)
dc run --rm backup now
dc stop backend frontend
dc exec -T db psql -q -U seu_media -d seu_media -c "DROP TABLE section CASCADE"
dc run --rm --entrypoint sh backup -c "rm -f /uploads/*"
dc run --rm backup restore latest
dc up -d --wait
expect "ბაზა აღდგა" "$(count)" "$sections"
web -o /dev/null https://localhost/api/auth/csrf
web -o /dev/null -H "X-XSRF-TOKEN: $(token)" -H "Content-Type: application/json" \
  -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$ADMIN_PASSWORD\"}" https://localhost/api/auth/login
expect "ფაილი აღდგა" "$(status "https://localhost$file")" 200
echo "ყველაფერი მუშაობს"
