package com.appliances.data;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Typed access to materialized MyBatis results used by the JSP views. */
public final class Rows {
    private final Iterator<Map<String, Object>> iterator;
    private Map<String, Object> row;

    private Rows(List<Map<String, Object>> rows) { iterator = rows.iterator(); }
    public static Rows of(List<Map<String, Object>> rows) { return new Rows(rows); }
    public boolean next() {
        if (!iterator.hasNext()) return false;
        row = iterator.next();
        return true;
    }
    public int firstInt(String key) { return next() ? getInt(key) : 0; }
    public int getInt(String key) { return ((Number) row.getOrDefault(key, 0)).intValue(); }
    public String getString(String key) {
        Object value = row.get(key);
        return value == null ? null : value.toString();
    }
    public BigDecimal getBigDecimal(String key) { return (BigDecimal) row.get(key); }
    public double getDouble(String key) { return ((Number) row.getOrDefault(key, 0)).doubleValue(); }
    public Timestamp getTimestamp(String key) {
        Object value = row.get(key);
        if (value instanceof LocalDateTime date) return Timestamp.valueOf(date);
        return (Timestamp) value;
    }
}