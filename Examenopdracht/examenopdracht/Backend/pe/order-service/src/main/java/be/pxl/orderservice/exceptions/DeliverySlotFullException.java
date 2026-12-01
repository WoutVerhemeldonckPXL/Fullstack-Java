package be.pxl.orderservice.exceptions;

public class DeliverySlotFullException extends RuntimeException {
    public DeliverySlotFullException(String message) {
        super(message);
    }
}
