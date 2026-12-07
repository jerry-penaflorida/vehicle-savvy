package com.jerryhupdev.vehicle_savvy.exception;

public class VehicleNotFoundException extends RuntimeException {
    private final String vin;

    public VehicleNotFoundException(String vin, String detail) {
        super("No vehicle found for VIN " + vin + ": " + detail);
        this.vin = vin;
    }

    public String getVin() {
        return vin;
    }
}
    