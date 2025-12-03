# ============================================
# MULTI-STAGE DOCKERFILE FOR PATIENT SERVICE
# ============================================
# Stage 1: Build application
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

# Copy pom.xml và download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build application (skip tests để build nhanh)
RUN mvn clean package -B -DskipTests

# Stage 2: Runtime image
FROM eclipse-temurin:25-jre-alpine

# Metadata
LABEL maintainer="Team 4"
LABEL description="Patient & Test Order Service"

# Cấu hình múi giờ Việt Nam
ENV TZ=Asia/Ho_Chi_Minh

# Tạo user non-root
RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app

# Copy JAR file từ build stage
COPY --from=build /app/target/*.jar app.jar

# Change ownership
RUN chown spring:spring app.jar

# Chuyển sang user spring
USER spring:spring

# Expose port 8084 (Khác với IAM 8083)
EXPOSE 8084

# Health check
# Check vào port 8084
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8084/v3/api-docs || exit 1

# JVM options
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -XX:+UseStringDeduplication"

# Run application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]