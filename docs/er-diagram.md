# ER図（データベース設計）

## 1. データベースで管理する情報

このアプリでは、以下の情報を管理する。

- スタッフ情報
- シフト希望
- 確定シフト
- シフト交代募集
- シフト交代への反応
- 店舗ルール

## 2. テーブル同士の関係

```mermaid
erDiagram
    STAFF ||--o{ SHIFT_REQUEST : submits
    STAFF ||--o{ SHIFT : works
    STAFF ||--o{ SHIFT_SWAP : posts
    SHIFT ||--o{ SHIFT_SWAP : has
    SHIFT_SWAP ||--o{ SHIFT_SWAP_RESPONSE : receives
    STAFF ||--o{ SHIFT_SWAP_RESPONSE : responds
    STAFF ||--o{ STORE_RULE : manages
```

## 3. 設計方針

- スタッフIDをログイン時の識別子として使用する。
- スタッフ情報とシフト情報は別々に管理する。
- シフト希望と確定シフトは別々に管理する。
- シフト交代の反応だけでは確定シフトを変更しない。
- 管理者が正式に変更した内容を確定シフトに反映する。