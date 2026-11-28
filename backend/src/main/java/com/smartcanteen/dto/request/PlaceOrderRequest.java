package com.smartcanteen.dto.request;

import jakarta.validation.constraints.NotBlank;

public class PlaceOrderRequest {

    @NotBlank(message = "Pickup time is required (e.g. 12:30 PM, 15 Mins)")
    private String pickupTime;

    private String specialInstructions;

    public PlaceOrderRequest() {}

    public PlaceOrderRequest(String pickupTime, String specialInstructions) {
        this.pickupTime = pickupTime;
        this.specialInstructions = specialInstructions;
    }

    public String getPickupTime() { return pickupTime; }
    public void setPickupTime(String pickupTime) { this.pickupTime = pickupTime; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }
}
