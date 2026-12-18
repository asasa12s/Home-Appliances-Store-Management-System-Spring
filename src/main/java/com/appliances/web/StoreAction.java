package com.appliances.web;

import com.appliances.data.StoreMapper;
import jakarta.servlet.http.*;
import org.apache.struts2.ServletActionContext;

public abstract class StoreAction extends PageAction {
    protected StoreAction(StoreMapper mapper) { super(mapper); }
    @Override
    public String execute() throws Exception {
        super.execute();
        HttpServletRequest request = ServletActionContext.getRequest();
        HttpServletResponse response = ServletActionContext.getResponse();
        switch (request.getMethod()) {
            case "GET", "HEAD" -> doGet(request, response);
            case "POST" -> doPost(request, response);
            default -> response.sendError(405);
        }
        return null;
    }
    public abstract void doGet(HttpServletRequest request, HttpServletResponse response) throws Exception;
    public abstract void doPost(HttpServletRequest request, HttpServletResponse response) throws Exception;
}