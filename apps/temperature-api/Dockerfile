FROM gradle:9.6.1-jdk25-ubi10 AS build
WORKDIR /app
COPY build.gradle gradle.properties settings.gradle ./
COPY --chown=gradle:gradle . .
RUN --mount=type=cache,target=/home/gradle/.gradle/caches \
    --mount=type=cache,target=/home/gradle/.gradle/wrapper \
    gradle assemble --no-daemon --parallel --build-cache

FROM eclipse-temurin:25.0.2_10-jre-noble AS builder
WORKDIR /app
COPY --from=build /app/build/libs/*.jar /app/app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --destination extracted

FROM eclipse-temurin:25.0.2_10-jre-noble
WORKDIR /app
COPY --from=builder /app/extracted/dependencies/ ./
COPY --from=builder /app/extracted/spring-boot-loader/ ./
COPY --from=builder /app/extracted/snapshot-dependencies/ ./
COPY --from=builder /app/extracted/application/ ./
ENV TZ=Europe/Moscow
RUN ln -sf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
CMD ["java", "-jar", "app.jar"]