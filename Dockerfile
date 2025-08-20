# Start with a Java image
FROM openjdk:17-jdk-slim

# Set working directory
WORKDIR /app

# Copy the Maven wrapper and the pom.xml before copying the source files
# This allows Docker to cache the dependencies more effectively
COPY .mvn/ .mvn
COPY mvnw pom.xml ./

# Grant executable permission to mvnw
RUN chmod +x mvnw

# Create volume to cache the Maven repository
VOLUME ["/root/.m2"]

# Run Maven to build the dependencies layer and cache it
RUN ./mvnw dependency:go-offline

# Now copy the source code
COPY src ./src

# Run Maven package to build the JAR file
RUN ./mvnw clean package -DskipTests

# Expose port 8080 for the application
EXPOSE 8080

# Command to run the application
CMD ["java", "-jar", "target/demo-0.0.1-SNAPSHOT.jar"]
