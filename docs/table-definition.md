# テーブル定義書

## 1. STAFF（スタッフ情報）

| カラム名 | データ型 | 内容 |
|---|---|---|
| staff_id | VARCHAR(10) | スタッフID（主キー） |
| password | VARCHAR(255) | パスワードのハッシュ値 |
| staff_name | VARCHAR(50) | スタッフ名 |
| hourly_wage | INT | 時給 |
| role | VARCHAR(10) | 権限（ADMIN / STAFF） |
| is_active | BOOLEAN | 利用中かどうか |

## 2. SHIFT_REQUEST（シフト希望）

| カラム名 | データ型 | 内容 |
|---|---|---|
| request_id | INT | 希望ID（主キー） |
| staff_id | VARCHAR(10) | スタッフID（外部キー） |
| work_date | DATE | 希望日 |
| start_time | TIME | 希望開始時刻 |
| end_time | TIME | 希望終了時刻 |
| comment | VARCHAR(255) | 備考 |
| is_reviewed | BOOLEAN | 管理者の確認済み状態 |

## 3. SHIFT（確定シフト）

| カラム名 | データ型 | 内容 |
|---|---|---|
| shift_id | INT | シフトID（主キー） |
| staff_id | VARCHAR(10) | スタッフID（外部キー） |
| work_date | DATE | 勤務日 |
| start_time | TIME | 開始時刻 |
| end_time | TIME | 終了時刻 |

## 4. SHIFT_SWAP（シフト交代募集）

| カラム名 | データ型 | 内容 |
|---|---|---|
| swap_id | INT | 募集ID（主キー） |
| shift_id | INT | 対象シフトID（外部キー） |
| staff_id | VARCHAR(10) | 募集したスタッフID |
| message | VARCHAR(255) | 募集内容 |
| status | VARCHAR(20) | 募集状態 |

## 5. SHIFT_SWAP_RESPONSE（シフト交代への反応）

| カラム名 | データ型 | 内容 |
|---|---|---|
| response_id | INT | 反応ID（主キー） |
| swap_id | INT | 募集ID（外部キー） |
| staff_id | VARCHAR(10) | 反応したスタッフID |
| created_at | TIMESTAMP | 反応日時 |

## 6. STORE_RULE（店舗ルール）

| カラム名 | データ型 | 内容 |
|---|---|---|
| rule_id | INT | ルールID（主キー） |
| rule_title | VARCHAR(100) | ルール名 |
| rule_content | TEXT | ルール内容 |
| updated_at | TIMESTAMP | 更新日時 |
| updated_by | VARCHAR(10) | 更新した管理者ID |