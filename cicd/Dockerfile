# 与 build-offline.sh 共用基础镜像版本。
ARG BASE_VERSION=21-noble-v2

FROM hiauth-runtime:${BASE_VERSION}-${TARGETARCH}

VOLUME /data

COPY ./cicd/nginx.conf /etc/nginx/nginx.conf
COPY ./hiauth-front/apps/web-auth/dist/ /html/admin/
COPY ./cicd/hiauth.properties /hiauth/conf/hiauth.properties

COPY ./hiauth-server/target/hiauth-server.jar /hiauth/app.jar
EXPOSE 80 8080
ENTRYPOINT ["/bin/bash", "-c", "java -jar /hiauth/app.jar & exec nginx -g 'daemon off;'"]
