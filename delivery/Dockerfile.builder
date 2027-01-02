FROM debian:stable-slim
ARG JLINK_JDK_VERSION
ARG JLINK_JDK_SHA256
RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates curl tar gzip binutils \
    && rm -rf /var/lib/apt/lists/*
RUN set -eu \
    && major="${JLINK_JDK_VERSION%%.*}" \
    && file_ver="$(printf '%s' "$JLINK_JDK_VERSION" | tr '+' '_')" \
    && url_ver="$(printf '%s' "$JLINK_JDK_VERSION" | sed 's/+/%2B/g')" \
    && curl -fsSL -o /tmp/jdk.tar.gz \
        "https://github.com/adoptium/temurin${major}-binaries/releases/download/jdk-${url_ver}/OpenJDK${major}U-jdk_x64_linux_hotspot_${file_ver}.tar.gz" \
    && echo "${JLINK_JDK_SHA256}  /tmp/jdk.tar.gz" | sha256sum -c \
    && mkdir -p /opt/jdk \
    && tar -xzf /tmp/jdk.tar.gz -C /opt/jdk --strip-components=1 \
    && rm /tmp/jdk.tar.gz
RUN curl -fsSL -o /tmp/maven.tar.gz \
        https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.10.3/apache-maven-3.10.3-bin.tar.gz \
    && mkdir -p /opt/maven \
    && tar -xzf /tmp/maven.tar.gz -C /opt/maven --strip-components=1 \
    && rm /tmp/maven.tar.gz
ENV JAVA_HOME=/opt/jdk
ENV PATH=/opt/jdk/bin:/opt/maven/bin:/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
WORKDIR /src
COPY pom.xml /src/pom.xml
COPY delivery/pom.xml /src/delivery/pom.xml
COPY repo /src/repo
COPY jars /src/jars
RUN mvn -N -f delivery/pom.xml jlink:jlink -Dmaven.repo.local=/src/repo \
    && mkdir -p /src/delivery/target/maven-jlink/default/modules \
    && cp /src/jars/*.jar /src/delivery/target/maven-jlink/default/modules/
FROM scratch
COPY --from=0 /src/delivery/target/maven-jlink/default /
