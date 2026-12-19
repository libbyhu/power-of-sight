# syntax=docker/dockerfile:1

# --- 建置階段：用 JDK 編譯並打包成 jar ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# 先只複製 Maven 設定並下載相依套件。程式碼改動時這一層可以沿用快取，建置比較快。
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src src
RUN ./mvnw -B -q package -DskipTests && cp target/*.jar app.jar

# --- 執行階段：只放 JRE 和 jar，映像檔較小 ---
FROM eclipse-temurin:21-jre
WORKDIR /app

# 不以 root 身分執行
RUN useradd --system --uid 1001 app
COPY --from=build /app/app.jar app.jar
USER app

ENV SPRING_PROFILES_ACTIVE=postgres
# 固定 heap 上限，讓記憶體用量（也就是 Railway 的費用）可預期；
# SerialGC 適合小 heap、單核心的容器；記憶體不足時直接結束，交由平台重新啟動。
ENV JAVA_TOOL_OPTIONS="-Xmx384m -XX:+UseSerialGC -XX:+ExitOnOutOfMemoryError"

# 平台會以 PORT 環境變數指定連接埠（見 application.properties），預設 8080
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
