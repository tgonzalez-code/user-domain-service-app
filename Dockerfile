FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/*.jar app.jar
ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport"
ENTRYPOINT ["java","-jar","app.jar","--spring.profiles.active=user"]