package be.pxl.inventoryservice.controller;

import be.pxl.inventoryservice.dto.*;
import be.pxl.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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

    @GetMapping("/empty")
    public ResponseEntity<List<InventoryStatusResponse>> getEmptyItems(){
        return ResponseEntity.ok().body(inventoryService.checkEmptyInventoryItems());
    }

    @PatchMapping("/addItems")
    @ResponseStatus(HttpStatus.OK)
    public void addItems (@Valid @RequestBody AddItemsRequest request){
        inventoryService.addItems(request);
    }
}
