package com.ruoyi.common.pojo;


import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;

/**
 * 日期工具类
 */
public class DateUtils {

    /**
     * 获取当前年季度（格式：YYYYQn）
     * 季度划分规则：
     * Q1: 1-3月
     * Q2: 4-6月
     * Q3: 7-9月
     * Q4: 10-12月
     */
    public static String getCurrentYearQuarter() {
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        Month month = now.getMonth();

        int quarter = (month.getValue() - 1) / 3 + 1;
        return year + "Q" + quarter;
    }

    /**
     * 验证是否在可评分时间段（下一季度前3个工作日）
     */
    public static boolean isValidAssessTime() {
        LocalDate now = LocalDate.now();

        // 获取下一季度第一天（假设当前季度为Qn，则下一季度为Qn+1）
        LocalDate nextQuarterStart = now.withMonth((now.getMonth().firstMonthOfQuarter().getValue() + 2))
                .plusMonths(1)
                .withDayOfMonth(1);

        // 计算时间窗口：下一季度首月前3个工作日（示例逻辑，需根据实际工作日历调整）
        return now.isAfter(nextQuarterStart.minusDays(1)) &&
                now.isBefore(nextQuarterStart.plusDays(3));
    }

    /**
     * 格式化日期（示例方法）
     */
    public static String formatDate(LocalDate date, String pattern) {
        return date.format(DateTimeFormatter.ofPattern(pattern));
    }
}