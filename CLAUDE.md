# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

上海中考志愿填报辅助系统 - A system to help Shanghai middle school students with high school admission counseling based on historical enrollment data.

**Tech Stack:**
- Frontend: React
- Backend: Spring Boot
- Database: MySQL

## Architecture

### Core Business Logic - 上海中考录取规则

上海中考录取分为**三个批次**，按顺序进行：

1. **名额分配到区（第一批次）**
   - 高中学校在上海各区县投放名额
   - 同一学校的不同区录取分数可能不同
   - 考生在本区内按分数竞争

2. **名额分配到校（第二批次）**
   - 高中将名额直接投放到某个初中
   - 在该初中内按分数由高到低录取
   - 只能填本校有的高中名额

3. **平行志愿（第三批次）**
   - 最后一批次，在区内按分数由高到低录取
   - 考生可填多个平行志愿

**核心原则：按区录取**，同区学生相互竞争。

### High-Level Architecture

```
┌─────────────┐     ┌─────────────────┐     ┌─────────────┐
│   React     │────▶│   Spring Boot   │────▶│    MySQL    │
│   Frontend  │◀────│    REST API     │◀────│   Database  │
└─────────────┘     └─────────────────┘     └─────────────┘
```

### Backend Structure (src/main/java/com/scoreline)

```
├── controller/          # REST API Controllers
├── service/              # Business Logic
├── repository/           # Data Access
├── entity/               # JPA Entities
├── dto/                  # Data Transfer Objects
└── config/               # Configuration
```

### Frontend Structure (src/)

```
├── components/          # React Components
├── pages/               # Page Components
├── services/            # API Services
├── hooks/               # Custom Hooks
└── types/               # TypeScript Types
```

## Database Schema

### 核心表结构

- **admission_score** - 唯一的数据表

| 字段 | 说明 |
|------|------|
| id | 主键 |
| school_name | 学校名称 |
| district_name | 区名称 |
| batch_type | 批次：`名额分配到区`、`名额分配到校`、`平行志愿` |
| year | 年份 |
| score | 录取分数 |

## Commands

### Backend (Spring Boot)

```bash
# 启动后端服务
./mvnw spring-boot:run

# 运行测试
./mvnw test

# 运行单个测试类
./mvnw test -Dtest=SchoolServiceTest

# 构建
./mvnw clean package

# Maven wrapper (如果mvnw不可执行)
chmod +x mvnw && ./mvnw spring-boot:run
```

### Frontend (React)

```bash
# 安装依赖
npm install

# 开发模式启动
npm run dev

# 构建生产版本
npm run build

# 运行测试
npm test

# 运行单个测试文件
npm test -- --testPathPattern=SchoolQuery.test.tsx

# ESLint检查
npm run lint
```

## Query Logic (Core Feature)

### 根据分数查询可录取学校

```
输入: 考生区ID + 考生分数
输出: 该分数可录取的学校列表（按批次分组）

逻辑:
1. 名额分配到区: 查询考生所在区的学校，分数>=录取线
2. 名额分配到校: 查询考生初中对应的学校名额
3. 平行志愿: 查询区内学校，按分数匹配
```

### 分数转换说明

中考录取看的是**区排名**而非绝对分数，每年题目难度不同，录取线会有浮动。
系统按**3年历史数据**加权计算可录取学校。

## API Endpoints

### 核心接口

- `GET /api/schools` - 获取学校列表
- `GET /api/schools/{id}/scores` - 获取学校历年录取分数
- `GET /api/scores/query` - 根据区+分数查询可录取学校
- `GET /api/districts` - 获取区县列表
- `GET /api/schools` - 获取学校列表
- `GET /api/schools/{name}/scores` - 获取学校历年分数线
- `POST /api/schools/query` - 根据区+分数查询可录取学校
- `GET /api/quotas/district/{districtId}` - 获取区名额分配
- `GET /api/quotas/school/{juniorHighId}` - 获取校名额分配

## Development Notes

- 后端API统一返回 `Result<T>` 包装格式
- 前端使用 TypeScript，注意类型定义
- 中考数据敏感性：确保考生信息安全
- 区排名计算需要考虑同分情况处理
