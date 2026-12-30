FROM debian:stable-slim
COPY . /opt/app/
VOLUME /data
ENV BOTRINO_MOUNT=/data
ENTRYPOINT ["/opt/app/bin/ultimategdbot"]
CMD ["--batch-mode"]
