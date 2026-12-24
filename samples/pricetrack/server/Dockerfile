# The PriceTrack server. Build the distribution first; the image only adds a JRE (see README.md, "Deploy"):
#   ./gradlew :samples:pricetrack:server:installDist
#   docker build -t pricetrack-server samples/pricetrack/server
FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S app && adduser -S -G app app \
    && mkdir -p /app /data/storage && chown -R app:app /data
WORKDIR /app

COPY build/install/server/ ./

# STORAGE_DIR matters only without S3: mount a volume at /data then
ENV STORAGE_DIR=/data/storage \
    JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+ExitOnOutOfMemoryError"
USER app
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s \
    CMD wget -q -O /dev/null "http://127.0.0.1:${PORT:-8080}/health" || exit 1

ENTRYPOINT ["sh", "/app/bin/server"]
