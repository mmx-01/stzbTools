# stzbToolsJava - 率土之滨游戏辅助工具 Java 版本

## 项目简介

本项目是基于 Go 版本 stzbHelper 移植的 Java 版本，主要功能包括：

- 网络数据包捕获（Npcap）
- 同盟战报解析
- 详细战斗数据解析
- 主公簿数据解析
- 任务管理（攻城考勤）
- 队伍查询和胜率统计
- 武勋统计

## 技术栈

- Java 17
- Spring Boot 3.2.0
- MySQL 8 (JPA + Hibernate)
- pcap4j (网络数据包捕获)
- Gson (JSON 解析)

## 环境要求

### 1. JDK 17

确保安装了 JDK 17 或更高版本：

```bash
java -version
```

### 2. Npcap 安装

本项目使用 pcap4j 进行网络数据包捕获，需要安装 Npcap：

1. 下载地址：https://nmap.org/npcap/dist/npcap-1.77.exe
2. 安装时请勾选 "Install Npcap in WinPcap API-compatible Mode"

### 3. Maven

确保安装了 Maven：

```bash
mvn -version
```

### 4. MySQL 8 安装

本项目使用 MySQL 8 作为数据库，需要提前安装并配置：

1. 下载地址：https://dev.mysql.com/downloads/mysql/
2. 安装完成后创建数据库：

```sql
CREATE DATABASE stzb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. 默认数据库配置：
   - 数据库名：`stzb`
   - 用户名：`root`
   - 密码：`password`
   - 端口：`3306`

如果需要修改数据库配置，请编辑 `src/main/resources/application.yml` 文件。

## 快速开始

### 编译项目

```bash
cd D:\lee\project\stzbToolsJava
mvn clean package -DskipTests
```

### 运行项目

```bash
java -jar target/stzb-tools-java-1.0.0.jar
```

或使用 Maven 直接运行：

```bash
mvn spring-boot:run
```

### 访问服务

服务启动后，默认监听端口为 8080，可以通过以下地址访问：

```
http://localhost:8080
```

## API 接口列表

### 同盟成员相关

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/teamUser` | GET | 获取同盟成员列表 |
| `/api/teamGroup` | GET | 获取所有分组名称 |

#### GET /api/teamUser

参数：
- `group` (可选) - 分组名称，不传则返回所有成员

响应示例：
```json
{
  "code": 200,
  "msg": "ok",
  "data": [
    {
      "id": 1,
      "name": "玩家名",
      "contributeTotal": 1000,
      "contributeWeek": 100,
      "pos": 1000,
      "power": 50000,
      "wu": 100,
      "group": "主力组",
      "joinTime": 1234567890
    }
  ]
}
```

### 任务管理相关

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/task` | POST | 创建攻城任务 |
| `/api/task` | GET | 获取任务列表 |
| `/api/task/{id}` | GET | 获取任务详情 |
| `/api/task/{id}` | DELETE | 删除任务 |
| `/api/task/report/delete` | POST | 清理任务战报 |

#### POST /api/task

请求体：
```json
{
  "name": "攻城任务1",
  "time": 1234567890,
  "target": ["主力组", "拆迁组"],
  "pos": ["1", "1000"]
}
```

响应示例：
```json
{
  "code": 200,
  "msg": "创建任务成功",
  "data": {
    "id": 1,
    "name": "攻城任务1",
    "status": 0,
    "targetUserNum": 10,
    "completeUserNum": 0
  }
}
```

### 战报相关

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/report/enable` | POST | 开启战报获取 |
| `/api/report/disable` | POST | 停止战报获取 |
| `/api/report/count` | GET | 获取任务战报数量 |
| `/api/report/statistics` | POST | 统计考勤 |

#### POST /api/report/enable

请求体：
```json
{
  "pos": 11000
}
```

### 详细战报相关

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/battleReport/enable` | POST | 开启详细战报获取 |
| `/api/battleReport/disable` | POST | 关闭详细战报获取 |

### 主公簿相关

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/bookData/enable` | POST | 开启主公簿推送 |
| `/api/bookData/disable` | POST | 关闭主公簿推送 |

