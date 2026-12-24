package be.pxl.orderservice.events;


import be.pxl.orderservice.domain.Status;

import java.util.UUID;

public record OrderDeliveredEvent(Status status, UUID orderID){
}
