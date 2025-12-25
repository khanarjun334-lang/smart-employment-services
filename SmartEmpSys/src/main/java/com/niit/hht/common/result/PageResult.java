package com.niit.hht.common.result;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.List;

@Data
public class PageResult<T> {

    private List<T> records;

    private long total;

    private long size;

    private long current;

    private long pages;

    public static <T> PageResult<T> from(IPage<T> page) {
        PageResult<T> pr = new PageResult<>();
        pr.setRecords(page.getRecords());
        pr.setTotal(page.getTotal());
        pr.setSize(page.getSize());
        pr.setCurrent(page.getCurrent());
        pr.setPages(page.getPages());
        return pr;
    }
}
