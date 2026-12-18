package com.appliances.web;

import com.appliances.data.StoreMapper;
import com.appliances.service.CheckoutService;
import jakarta.servlet.http.*;
import java.util.*;

public class OrderAction extends StoreAction {
    private final CheckoutService checkout;

    public OrderAction(StoreMapper mapper, CheckoutService checkout) {
        super(mapper);
        this.checkout = checkout;
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String page = "details".equals(request.getParameter("action")) ? "/order-details.jsp" : "/orders.jsp";
        request.getRequestDispatcher(page).forward(request, response);
    }

    @SuppressWarnings("unchecked")
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        synchronized (session) {
            Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
            if (cart == null || cart.isEmpty()) {
                response.sendRedirect("cart.jsp");
                return;
            }
            Map<String, Object> shipping = new HashMap<>();
            shipping.put("name", request.getParameter("firstName") + " " + request.getParameter("lastName"));
            for (String field : List.of("address", "city", "zip", "phone")) shipping.put(field, request.getParameter(field));
            try {
                int id = checkout.placeOrder((Integer) session.getAttribute("userId"), new HashMap<>(cart), shipping);
                session.removeAttribute("cart");
                response.sendRedirect("order-confirmation.jsp?orderId=" + id);
            } catch (RuntimeException ex) {
                request.getServletContext().log("Checkout failed", ex);
                response.sendRedirect("checkout.jsp?error=Order+processing+failed");
            }
        }
    }
}