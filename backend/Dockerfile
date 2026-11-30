# 1단계: Gradle로 jar 빌드 (VM에 Gradle을 설치할 필요 없음)
FROM gradle:8-jdk17 AS build
WORKDIR /app
# 의존성만 먼저 받아 두는 층 → build.gradle이 안 바뀌면 캐시로 건너뜀
COPY settings.gradle build.gradle ./
RUN gradle dependencies --no-daemon > /dev/null
# 소스 복사 후 빌드
COPY src ./src
RUN gradle bootJar --no-daemon

# 2단계: 실행용 이미지 (JRE만 포함해서 가볍게)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
