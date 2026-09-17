# 分帳軟體 SplitBill

前端 Vue 3 + TypeScript，後端 Java + Spring Boot，資料庫 Microsoft SQL Server。

## 功能（MVP）

- 建立群組並新增成員
- 新增支出（平均分攤 / 自訂金額分攤）
- 查看每人餘額（應收 / 應付）
- 自動計算最少轉帳次數的結算建議

## 專案結構

```
backend/    Spring Boot API (Maven)
frontend/   Vue 3 + TypeScript (Vite)
```

## 啟動資料庫（MSSQL）

若本機沒有 MSSQL，可用 Docker 啟動：

```bash
cd backend
docker compose up -d
```

接著建立資料庫（SQL Server 不會自動建立 database）：

```bash
docker exec -it splitbill-mssql /opt/mssql-tools18/bin/sqlcmd \
  -S localhost -U sa -P 'YourStrong@Passw0rd' -C \
  -Q "CREATE DATABASE splitbill"
```

連線資訊在 `backend/src/main/resources/application.yml`，可依需求修改帳密。

## 啟動後端

需要 **JDK 17**（專案已附上 Maven Wrapper，不需自行安裝 Maven）。

> 注意：若本機預設 Java 版本較新（例如 JDK 21+），Lombok 目前尚未完全支援，編譯會出現
> `cannot find symbol`（找不到 getter/setter）之類的錯誤。請改用 JDK 17，例如：
>
> ```bash
> /usr/libexec/java_home -V   # 列出本機已安裝的 JDK
> export JAVA_HOME=$(/usr/libexec/java_home -v 17)
> ```

```bash
cd backend
./mvnw spring-boot:run
```

API 預設跑在 `http://localhost:8080`，路由前綴為 `/api`。

## 啟動前端

```bash
cd frontend
npm install
npm run dev
```

前端預設跑在 `http://localhost:5173`，並透過 `VITE_API_BASE_URL`（見 `.env.example`）連到後端。

## 主要 API

| Method | Path                              | 說明             |
|--------|-----------------------------------|------------------|
| POST   | /api/groups                       | 建立群組         |
| GET    | /api/groups                       | 群組列表         |
| GET    | /api/groups/{id}                  | 群組詳情         |
| POST   | /api/groups/{id}/members          | 新增成員         |
| POST   | /api/groups/{id}/expenses         | 新增支出         |
| GET    | /api/groups/{id}/expenses         | 支出列表         |
| DELETE | /api/groups/{id}/expenses/{eid}   | 刪除支出         |
| GET    | /api/groups/{id}/balances         | 每人餘額         |
| GET    | /api/groups/{id}/settlements      | 結算建議         |
