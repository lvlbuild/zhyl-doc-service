package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.util.List;

/**
 * 分页结果VO
 * 用于返回分页数据
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> {
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 当前页码
     */
    private Integer pageNum;
    
    /**
     * 每页数量
     */
    private Integer pageSize;
    
    /**
     * 总页数
     */
    private Integer pages;
    
    /**
     * 数据列表
     */
    private List<T> list;
    
    /**
     * 构造方法
     */
    public PageResult() {
    }
    
    /**
     * 构造方法
     * @param total 总记录数
     * @param pageNum 当前页码
     * @param pageSize 每页数量
     * @param list 数据列表
     */
    public PageResult(Long total, Integer pageNum, Integer pageSize, List<T> list) {
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.list = list;
        // 计算总页数
        this.pages = (int) ((total + pageSize - 1) / pageSize);
    }
}