package com.medilink.dao;

public class WarehouseStockDAO extends StockDAO {
    @Override protected String tableName() { return "warehouse_stock"; }
    @Override protected int defaultReorderLevel() { return 100; }
}
