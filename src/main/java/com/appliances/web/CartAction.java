package com.appliances.web;

import com.appliances.data.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.json.JSONObject;

public class CartAction extends StoreAction {
    public CartAction(StoreMapper mapper) { super(mapper); }

    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\":\"Please login first\"}");
            return;
        }

        String action = request.getParameter("action");

        synchronized (session) {
            if ("add".equals(action) || "update".equals(action)) {
                changeQuantity(request, response, session, "add".equals(action));
            } else if ("remove".equals(action)) {
                removeFromCart(request, response, session);
            } else if ("clear".equals(action)) {
                clearCart(request, response, session);
            }
        }
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");

        if ("count".equals(action)) {
            getCartCount(request, response, session);
        } else {
            // Default: show cart page
            request.getRequestDispatcher("cart.jsp").forward(request, response);
        }
    }

    @SuppressWarnings("unchecked")
    private void changeQuantity(HttpServletRequest request, HttpServletResponse response,
                                HttpSession session, boolean add) throws IOException {
        response.setContentType("application/json");
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            int requested = Integer.parseInt(request.getParameter("quantity"));
            if (requested < 0 || (add && requested == 0) || productId < 1) {
                throw new IllegalArgumentException("Enter a positive whole quantity.");
            }
            Map<Integer, Integer> current = (Map<Integer, Integer>) session.getAttribute("cart");
            Map<Integer, Integer> cart = current == null ? new HashMap<>() : new HashMap<>(current);
            long quantity = add ? (long) cart.getOrDefault(productId, 0) + requested : requested;
            if (quantity == 0) {
                cart.remove(productId);
            } else {
                Rows product = Rows.of(mapper.productById(productId));
                if (!product.next()) throw new IllegalArgumentException("Product is unavailable.");
                int stock = product.getInt("stock_quantity");
                if (quantity > stock) throw new IllegalArgumentException("Only " + stock + " units available.");
                cart.put(productId, (int) quantity);
            }
            session.setAttribute("cart", cart);
            response.getWriter().print(new JSONObject().put("success", true).put("cartCount", getTotalItems(cart)));
        } catch (IllegalArgumentException ex) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            String message = ex instanceof NumberFormatException ? "Enter a valid product and quantity." : ex.getMessage();
            response.getWriter().print(new JSONObject().put("error", message));
        }
    }

    @SuppressWarnings("unchecked")
    private void removeFromCart(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws IOException {

        try {
            int productId = Integer.parseInt(request.getParameter("productId"));

            Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
            if (cart != null) {
                cart.remove(productId);
                session.setAttribute("cart", cart);
            }

            response.setContentType("application/json");
            response.getWriter().write("{\"success\":true,\"cartCount\":" + getTotalItems(cart) + "}");

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\":\"Invalid request\"}");
        }
    }

    private void clearCart(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws IOException {

        session.removeAttribute("cart");

        response.setContentType("application/json");
        response.getWriter().write("{\"success\":true,\"cartCount\":0}");
    }

    @SuppressWarnings("unchecked")
    private void getCartCount(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws IOException {

        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
        int count = getTotalItems(cart);

        response.setContentType("application/json");
        response.getWriter().write("{\"cartCount\":" + count + "}");
    }

    private int getTotalItems(Map<Integer, Integer> cart) {
        if (cart == null) return 0;
        return cart.values().stream().mapToInt(Integer::intValue).sum();
    }
}
