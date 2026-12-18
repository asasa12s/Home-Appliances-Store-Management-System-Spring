package com.appliances.web;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.struts2.config.ConfigurationManager;
import org.apache.struts2.dispatcher.mapper.*;

/** Keep the existing public JSP addresses distinct from form targets such as /cart. */
public final class StoreActionMapper extends DefaultActionMapper {
    @Override
    public ActionMapping getMapping(HttpServletRequest request, ConfigurationManager config) {
        String path = request.getServletPath();
        if (path.matches("/[a-zA-Z0-9-]+\\.jsp")) {
            ActionMapping mapping = new ActionMapping();
            mapping.setNamespace("/");
            String view = path.substring(1, path.length() - 4);
            mapping.setName("admin".equals(view) && "POST".equals(request.getMethod()) ? "admin" : view + "-view");
            return mapping;
        }
        return super.getMapping(request, config);
    }
}