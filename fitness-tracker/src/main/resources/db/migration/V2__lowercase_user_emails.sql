-- 把既有帳號的 email 統一轉成小寫（程式從這版開始註冊/登入都會先轉小寫再查）。
-- 如果剛好有兩個帳號只差在大小寫（例如 Test@x.com 跟 test@x.com），轉成小寫會撞到 UNIQUE 限制，
-- 所以這種「撞名」的帳號先保留原樣不動，由程式那邊的備援查詢（用原本輸入的大小寫再查一次）讓它們還是登得進去
UPDATE users u
JOIN (
    SELECT LOWER(email) AS lower_email
    FROM users
    GROUP BY LOWER(email)
    HAVING COUNT(*) = 1
) unique_lower ON LOWER(u.email) = unique_lower.lower_email
SET u.email = LOWER(u.email)
WHERE u.email <> LOWER(u.email);
