FROM debian:stable-slim
# Font.createFont needs fontconfig. Without it DifficultyRenderer fails
# its static init and every later call reports NoClassDefFoundError.
RUN apt-get update \
    && apt-get install -y --no-install-recommends fontconfig fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/*
COPY . /opt/app/
VOLUME /data
ENV BOTRINO_MOUNT=/data
ENTRYPOINT ["/opt/app/bin/ultimategdbot"]
CMD ["--batch-mode"]
