# იგივე ვერსია, რაც ბაზას აქვს: pg_dump ბაზაზე ძველი არ უნდა იყოს.
FROM postgres:18
RUN apt-get update && apt-get install -y --no-install-recommends restic && rm -rf /var/lib/apt/lists/*
COPY backup.sh /usr/local/bin/backup
RUN chmod +x /usr/local/bin/backup
ENTRYPOINT ["backup"]
CMD ["schedule"]
# 26 საათზე ძველი ასლი ნიშნავს, რომ ბოლო ვერ გაკეთდა: კონტეინერი „unhealthy“ გახდება.
HEALTHCHECK --interval=5m --start-period=10m CMD test -n "$(find /backups/last-success -mmin -1560)"
