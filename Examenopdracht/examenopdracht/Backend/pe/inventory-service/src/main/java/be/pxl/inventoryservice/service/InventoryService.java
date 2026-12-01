package be.pxl.inventoryservice.service;

import be.pxl.inventoryservice.domain.InventoryItem;
import be.pxl.inventoryservice.dto.InventoryResponse;
import be.pxl.inventoryservice.dto.ReserveInventoryRequest;
import be.pxl.inventoryservice.dto.UpdateInventoryRequest;
import be.pxl.inventoryservice.exceptions.InsufficientInventoryException;
import be.pxl.inventoryservice.exceptions.InventoryNotFoundException;
import be.pxl.inventoryservice.repository.InventoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public List<InventoryResponse> getAll() {
        return inventoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    public InventoryResponse getByRecipeName(String recipeName) {
        return inventoryRepository.findByRecipeName(recipeName)
                .map(this::toResponse)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Er is geen voorraad geregistreerd voor recept: " + recipeName));
    }

    public InventoryResponse update(UpdateInventoryRequest request) {
        InventoryItem item = inventoryRepository.findByRecipeName(request.recipeName())
                .orElseGet(InventoryItem::new);
        item.setRecipeName(request.recipeName());
        item.setAvailablePortions(request.availablePortions());
        return toResponse(inventoryRepository.save(item));
    }

    @Transactional
    public void reserve(ReserveInventoryRequest request) {
        InventoryItem item = inventoryRepository.findByRecipeName(request.recipeName())
                .orElseThrow(() -> new InsufficientInventoryException(
                        "Onvoldoende voorraad voor recept: " + request.recipeName()));
        if (item.getAvailablePortions() < request.amount()) {
            throw new InsufficientInventoryException(
                    "Onvoldoende voorraad voor recept '" + request.recipeName() + "'");
        }
        item.setAvailablePortions(item.getAvailablePortions() - request.amount());
        inventoryRepository.save(item);
    }

    private InventoryResponse toResponse(InventoryItem item) {
        return new InventoryResponse(item.getId(), item.getRecipeName(), item.getAvailablePortions());
    }
}
