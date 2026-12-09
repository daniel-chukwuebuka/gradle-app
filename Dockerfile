FROM gradle:8-jdk17 AS build
WORKDIR /src
COPY . .
RUN gradle installDist --no-daemon

FROM eclipse-temurin:17-jre
COPY --from=build /src/app/build/install/app /opt/app
ENTRYPOINT ["/opt/app/bin/app"]