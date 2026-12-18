package com.appliances.web;

import com.appliances.data.*;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.json.*;

@org.springframework.stereotype.Controller
public class MessagesApiController {
    private final StoreMapper store;

    public MessagesApiController(StoreMapper store) {
        this.store = store;
    }

    @org.springframework.web.bind.annotation.GetMapping("/api/messages")
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Access.admin(request, response)) return;

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        JSONArray jsonArray = new JSONArray();

        try {

            Rows rs = Rows.of(store.messages());

            while (rs.next()) {
                JSONObject json = new JSONObject();
                json.put("id", rs.getInt("id"));
                json.put("name", rs.getString("name"));
                json.put("email", rs.getString("email"));
                json.put("subject", rs.getString("subject"));
                json.put("message", rs.getString("message"));
                json.put("status", rs.getString("status"));
                json.put("created_at", rs.getTimestamp("created_at").toString());
                jsonArray.put(json);
            }

            // Format for jqGrid
            JSONObject result = new JSONObject();
            result.put("page", 1);
            result.put("total", 1);
            result.put("records", jsonArray.length());
            result.put("rows", jsonArray);

            out.print(result.toString());

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Failed to load messages\"}");
        }
    }

    @org.springframework.web.bind.annotation.PostMapping("/api/messages")
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("mark-read".equals(action)) {
            if (!Access.admin(request, response)) return;
            markAsRead(request, response);
        } else {
            saveMessage(request, response);
        }
    }

    private void markAsRead(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        try {
            int messageId = Integer.parseInt(request.getParameter("id"));

            store.markMessageRead(messageId);

            response.setContentType("application/json");
            response.getWriter().write("{\"success\":true}");

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"Failed to update message\"}");
        }
    }

    private void saveMessage(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        try {
            String name = request.getParameter("name");
            String email = request.getParameter("email");
            String subject = request.getParameter("subject");
            String message = request.getParameter("message");

            store.addMessage(name, email, subject, message);

            response.setContentType("application/json");
            response.getWriter().write("{\"success\":true,\"message\":\"Message sent successfully\"}");

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"Failed to save message\"}");
        }
    }
}
