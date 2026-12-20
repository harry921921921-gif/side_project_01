package fitness_tracker.util;

import java.util.Locale;

// Email 統一格式：去掉前後空白、全部轉小寫。
// 信箱在現實中幾乎都不分大小寫（Test@Gmail.com 跟 test@gmail.com 收到的是同一個信箱），
// 如果存進資料庫時不統一，同一個人就能用不同大小寫註冊出兩個帳號，登入時打錯大小寫也會被當成「沒有這個帳號」。
// 註冊、登入、忘記密碼都要經過這裡，才不會有地方漏掉
public final class EmailNormalizer {

    private EmailNormalizer() {}

    public static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
