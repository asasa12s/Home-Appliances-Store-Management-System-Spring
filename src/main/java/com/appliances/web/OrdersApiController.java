package com.appliances.web;

import com.appliances.data.*;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.json.*;

@org.springframework.stereotype.Controller
public class OrdersApiController {
    private final StoreMapper store;

    public OrdersApiController(StoreMapper store) {
        this.store = store;
    }

    @org.springframework.web.bind.annotation.GetMapping("/api/orders")
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Access.admin(request, response)) return;

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        JSONArray jsonArray = new JSONArray();

        try {

            Rows rs = Rows.of(store.ordersById());

            while (rs.next()) {
                JSONObject json = new JSONObject();
                json.put("id", rs.getInt("id"));
                json.put("username", rs.getString("username"));
                json.put("total_amount", rs.getDouble("total_amount"));
                json.put("status", rs.getString("status"));
                json.put("order_date", rs.getTimestamp("order_date").toString());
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
            out.print("{\"error\":\"Failed to load orders\"}");
        }
    }

    @org.springframework.web.bind.annotation.PostMapping("/api/orders")
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Access.admin(request, response)) return;

        String action = request.getParameter("action");

        if ("update-status".equals(action)) {
            updateOrderStatus(request, response);
        }
    }

    private void updateOrderStatus(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        try {
            int orderId = Integer.parseInt(request.getParameter("id"));
            String status = request.getParameter("status");

            store.updateStatus(status, orderId);

            response.setContentType("application/json");
            response.getWriter().write("{\"success\":true}");

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"Failed to update order status\"}");
        }
    }
}
