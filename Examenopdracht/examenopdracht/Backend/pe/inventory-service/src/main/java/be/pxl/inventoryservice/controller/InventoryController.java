package be.pxl.inventoryservice.controller;

import be.pxl.inventoryservice.dto.InventoryResponse;
import be.pxl.inventoryservice.dto.ReserveInventoryRequest;
import be.pxl.inventoryservice.dto.UpdateInventoryRequest;
import be.pxl.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public List<InventoryResponse> getAll() {
        return inventoryService.getAll();
    }

    @GetMapping("/{recipeName}")
    public InventoryResponse getByRecipeName(@PathVariable String recipeName) {
        return inventoryService.getByRecipeName(recipeName);
    }

    @PutMapping
    public InventoryResponse update(@Valid @RequestBody UpdateInventoryRequest request) {
        return inventoryService.update(request);
    }

    @PostMapping("/{recipeName}/reserve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reserve(@Valid @RequestBody ReserveInventoryRequest request) {
        inventoryService.reserve(request);
    }
}
