# 东奥律师事务所管理系统

面向律所行政人员、审核人员和律师的业务管理系统。系统将入所申请、律师档案和合同管理关联起来。审核人员通过入所申请后，系统直接用申请资料建立律师档案，减少重复录入。管理人员可以按律师、案件类型和月份查看收案及管理费数据。

## 核心功能

| 模块 | 主要操作 |
| --- | --- |
| 入所申请与审核 | 填写申请、维护证明材料、提交审核，查看审核结果并修改被驳回的申请 |
| 律师档案 | 维护基本信息、执业证件、社会兼职、论文和法律顾问经历，办理转出申请与审核 |
| 合同经办 | 经办人登记合同，主任补充合同信息，后续可记录变更、退费、解除和交回情况 |
| 财务统计 | 按案件类型或律师汇总管理费，查询收案汇总、发票明细和律师个人归集数据 |
| 附件管理 | 上传、查询、下载和删除附件 |
| 系统管理 | 维护用户、角色和菜单，为角色分配菜单权限 |

## 入所审核如何生成档案

1. 申请人填写入所信息、添加证明材料并提交。审核人员在待审核列表中查看申请详情。
2. 如果驳回，申请人可以修改后重新提交。如果通过，系统将申请信息写入律师档案，将材料明细转为证件记录，再把档案关联信息写回申请单。
3. 审核服务先检查申请状态和已有档案关联，避免重复建档。建档、证件写入和申请单更新在同一个数据库事务中执行，任一步骤发生异常时一起回滚。

相关实现见 [入所审核服务](lawFirm-management-parent/lawFirm-management-web/src/main/java/com/ychs/web/onboarding/service/impl/OnboardingAuditServiceImpl.java)。合同业务可从 [合同服务](lawFirm-management-parent/lawFirm-management-web/src/main/java/com/ychs/web/contract/service/impl/ContractServiceImpl.java) 和 [统计页面](LawFirmManagement-web/src/views/contract/ContractStats.vue) 查看。

## 技术栈

| 层次 | 技术与用途 |
| --- | --- |
| 前端 | Vue 3、TypeScript、Vite 6、Element Plus，构建表单、审核列表和管理页面 |
| 路由与数据 | Vue Router 4、Pinia、Axios，管理页面导航、登录状态与接口请求 |
| 后端 | Java 17、Spring Boot 3.1.0、Maven，按公共模块和业务模块组织代码 |
| 身份认证 | Spring Security、JWT、Kaptcha，处理身份认证、令牌和图形验证码 |
| 数据访问 | MySQL、MyBatis-Plus 3.5.3.1、Druid，处理档案、合同与统计查询 |

## 目录导航

- [lawFirm-management-parent](lawFirm-management-parent/) 为 Maven 父工程，包含公共模块 `lawFirm-management-common` 和后端服务 `lawFirm-management-web`。
- [LawFirmManagement-web](LawFirmManagement-web/) 为 Vue 前端。[业务页面](LawFirmManagement-web/src/views/) 按入所、律师、合同等模块划分，[合同模板](LawFirmManagement-web/contract-templates/) 按业务类型存放。

## 本地运行

需要 JDK 17、Maven、MySQL 和 Node.js（建议 22 LTS）。当前源码目录未附建库脚本，启动前需准备匹配的表结构、用户及角色菜单数据。

### 首次配置

将后端服务的 [配置模板](lawFirm-management-parent/lawFirm-management-web/src/main/resources/application-test.yml.example) 复制到同目录并命名为 `application-test.yml`。已有本地配置时请保留原文件。设置以下环境变量，或在本地配置中替换对应占位符。

| 变量 | 用途 |
| --- | --- |
| `DB_URL` | MySQL JDBC 连接地址，包含数据库名 |
| `DB_USERNAME`、`DB_PASSWORD` | 数据库用户名和密码 |
| `JWT_SECRET` | 用于签发和验证令牌的私密随机值 |
| `RESET_PASSWORD` | 管理员执行密码重置时使用的初始密码，请单独设置 |

确保 `web.uploadpath` 和 `web.load-path` 指向同一个可写目录。真实配置和本地数据库代码生成器不会提交到 Git。两个项目同时运行时，请为其中一个后端更换端口并同步修改前端接口地址。

### 启动步骤

1. 在 IDE 中导入 [后端父工程](lawFirm-management-parent/pom.xml)。默认启用 `test` 配置，在后端服务的 `src/main/resources/application-test.yml` 或本地外部配置中设置数据源、JWT 密钥和文件上传目录。请勿提交真实凭据或客户资料。
2. 运行后端启动类 `com.ychs.YchsBaseWebApplication`，默认监听 `8089` 端口。
3. 从项目根目录执行以下命令，启动前端。

```powershell
Set-Location .\LawFirmManagement-web
npm ci
npm run dev
```

访问 [本地前端](http://localhost:8081)。如需修改后端端口，请同步调整 [Axios 配置](LawFirmManagement-web/src/http/index.ts) 中的 `baseURL`。
