# 抽奖管理后台系统

基于 **Kotlin + Spring Boot + Vaadin (Karibu DSL)** 实现的抽奖管理后台系统。

## 技术栈

- **后端框架**: Spring Boot 3.2.1
- **开发语言**: Kotlin 1.9.21
- **UI 框架**: Vaadin 24.3.0
- **DSL**: Karibu DSL 2.1.2
- **ORM**: MyBatis-Plus 3.5.5
- **数据库**: MySQL 8.0+
- **构建工具**: Gradle

## 功能模块

### 1. 仪表盘 (Dashboard)
- 活动总数统计
- 奖品总数统计
- 今日中奖次数统计
- 最近中奖记录展示

### 2. 活动管理
- 活动列表（支持分页）
- 新增/编辑/删除活动
- 活动状态控制（未开始/进行中/已结束）
- 字段校验（名称、描述、时间范围）

### 3. 奖品管理
- 奖品列表（支持分页）
- 新增/编辑/删除奖品
- 关联活动
- 奖品库存展示
- 中奖概率设置

### 4. 中奖记录管理
- 中奖记录列表（支持分页）
- 按活动ID筛选
- 按用户标识筛选
- 展示中奖时间、奖品信息、发放状态

## 快速开始

### 前置要求

- JDK 17+
- MySQL 8.0+
- Gradle 8.0+

### 数据库初始化

```bash
# 执行 lottery.sql 创建数据库和表结构
mysql -u root -p < lottery.sql
```

### 配置数据库

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lottery_activity_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

### 运行项目

```bash
# 使用 Gradle 运行
./gradlew bootRun

# 或者在 Windows 上
gradlew.bat bootRun
```

项目启动后，浏览器会自动打开 `http://localhost:8080`

## 项目结构

```
src/main/kotlin/com/lottery/admin/
├── LotteryAdminApplication.kt          # 应用入口
├── config/
│   └── MyBatisPlusConfig.kt           # MyBatis-Plus 配置
├── entity/                             # 实体类
│   ├── Activity.kt                    # 活动实体
│   ├── Prize.kt                       # 奖品实体
│   └── WinningRecord.kt               # 中奖记录实体
├── mapper/                             # MyBatis Mapper
│   ├── ActivityMapper.kt
│   ├── PrizeMapper.kt
│   └── WinningRecordMapper.kt
├── service/                            # 业务服务层
│   ├── ActivityService.kt
│   ├── PrizeService.kt
│   └── WinningRecordService.kt
└── ui/                                 # UI 层（Vaadin + Karibu DSL）
    ├── MainLayout.kt                  # 主布局（Header + 侧边栏）
    ├── DashboardView.kt               # 仪表盘
    ├── activity/
    │   ├── ActivityListView.kt        # 活动列表
    │   └── ActivityFormView.kt        # 活动表单
    ├── prize/
    │   ├── PrizeListView.kt           # 奖品列表
    │   └── PrizeFormView.kt           # 奖品表单
    └── record/
        └── RecordListView.kt          # 中奖记录列表
```

## 核心特性

### 1. Karibu DSL 风格
所有 UI 代码使用 Karibu DSL 编写，代码简洁易读：

```kotlin
verticalLayout {
    h2("活动列表")
    grid<Activity> {
        addColumn { it.actName }.setHeader("活动名称")
        // ...
    }
}
```

### 2. MyBatis-Plus 分页
统一使用 MyBatis-Plus 的分页能力，无需编写 XML：

```kotlin
fun getPage(pageNum: Int, pageSize: Int): Page<Activity> {
    val page = Page<Activity>(pageNum.toLong(), pageSize.toLong())
    return page(page)
}
```

### 3. Vaadin Binder 校验
表单使用 Binder 进行字段校验：

```kotlin
binder.forField(nameField)
    .asRequired("活动名称不能为空")
    .withValidator({ it.length <= 100 }, "活动名称不能超过100字符")
    .bind(Activity::actName.name)
```

### 4. 经典后台布局
- 顶部 Header 显示系统标题
- 左侧菜单栏导航
- 右侧内容区展示页面

## 扩展建议

1. **权限管理**: 集成 Spring Security 实现用户认证和权限控制
2. **日志审计**: 添加操作日志记录
3. **数据导出**: 支持 Excel 导出功能
4. **图表统计**: 使用 Vaadin Charts 添加数据可视化
5. **消息通知**: 集成消息推送功能

## License

MIT License
