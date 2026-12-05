package com.medilink.dao;

public class PharmacyStockDAO extends StockDAO {
    @Override protected String tableName() { return "pharmacy_stock"; }
    @Override protected int defaultReorderLevel() { return 20; }
}
