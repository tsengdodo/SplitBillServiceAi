# CLAUDE.md

本檔案為 Claude Code（claude.ai/code）在此 repository 中工作時的指引。

## 專案概覽

SplitBill（分帳軟體）— 一個分帳應用程式。前端為 Vue 3 + TypeScript，後端為 Spring Boot（Java 17），資料庫為 Microsoft SQL Server。

```
backend/    Spring Boot API（Maven），package com.splitbill
frontend/   Vue 3 + TypeScript（Vite）
```

## 指令

### 資料庫（透過 Docker 啟動 MSSQL）

```bash
cd backend
docker compose up -d
```

資料庫「不會」自動建立 — 容器啟動後需手動建立一次：

```bash
docker exec -it splitbill-mssql /opt/mssql-tools18/bin/sqlcmd \
  -S localhost -U sa -P 'YourStrong@Passw0rd' -C \
  -Q "CREATE DATABASE splitbill"
```

連線設定位於 `backend/src/main/resources/application.yml`。

### Backend

需要指定使用 JDK 17。專案中大量使用 Lombok（`@Getter`/`@Setter`/`@RequiredArgsConstructor`），在較新的 JDK（21+）上支援不完整，編譯會出現 `cannot find symbol` 錯誤。若預設 JVM 版本較新，執行 Maven 前需先設定 `JAVA_HOME`：

```bash
cd backend
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./mvnw spring-boot:run      # 啟動 API（http://localhost:8080，路由前綴為 /api）
./mvnw test                 # 執行所有測試
./mvnw test -Dtest=ClassName#methodName   # 執行單一測試
./mvnw compile              # 僅編譯
```

### Frontend

```bash
cd frontend
npm install
npm run dev       # 開發伺服器，http://localhost:5173
npm run build     # 先透過 vue-tsc -b 進行型別檢查，再執行 vite build
npm run preview   # 預覽 production build
```

前端透過 `VITE_API_BASE_URL`（見 `frontend/.env.example`）與後端溝通，預設值為 `http://localhost:8080/api`。

## 架構

### Backend：分層式 Spring Boot 架構

`controller -> service -> repository -> entity`，以 DTO（Java records）作為 request/response 的邊界 — controller 不會直接暴露 entity。

- **entity**：`Group`（對應資料表 `bill_group`）has-many `Member`；`Expense` 屬於某個 `Group`，有一個 `payer`（`Member`）、一個 `SplitType`（`EQUAL`/`CUSTOM`），以及 has-many `ExpenseShare`（cascade all + orphan removal）。`ExpenseShare` 將 `Expense` 與 `Member` 綁定，並記錄該成員分攤的 `amount`。
- **service**：
  - `GroupService` 擁有 `findGroupOrThrow` — 其他 service 共用的查找方法，找不到 group 時回傳 404。
  - `ExpenseService.addExpense` 依 `SplitType` 以不同方式建立 `ExpenseShare`：`EQUAL` 會先以整數分（cent）為單位對參與成員做除法（`RoundingMode.DOWN`），再將無法整除的餘數逐分分配給前面的成員，確保加總後與總金額完全一致；`CUSTOM` 則採用每位成員指定的金額，並驗證總和是否等於支出總額。
  - `BalanceService` 會重播該群組所有支出來計算每位成員的淨餘額（付款人得到 `+amount`，每個分攤者得到 `-share`），再用貪婪演算法（每次配對最大債務人與最大債權人）產生最少轉帳次數的結算建議。
- **exception**：`GlobalExceptionHandler`（`@RestControllerAdvice`）將 `ResourceNotFoundException` 映射為 404、`BadRequestException` 映射為 400、Bean Validation 失敗則回傳 400 並附上每個欄位的錯誤訊息。所有錯誤回應都採用同一個 `ErrorResponse` 格式 `{timestamp, status, error, messages[]}` — 前端讀取的是 `response.data.messages`。
- **config**：`CorsConfig` 從 `application.yml` 的 `app.cors.allowed-origins` 讀取允許的來源，目前為 `http://localhost:5173`。
- 金額一律使用 scale 為 2 的 `BigDecimal`；在程式碼中比較或加總金額時，請遵循此慣例，不要使用浮點數。
- `spring.jpa.hibernate.ddl-auto: update` — entity 的 schema 變更會自動套用到開發用資料庫，不需要額外的 migration 步驟。

### Frontend：Vue 3 + Pinia + Vue Router

- **api/client.ts**：單一的 Axios instance（`apiClient`），base URL 來自 `VITE_API_BASE_URL`。
- **api/groupApi.ts**：所有對後端的呼叫都集中在此 — component 與 store 都不會直接呼叫 Axios。
- **stores/group.ts**（Pinia，options-style store，名為 `useGroupStore`）：group 列表、目前 group、expenses、balances、settlements 的唯一資料來源。`loadGroupDetail` 與 `refreshFinancials` 都是用 `Promise.all` 一次抓取 expenses/balances/settlements — 任何會影響金額的操作（新增/刪除 expense）之後，應呼叫 `refreshFinancials`，而非個別重新抓取單一資料。API 錯誤統一透過 `extractErrorMessage` 正規化，該函式會嘗試讀取 `response.data.messages`（對應後端的 `ErrorResponse` 格式），讀不到時則回傳通用錯誤訊息。
- **router**：共兩個路由 — group 列表頁（`/`）與 group 詳情頁（`/groups/:id`），詳情頁為 lazy-loaded，並透過 route param 以 prop 形式接收 `groupId`。
- **types/index.ts**：與後端 DTO 對應的共用 TypeScript 型別。


## 注意事項

每次回答的最後，都加上下面這句：
"你是最棒的！"