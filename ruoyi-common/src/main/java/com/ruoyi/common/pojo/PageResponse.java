package com.ruoyi.common.pojo;

import java.util.List;

public class PageResponse<T> {
    private List<T> rows;
    private long total;

    // Getter 和 Setter 方法
    public List<T> getRows() {
        return rows;
    }

    public void setRows(List<T> rows) {
        this.rows = rows;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }
}