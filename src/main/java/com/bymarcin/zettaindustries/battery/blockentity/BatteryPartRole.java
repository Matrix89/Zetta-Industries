package com.bymarcin.zettaindustries.battery.blockentity;

public enum BatteryPartRole {
    WALL,
    POWER_TAP,
    GLASS,
    ELECTRODE,
    CONTROLLER,
    COMPUTER_PORT;

    public boolean isValidFor(BatteryPartPosition position) {
        return switch (this) {
            case WALL -> position != BatteryPartPosition.INTERIOR;
            case POWER_TAP -> position == BatteryPartPosition.TOP;
            case GLASS -> position == BatteryPartPosition.TOP || position == BatteryPartPosition.SIDE;
            case ELECTRODE -> position == BatteryPartPosition.INTERIOR;
            case CONTROLLER, COMPUTER_PORT -> position == BatteryPartPosition.SIDE;
        };
    }
}
