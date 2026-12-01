package be.pxl.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import be.pxl.orderservice.dto.requests.ReserveInventoryRequest;

@FeignClient(name = "inventory-service", url = "${services.inventory.url}")
public interface InventoryClient {
    @PostMapping("/api/inventory/{recipeName}/reserve")
    void reserve(@PathVariable String recipeName, @RequestBody ReserveInventoryRequest request);
}
