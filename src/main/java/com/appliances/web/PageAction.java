package com.appliances.web;

import com.appliances.data.StoreMapper;
import org.apache.struts2.ServletActionContext;

public class PageAction {
    protected final StoreMapper mapper;
    public PageAction(StoreMapper mapper) { this.mapper = mapper; }
    public String execute() throws Exception {
        ServletActionContext.getRequest().setAttribute("storeMapper", mapper);
        return "success";
    }
}