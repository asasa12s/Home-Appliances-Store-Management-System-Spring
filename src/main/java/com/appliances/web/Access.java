package com.appliances.web;

import jakarta.servlet.http.*;
import java.io.IOException;

final class Access {
    static boolean admin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && "admin".equals(session.getAttribute("role"))) return true;
        response.sendError(403);
        return false;
    }
}