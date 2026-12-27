package com.blog.vo;

import com.blog.entity.Blog;
import java.util.List;

public class PageResult {
    private final List<Blog> blogs;
    private final int total;
    private final int page;
    private final int totalPages;

    public PageResult(List<Blog> blogs, int total, int page, int totalPages) {
        this.blogs = blogs;
        this.total = total;
        this.page = page;
        this.totalPages = totalPages;
    }

    public List<Blog> getBlogs() { return blogs; }
    public int getTotal() { return total; }
    public int getPage() { return page; }
    public int getTotalPages() { return totalPages; }
}
