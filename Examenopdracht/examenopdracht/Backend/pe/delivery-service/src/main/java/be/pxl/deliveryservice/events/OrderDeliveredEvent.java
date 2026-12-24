package be.pxl.deliveryservice.events;

import be.pxl.deliveryservice.domein.Status;

import java.util.UUID;

public record OrderDeliveredEvent (Status status, UUID orderID){
}
