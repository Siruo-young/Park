package com.ymkj.property.entity.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

/**
 * @author zhengyue
 * @data 2019-03-04 15:26
 */
@Data
@AllArgsConstructor
public class Pagination {

    /**
     *
     */
    private static final Integer defaultPageSize = 10;

    /**
     * 默认页码
     */
    private static final Integer defaultCurrent = 1;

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
        if (pageSize == null || pageSize < 1) {
            this.pageSize = defaultPageSize;
        } else {
            this.pageSize = pageSize;
        }
        if (current == null || current < 1) {
            this.current = defaultCurrent;
        } else {
            this.current = current;
        }
    }

    public Pagination(Integer pageSize, Integer current, @NonNull Integer defaultPageSize) {
        if (pageSize == null || pageSize < 1) {
            this.pageSize = defaultPageSize;
        } else {
            this.pageSize = pageSize;
        }
        if (current == null || current < 1) {
            this.current = defaultCurrent;
        } else {
            this.current = current;
        }
    }
}
