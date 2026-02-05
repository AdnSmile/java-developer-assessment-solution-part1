package com.vvwxx.portfolio.problem1;

import java.util.ArrayList;
import java.util.List;

public class Category {

    private Integer id;
    private String name;
    private Integer parentId;
    private List<Category>  children;

    public Category(Integer id, String name, Integer parentId) {
        this.id = id;
        this.name = name;
        this.parentId = parentId;
        this.children = new ArrayList<>();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public List<Category> getChildren() {
        return children;
    }

    public void setChildren(List<Category> children) {
        this.children = children;
    }

    public void addChild(Category child) {
        this.children.add(child);
    }

    public String toTreeString(int level) {
        StringBuilder sb = new StringBuilder();
        String indent = "  ".repeat(level);
        sb.append(indent).append("- ").append(name).append(" (ID: ").append(id).append(")\n");
        for (Category child : children) {
            sb.append(child.toTreeString(level + 1));
        }
        return sb.toString();
    }

}
