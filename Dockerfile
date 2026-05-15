FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Copiar todo el proyecto al contenedor
COPY . .

# Crear carpeta de compilación
RUN mkdir -p java/build

# Compilar todos los archivos Java
RUN javac -d java/build java/src/structures/*.java java/src/utils/*.java java/src/server/*.java java/src/Main.java

# Puerto expuesto por el contenedor (Render usa 10000 por defecto si no se especifica, pero lo inyecta en PORT)
EXPOSE 8080

# Ejecutar el servidor Java
CMD ["java", "-cp", "java/build", "Main"]
