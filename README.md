# pigeon-shouhuan-backend

肉鸽养殖手环 App 的后端服务，处理鸽笼与标签绑定、产蛋、抽蛋、照蛋、加仔、异常登记和生产报表。配套前端见 [pigeon-shouhuan-front](https://github.com/zjea/pigeon-shouhuan-front)。

## 源码和配置

本仓库从当前工作目录导入，保留业务实现和原许可证。数据库连接、签名密钥、远程部署凭据、示例联系方式和 SQL 数据已移除或替换。原仓库的提交历史不包含在此副本中。

使用 JDK 8 和 Maven。在具备依赖的环境中，运行 `mvn test-compile` 编译主代码和测试代码，运行 `mvn package` 打包为 `target/renren-fast.jar`。项目原有配置默认跳过测试执行。部分测试会写入数据，请仅在隔离环境使用。

启动前请通过运行环境注入配置，勿把实际值提交到仓库。

| 环境变量 | 用途 |
| --- | --- |
| `PIGEON_DB_URL` | MySQL JDBC 连接地址 |
| `PIGEON_DB_USERNAME`、`PIGEON_DB_PASSWORD` | 数据库账号和口令 |
| `PIGEON_JWT_SECRET` | 独立生成的 Base64 编码 JWT 签名密钥 |
| `PIGEON_REDIS_HOST`、`PIGEON_REDIS_PASSWORD` | 启用 Redis 时使用 |
| `PIGEON_DEPLOY_ADDR`、`PIGEON_DEPLOY_USERNAME`、`PIGEON_DEPLOY_PASSWORD` | 仅供原有 Maven 远程部署插件使用，普通构建无需提供 |

默认配置为 `dev`，应用端口为 `9081`。如需切换环境，可设置 `SPRING_PROFILES_ACTIVE`。

## 数据库与运行限制

`db/` 只保留历史表结构，含删表语句，**请勿在已有业务库中直接执行**。当前业务依赖的 `user`、`shed`、`cage`、`neighbor_cage`、`take_egg_record`、`check_egg_record` 和 `add_child_record` 等表没有完整的初始化脚本，`lay_egg_record` 也有版本差异。需要另行准备与当前实体和 Mapper 匹配的数据库。服务端权限校验和数据一致性尚待核查修复，请勿直接对外部署。

---

## 原始 renren-fast 框架说明

以下为保留的框架参考资料，其中的演示、依赖版本、初始化和启动步骤仅适用于原模板。本项目以顶部说明和实际代码为准。

**项目说明**
- renren-fast是一个轻量级的，前后端分离的Java快速开发平台，能快速开发项目并交付【接私活利器】
- 支持MySQL、Oracle、SQL Server、PostgreSQL等主流数据库
- 演示环境：http://demo.open.renren.io/renren-security
- 前端地址：https://gitee.com/renrenio/renren-fast-vue
- 代码生成器：https://gitee.com/renrenio/renren-generator

<br>


**具有如下特点**
- 友好的代码结构及注释，便于阅读及二次开发
- 实现前后端分离，通过token进行数据交互，前端再也不用关注后端技术
- 灵活的权限控制，可控制到页面或按钮，满足绝大部分的权限需求
- 页面交互使用Vue2.x，极大的提高了开发效率
- 完善的代码生成机制，可在线生成entity、xml、dao、service、vue、sql代码，减少70%以上的开发任务
- 引入quartz定时任务，可动态完成任务的添加、修改、删除、暂停、恢复及日志查看等功能
- 引入API模板，根据token作为登录令牌，极大的方便了APP接口开发
- 引入Hibernate Validator校验框架，轻松实现后端校验
- 引入云存储服务，已支持：七牛云、阿里云、腾讯云等
- 引入swagger文档支持，方便编写API接口文档
<br>

**项目结构**
```
renren-fast
├─db  项目SQL语句
│
├─common 公共模块
│  ├─aspect 系统日志
│  ├─exception 异常处理
│  ├─validator 后台校验
│  └─xss XSS过滤
│
├─config 配置信息
│
├─modules 功能模块
│  ├─app API接口模块(APP调用)
│  ├─job 定时任务模块
│  ├─oss 文件服务模块
│  └─sys 权限模块
│
├─RenrenApplication 项目启动类
│
├──resources
│  ├─mapper SQL对应的XML文件
│  └─static 静态资源

```
<br>

**如何交流、反馈、参与贡献？**
- 开发文档：https://www.renren.io/guide
- Git仓库：https://gitee.com/renrenio/renren-fast
- [人人开源社区](https://www.renren.io/community)：https://www.renren.io/community
- 官方QQ群：324780204、145799952
- 技术讨论、二次开发等咨询、问题和建议，请移步到人人开源社区，我会在第一时间进行解答和回复！
- 如需关注项目最新动态，请Watch、Star项目，同时也是对项目最好的支持
- 微信扫码并关注【人人开源】，获得项目最新动态及更新提醒

<br>

![输入图片说明](https://images.gitee.com/uploads/images/2019/0307/090140_260d672d_63154.jpeg "在这里输入图片标题")

<br>


**技术选型：**
- 核心框架：Spring Boot 2.1
- 安全框架：Apache Shiro 1.4
- 视图框架：Spring MVC 5.0
- 持久层框架：MyBatis 3.3
- 定时器：Quartz 2.3
- 数据库连接池：Druid 1.0
- 日志管理：SLF4J 1.7、Log4j
- 页面交互：Vue2.x
<br>


 **后端部署**
- 通过git下载源码
- idea、eclipse需安装lombok插件，不然会提示找不到entity的get set方法
- 创建数据库pigeon_breed_app，数据库编码为UTF-8
- 执行db/mysql.sql文件，初始化数据
- 连接信息请按本文顶部的环境变量设置。
- Eclipse、IDEA运行RenrenApplication.java，则可启动项目
- Swagger文档路径：http://localhost:8080/renren-fast/swagger/index.html
- Swagger注解路径：http://localhost:8080/renren-fast/swagger-ui.html

<br>

 **前端部署**
 - 本项目是前后端分离的，还需要部署前端，才能运行起来
 - 前端下载地址：https://gitee.com/renrenio/renren-fast-vue
 - 前端部署文档：https://gitee.com/renrenio/renren-fast-vue/wikis/Home

 <br>

 **项目演示**
- 演示地址：http://demo.open.renren.io/renren-fast
<br>

**接口文档效果图：**
![输入图片说明](https://images.gitee.com/uploads/images/2018/0728/145341_73ba6f75_63154.jpeg "在这里输入图片标题")

<br> <br> <br>


**效果图：**
![输入图片说明](https://gitee.com/uploads/images/2018/0505/173115_d3c045ef_63154.jpeg "在这里输入图片标题")
![输入图片说明](https://gitee.com/uploads/images/2018/0624/225728_b06f72b3_63154.jpeg "在这里输入图片标题")
![输入图片说明](https://gitee.com/uploads/images/2018/0505/173140_79928d91_63154.jpeg "在这里输入图片标题")
![输入图片说明](https://gitee.com/uploads/images/2018/0505/173151_12d065db_63154.jpeg "在这里输入图片标题")

<br>
