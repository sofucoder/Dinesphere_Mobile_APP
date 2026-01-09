package com.example.dinesphere;

public class TableItem {
    public String tableId;
    public int tableNumber;
    public boolean isAvailable;

    public TableItem() {}

    public TableItem(String tableId, int tableNumber, boolean isAvailable) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.isAvailable = isAvailable;
    }
}
