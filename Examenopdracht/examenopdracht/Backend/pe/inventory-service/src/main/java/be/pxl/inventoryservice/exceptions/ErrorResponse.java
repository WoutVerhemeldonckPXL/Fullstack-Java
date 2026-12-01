package be.pxl.inventoryservice.exceptions;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, int status, String message) {
}