### 队伍查询相关

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/playerTeam` | GET | 查询玩家队伍 |
| `/api/teamWinRate` | GET | 查询队伍胜率统计 |

#### GET /api/playerTeam

参数：
- `name` (可选) - 玩家名模糊查询
- `uname` (可选) - 同盟名模糊查询
- `idu` (可选) - 队伍ID模糊查询
- `page` (默认1) - 页码
- `pageSize` (默认50) - 每页数量

响应示例：
```json
{
  "code": 200,
  "msg": "ok",
  "data": {
    "list": [...],
    "total": 100,
    "page": 1,
    "pageSize": 50
  }
}
```

#### GET /api/teamWinRate

参数：
- `name` (可选) - 玩家名模糊查询
- `uname` (可选) - 同盟名模糊查询
- `idu` (可选) - 队伍ID模糊查询
- `page` (默认1) - 页码
- `pageSize` (默认50) - 每页数量
- `minLevel` (默认15) - 最低武将等级
- `minHp` (默认10000) - 最低兵力

### 统计相关

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/groupWu` | GET | 获取分组武勋统计 |

#### GET /api/groupWu

响应示例：
```json
{
  "code": 200,
  "msg": "ok",
  "data": [
    {
      "group": "主力组",
      "member_count": 10,
      "total_wu": 1000,
      "average_wu": 100,
      "zero_wu_count": 0
    }
  ]
}
```

### 系统相关

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/dbList` | GET | 获取数据库文件列表 |
| `/api/logs` | GET | 获取日志列表 |
| `/api/version` | GET | 获取版本号 |

## 数据包捕获说明

### 工作原理

1. 程序启动后自动扫描所有网络接口
2. 监听端口 8001 的 TCP 数据包（游戏数据端口）
3. 解析协议号：
   - **103** - 同盟成员信息
   - **92** - 战报数据（根据配置解析为考勤战报或详细战报）
   - **3686** - 主公簿数据（用于自动绑定游戏连接）

### 数据解析流程

1. 接收 TCP 数据包
2. 解析数据包头部（大小 + 协议号 + 数据类型）
3. 根据数据类型进行解密/解压：
   - **类型 3** - Zlib 解压
   - **类型 5** - XOR 152 解密
4. 根据协议号调用对应的解析方法
5. 保存解析结果到 SQLite 数据库

## 数据库结构

### team_user 表 - 同盟成员

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 成员ID |
| name | TEXT | 成员名称 |
| contribute_total | INTEGER | 总贡献 |
| contribute_week | INTEGER | 本周贡献 |
| pos | INTEGER | 坐标 |
| power | INTEGER | 势力值 |
| wu | INTEGER | 武勋 |
| group | TEXT | 分组 |
| join_time | INTEGER | 加入时间 |

### task 表 - 任务

| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 任务ID |
| status | INTEGER | 状态（0进行中，1已完成） |
| name | TEXT | 任务名称 |
| time | INTEGER | 创建时间 |
| pos | INTEGER | 目标坐标 |
| target | TEXT | 目标分组（JSON数组） |
| target_user_num | INTEGER | 目标人数 |
| complete_user_num | INTEGER | 完成人数 |
| user_list | TEXT | 用户列表（JSON） |

### report 表 - 战报

保存考勤战报数据，字段较多，主要关键字段：
- battle_id - 战斗ID
- wid - 战斗地点坐标
- attack_name - 进攻方名称
- garrison - 是否防守（0主力，1拆迁）
- attack_base_heroid - 进攻方大营武将ID

### battle_report 表 - 详细战报

保存详细战斗数据，包含：
- 进攻方/防守方武将信息（ID、等级、红度）
- 兵力数据
- 技能信息
- 战斗结果

## 注意事项

1. **Npcap 权限问题**：Windows 系统下可能需要以管理员身份运行程序
2. **端口冲突**：确保 8080 端口未被占用
3. **数据库文件**：数据库文件保存在程序运行目录下，以 `.db` 结尾
4. **游戏连接**：首次使用需要进入游戏并打开主公簿以激活软件

## 项目结构

```
stzbToolsJava/
├── src/main/java/com/stzb/helper/
│   ├── StzbToolsApplication.java    # 启动类
│   ├── controller/                  # REST API 控制层
│   ├── service/                     # 业务逻辑层
│   ├── model/                       # 数据库模型
│   ├── npcap/                       # Npcap 数据包捕获
│   ├── parse/                       # 数据解析
│   ├── config/                      # 配置类
│   └── global/                      # 全局变量和工具类
├── src/main/resources/
│   └── application.yml              # 应用配置
└── pom.xml                          # Maven 依赖
```

## 与 Go 版本的差异

1. 使用 Spring Boot + JPA 替代 Wails + GORM
2. 使用 pcap4j 替代 gopacket
3. 提供标准 REST API 接口
4. 移除了前端 UI（可单独部署）

## 许可证

MIT License