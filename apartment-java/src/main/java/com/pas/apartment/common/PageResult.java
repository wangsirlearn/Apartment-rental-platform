package com.pas.apartment.common;

import java.io.Serializable;
import java.util.List;

/**
 * 自定义的分页结果包装类 ，用来统一分页接口的返回格式
 * 
 * 不直接返回 MyBatis-Plus 的 IPage，因为 MyBatis-Plus 的 IPage 是一个内部类，不能直接返回给前端
 * 所以，我们自定义一个 PageResult 类，用来包装 MyBatis-Plus 的 IPage，再返回给前端
 */
public class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<T> records;
    private long total;
    private long page;
    private long pageSize;

    public PageResult() {
    }

    public PageResult(List<T> records, long total, long page, long pageSize) {
        this.records = records;
        this.total = total;
        this.page = page;
        this.pageSize = pageSize;
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getPage() {
        return page;
    }

    public void setPage(long page) {
        this.page = page;
    }

    public long getPageSize() {
        return pageSize;
    }

    public void setPageSize(long pageSize) {
        this.pageSize = pageSize;
    }
}