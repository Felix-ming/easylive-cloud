# Easylive Cloud

基于 Spring Cloud 的视频社区平台后端，采用微服务架构，按业务拆分为网关、用户端、管理端、资源服务和互动服务。

> 学习/练手项目，用于实践 Spring Cloud 微服务、服务治理、分布式事务和常见中间件。

## 技术栈

- Spring Boot 2.7.18
- Spring Cloud 2021.0.6
- Spring Cloud Alibaba 2021.0.5.0
- Spring Cloud Gateway
- OpenFeign
- Seata
- MyBatis
- MySQL
- Redis
- Elasticsearch
- WebSocket
- Disruptor

## 模块说明

| 模块 | 说明 |
|---|---|
| easylive-cloud-gateway | 统一网关与路由 |
| easylive-cloud-web | 用户端业务服务 |
| easylive-cloud-admin | 管理端业务服务 |
| easylive-cloud-resource | 资源与文件服务 |
| easylive-cloud-interact | 内容互动相关服务 |
| easylive-cloud-common | 通用组件、缓存与公共实体 |
| easylive-cloud-base | 基础常量、异常、工具类 |

## 快速开始

1. 初始化数据库：执行根目录 `create_table.sql`。
2. 配置 MySQL、Redis、Nacos、Seata 等中间件地址。
3. 使用 Maven 编译并启动各模块：

```bash
mvn clean install -DskipTests
```

4. 按依赖顺序启动服务：`base/common` → 业务服务 → `gateway`。

## 说明

本项目以功能实现和学习微服务治理为主，不保证生产级可用。
