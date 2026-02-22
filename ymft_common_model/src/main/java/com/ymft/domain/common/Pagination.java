package com.ymft.domain.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhengyue
 * @data 2019-03-04 15:26
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pagination {

    /**
     * 总条数
     */
    private Long total;

    /**
     * 一页多少条
     */
    private Integer pageSize;

    /**
     * 第几页
     */
    private Integer current;

    public Pagination(Integer pageSize, Integer current) {
        this.pageSize = pageSize;
        this.current = current;
    }
}
