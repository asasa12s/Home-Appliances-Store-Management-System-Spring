package com.appliances.data;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

public interface StoreMapper {
    List<Map<String, Object>> countProducts();

    List<Map<String, Object>> countOrders();

    List<Map<String, Object>> countUsers();

    List<Map<String, Object>> ordersByDate();

    int addProduct(@Param("name") String name, @Param("description") String description, @Param("price") java.math.BigDecimal price, @Param("category") String category, @Param("stock") int stock, @Param("image") String image);

    int editProduct(@Param("name") String name, @Param("description") String description, @Param("price") java.math.BigDecimal price, @Param("category") String category, @Param("stock") int stock, @Param("image") String image, @Param("id") int id);

    int deleteProduct(@Param("id") int id);

    List<Map<String, Object>> product(@Param("id") int id);

    int changeOrderStatus(@Param("status") String status, @Param("id") int id);

    List<Map<String, Object>> orderWithCustomer(@Param("id") int id);

    List<Map<String, Object>> orderItemsWithImages(@Param("orderId") int orderId);

    List<Map<String, Object>> user(@Param("id") int id);

    List<Map<String, Object>> userOrderCount(@Param("userId") int userId);

    int deleteUser(@Param("id") int id);

    int editUser(@Param("username") String username, @Param("email") String email, @Param("fullName") String fullName, @Param("role") String role, @Param("phone") String phone, @Param("address") String address, @Param("id") int id);

    List<Map<String, Object>> messages();

    int markMessageRead(@Param("id") int id);

    int addMessage(@Param("name") String name, @Param("email") String email, @Param("subject") String subject, @Param("message") String message);

    List<Map<String, Object>> ordersById();

    int updateStatus(@Param("status") String status, @Param("id") int id);

    List<Map<String, Object>> productPrice(@Param("id") int id);

    List<Map<String, Object>> productSummaries();

    List<Map<String, Object>> userDirectory();

    List<Map<String, Object>> duplicateAccount(@Param("username") String username, @Param("email") String email);

    int createAccount(@Param("username") String username, @Param("email") String email, @Param("password") String password, @Param("fullName") String fullName);

    int updateProfile(@Param("fullName") String fullName, @Param("email") String email, @Param("phone") String phone, @Param("address") String address, @Param("id") int id);

    List<Map<String, Object>> profilePicture(@Param("id") int id);

    int updatePicture(@Param("image") String image, @Param("id") int id);

    List<Map<String, Object>> deliveredRevenue();

    List<Map<String, Object>> recentTenOrders();

    List<Map<String, Object>> newestProducts();

    List<Map<String, Object>> productById(@Param("id") int id);

    List<Map<String, Object>> newestUsers();

    List<Map<String, Object>> storedCart(@Param("userId") int userId);

    List<Map<String, Object>> randomProducts();

    List<Map<String, Object>> featuredProducts();

    List<Map<String, Object>> categoriesWithCount();

    List<Map<String, Object>> orderItems(@Param("orderId") int orderId);

    List<Map<String, Object>> customerOrder(@Param("id") int id, @Param("userId") int userId);

    List<Map<String, Object>> customerOrders(@Param("userId") int userId);

    List<Map<String, Object>> productsInCategory(@Param("category") String category);

    List<Map<String, Object>> productsByCategory();

    List<Map<String, Object>> categoryNames();

    List<Map<String, Object>> catalogCount();

    List<Map<String, Object>> catalog();

    List<Map<String, Object>> profileOrderCount(@Param("userId") int userId);

    List<Map<String, Object>> profileFields(@Param("id") int id);

    List<Map<String, Object>> debugLogin(@Param("username") String username, @Param("email") String email, @Param("password") String password);

    List<Map<String, Object>> categoryCount(@Param("category") String category);

    List<Map<String, Object>> loginAccounts(@Param("login") String login);
    String passwordById(@Param("id") int id);
    int replacePassword(@Param("id") int id, @Param("previous") String previous, @Param("replacement") String replacement);

    void insertOrder(Map<String, Object> order);
    void insertItem(@Param("orderId") int orderId, @Param("productId") int productId,
                    @Param("quantity") int quantity, @Param("price") java.math.BigDecimal price);
}
