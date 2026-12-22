package be.pxl.inventoryservice.dto;

import jakarta.validation.constraints.NotNull;

import java.util.HashMap;
import java.util.List;

public record AddItemsRequest (@NotNull List<AddItem> items){
}
