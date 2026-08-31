# Etape 1 : build avec maven et java 25 (le back tourne avec java 25, pas d'image récente avec)
FROM maven:3.9.16-eclipse-temurin-17 AS maven_upstream
FROM bellsoft/liberica-openjdk-alpine:25 AS builder

RUN apk add --no-cache bash procps curl tar openssh-client

ENV MAVEN_HOME=/usr/share/maven
COPY --from=maven_upstream ${MAVEN_HOME} ${MAVEN_HOME}
COPY --from=maven_upstream /usr/local/bin/mvn-entrypoint.sh /usr/local/bin/mvn-entrypoint.sh
RUN ln -s ${MAVEN_HOME}/bin/mvn /usr/bin/mvn

WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Etape n°2 : image finale légère
FROM bellsoft/liberica-openjdk-alpine:25
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]