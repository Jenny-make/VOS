# 部署说明

## 打包

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.12.7-hotspot'
$env:Path="$env:JAVA_HOME\bin;" + $env:Path
D:\gradle-8.7-all\gradle-8.7\bin\gradle.bat bootJar
```

## 服务器环境变量

```bash
export SPRING_PROFILES_ACTIVE=prod
export MYSQL_URL='jdbc:mysql://<mysql-host>:3306/vos_platform?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai'
export MYSQL_USERNAME='<mysql-user>'
export MYSQL_PASSWORD='<mysql-password>'
export SERVER_PORT='8080'
```

## 直接运行

```bash
java -jar vos-project-0.0.1-SNAPSHOT.jar
```

## Docker 运行

```bash
docker build -t vos-project:latest .
docker run -d --name vos-project \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e MYSQL_URL="$MYSQL_URL" \
  -e MYSQL_USERNAME="$MYSQL_USERNAME" \
  -e MYSQL_PASSWORD="$MYSQL_PASSWORD" \
  -e SERVER_PORT=8080 \
  -p 8080:8080 \
  vos-project:latest
```
