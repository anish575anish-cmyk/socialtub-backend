FROM gradle:8.12-jdk21 AS build

WORKDIR /home/gradle/src

COPY settings.gradle.kts build.gradle.kts ./
COPY src ./src

RUN gradle installDist --no-daemon

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=build /home/gradle/src/build/install/socialtub-ktor-auth /app

ENV PORT=8080

EXPOSE 8080

CMD ["/app/bin/socialtub-ktor-auth"]
