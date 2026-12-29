# ტესტებს ბაზა სჭირდება და აქ არ ეშვება: განთავსებამდე ./mvnw verify უნდა გავიდეს.
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 1001 media && mkdir /uploads && chown media /uploads
COPY --from=build /app/target/media-*.jar app.jar
USER media
EXPOSE 3001
HEALTHCHECK --interval=10s --start-period=60s --retries=6 CMD ["bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/3001 && printf 'GET /api/health HTTP/1.0\\r\\n\\r\\n' >&3 && head -1 <&3 | grep -q ' 200'"]
CMD ["java", "-jar", "app.jar"]
