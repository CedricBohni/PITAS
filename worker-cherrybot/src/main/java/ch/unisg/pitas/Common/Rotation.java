package ch.unisg.pitas.Common;

import lombok.Getter;

public class Rotation {

    @Getter
    private final Double pitch;

    @Getter
    private final Double yaw;

    @Getter
    private final Double roll;

    public Rotation(Double pitch, Double yaw, Double roll) {
        this.pitch = pitch;
        this.yaw = yaw;
        this.roll = roll;
    }
}
