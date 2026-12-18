package com.appliances.web;

import com.appliances.data.*;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.json.*;

@org.springframework.stereotype.Controller
public class UsersApiController {
    private final StoreMapper store;

    public UsersApiController(StoreMapper store) {
        this.store = store;
    }

    @org.springframework.web.bind.annotation.GetMapping("/api/users")
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Access.admin(request, response)) return;

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        JSONArray jsonArray = new JSONArray();

        try {

            Rows rs = Rows.of(store.userDirectory());

            while (rs.next()) {
                JSONObject json = new JSONObject();
                json.put("id", rs.getInt("id"));
                json.put("username", rs.getString("username"));
                json.put("email", rs.getString("email"));
                json.put("full_name", rs.getString("full_name"));
                json.put("role", rs.getString("role"));
                json.put("phone", rs.getString("phone"));
                json.put("address", rs.getString("address"));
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
            out.print("{\"error\":\"Failed to load users\"}");
        }
    }
}
