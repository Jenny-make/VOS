# VOS 号码资源运营平台

初始版 Spring Boot 单体项目，按当前文档口径实现：

1. 主链路：号码上架 / 下架闭环
2. 副链路：外显号码核验工单闭环
3. 共享能力：任务模型、Outbox、路由投影、工单内话单冷热路由

## 当前已实现

1. 号码导入接口
2. 号码上架 / 下架任务接口
3. 路由投影查询接口
4. 外显号码核验工单创建接口
5. 工单内话单核验回填接口
6. 基于 JPA 的核心数据模型
7. 本地 Outbox 落库与投影更新

## 本地运行

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.12.7-hotspot'
$env:Path="$env:JAVA_HOME\bin;" + $env:Path
D:\gradle-8.7-all\gradle-8.7\bin\gradle.bat bootRun
```

## 配置说明

- 默认使用 H2 本地数据库，便于初始化验证
- `prod` 配置预留服务器 MySQL 环境变量
- Kafka 当前先以内聚的 Outbox + 本地投影器代替，后续可替换成真实消息投递器

