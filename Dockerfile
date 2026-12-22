FROM ghcr.io/cirruslabs/android-sdk:35
RUN apt-get update && apt-get install -y unzip curl make
RUN curl -fsSL https://services.gradle.org/distributions/gradle-8.10.2-bin.zip -o /tmp/g.zip \
 && unzip -q /tmp/g.zip -d /opt
ENV PATH="/opt/gradle-8.10.2/bin:${PATH}"
WORKDIR /src
COPY . .
CMD ["gradle", "assembleDebug", "--no-daemon"]
