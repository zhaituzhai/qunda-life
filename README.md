# 橡胶厂简易业务与财务管理系统

面向小型模具橡胶厂的本地 Web 管理系统，B/S 架构本地化，双击即可运行。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 21 / SpringBoot 3.3 / MyBatis-Plus 3.5 / SQLite |
| 前端 | Vue 3 / Vite 6 / Element Plus 2.9 / Axios |
| 打包 | 前端打包放入 SpringBoot `static` 目录，最终输出单个可执行 JAR |

## 功能模块

### 基础数据
- **产品管理**：橡胶件名称、规格型号、单位、销售单价，区分成品/原料
- **客商管理**：客户与供应商的名称、联系人、电话

### 进销存
- **销售开单**：选择客户 → 添加产品明细（多行）→ 自动计算金额 → 保存
- **采购入库**：选择供应商 → 添加原料/模具明细 → 自动计算金额 → 保存
- **库存盘点**：展示当前产品与原料的库存余量

### 简易财务
- **应收应付**：关联销售单和采购单的未结金额
- **收付款记录**：记录收款/付款流水，自动核减应收应付
- **日常支出**：记录电费、工资等非采购类支出
- **利润看板**：总收入 - 总采购 - 日常支出 = 当期利润

## UI 特性

- 全局 16px 大字体，表格行高加大，长辈友好
- 所有选择项均为下拉框选择，禁止手动输入，防呆设计
- 金额 = 数量 × 单价，前端自动计算
- 所有列表支持导出 Excel
- 右上角"安全退出系统"按钮，优雅关闭应用

## 快速开始

### 环境要求

- JDK 21+
- Node.js 18+
- Maven 3.8+

### 一键打包

双击 `build.bat`，自动完成前端构建 + 后端打包。

或手动执行：

```bash
# 构建前端
cd frontend
npm install
npm run build

# 构建后端
cd ../backend
mvn clean package -DskipTests
```

### 启动系统

双击 `start.bat`，自动启动 JAR 并打开浏览器访问 `http://localhost:8080`。

或手动执行：

```bash
java -jar backend/target/rubber-factory.jar
```

### 开发调试

双击 `dev.bat`，同时启动后端（8080）和前端开发服务器（3000，支持热更新）。

或手动执行：

```bash
# 终端1 - 启动后端
cd backend
mvn spring-boot:run

# 终端2 - 启动前端
cd frontend
npm install
npm run dev
```

### 停止系统

- 网页右上角点击"安全退出系统"
- 或双击 `stop.bat`

## 数据库

使用 SQLite，数据库文件 `rubber_factory.db` 在首次启动时自动创建于 JAR 同级目录，无需额外配置。

## 项目结构

```
qunda-life/
├── backend/                    # 后端 SpringBoot 项目
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/rubber/factory/
│       │   ├── config/         # 配置类（SQLite、Web、关闭接口等）
│       │   ├── common/         # 统一响应封装
│       │   ├── entity/         # 实体类（9个）
│       │   ├── dto/            # 数据传输对象
│       │   ├── mapper/         # MyBatis-Plus Mapper
│       │   ├── service/        # 服务层
│       │   └── controller/     # 控制器（8个）
│       └── resources/
│           ├── application.yml
│           ├── db/schema.sql   # 建表脚本
│           └── static/         # 前端构建产物
├── frontend/                   # 前端 Vue3 项目
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── router/             # 路由配置
│       ├── styles/             # 全局样式
│       ├── utils/              # Axios封装、API接口
│       └── views/              # 页面组件（10个）
├── build.bat                   # 一键打包
├── start.bat                   # 启动系统
├── stop.bat                    # 停止系统
└── dev.bat                     # 开发模式启动
```
