package com.ymft.face_server.entity.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {
    private Pagination pagination;
    private List<T> list;
}
