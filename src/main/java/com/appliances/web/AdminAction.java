package com.appliances.web;

import com.appliances.data.*;

import java.io.IOException;
import java.util.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

public class AdminAction extends StoreAction {
    private final StoreMapper store;

    public AdminAction(StoreMapper store) {
        super(store);
        this.store = store;
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        request.getRequestDispatcher("/admin.jsp").forward(request, response);
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");

        try {
            if ("add-product".equals(action)) {
                addProduct(request, response);
            } else if ("update-product".equals(action)) {
                updateProduct(request, response);
            } else if ("delete-product".equals(action)) {
                deleteProduct(request, response);
            } else if ("update-order-status".equals(action)) {
                updateOrderStatus(request, response);
            } else if ("delete-user".equals(action)) {
                deleteUser(request, response);
            } else if ("update-user".equals(action)) {
                updateUser(request, response);
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin.jsp?error=" + e.getMessage());
        }
    }

    private boolean isAdmin(HttpSession session) {
        if (session == null) return false;
        String role = (String) session.getAttribute("role");
        return "admin".equals(role);
    }

    private void addProduct(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String price = request.getParameter("price");
        String category = request.getParameter("category");
        String stock = request.getParameter("stock_quantity");
        String imageUrl = request.getParameter("image_url");

        store.addProduct(name, description, new java.math.BigDecimal(price), category, Integer.parseInt(stock), imageUrl);

        response.sendRedirect(request.getContextPath() + "/admin.jsp?action=products&success=Product added successfully");
    }

    private void updateProduct(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String id = request.getParameter("id");
        String name = request.getParameter("name");
        String description = request.getParameter("description");
        String price = request.getParameter("price");
        String category = request.getParameter("category");
        String stock = request.getParameter("stock_quantity");
        String imageUrl = request.getParameter("image_url");

        store.editProduct(name, description, new java.math.BigDecimal(price), category, Integer.parseInt(stock), imageUrl, Integer.parseInt(id));

        response.sendRedirect(request.getContextPath() + "/admin.jsp?action=products&success=Product updated successfully");
    }

    private void deleteProduct(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String id = request.getParameter("id");

        store.deleteProduct(Integer.parseInt(id));

        response.sendRedirect(request.getContextPath() + "/admin.jsp?action=products&success=Product deleted successfully");
    }

    private void updateOrderStatus(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String id = request.getParameter("id");
        String status = request.getParameter("status");

        store.changeOrderStatus(status, Integer.parseInt(id));

        response.sendRedirect(request.getContextPath() + "/admin.jsp?action=orders&success=Order status updated");
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String id = request.getParameter("id");

        // Check if user has orders before deleting
        Rows rs = Rows.of(store.userOrderCount(Integer.parseInt(id)));

        if (rs.next() && rs.getInt("value") > 0) {
            response.sendRedirect(request.getContextPath() + "/admin.jsp?action=users&error=Cannot delete user with existing orders");
            return;
        }

        store.deleteUser(Integer.parseInt(id));

        response.sendRedirect(request.getContextPath() + "/admin.jsp?action=users&success=User deleted successfully");
    }

    private void updateUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String id = request.getParameter("id");
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String fullName = request.getParameter("full_name");
        String role = request.getParameter("role");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        store.editUser(username, email, fullName, role, phone, address, Integer.parseInt(id));

        response.sendRedirect(request.getContextPath() + "/admin.jsp?action=users&success=User updated successfully");
    }
}
