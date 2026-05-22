package ch.unisg.pitas.Common;

import lombok.Getter;

public class Coordinate {

    @Getter
    private final Double x;

    @Getter
    private final Double y;

    @Getter
    private final Double z;

    public Coordinate(Double x, Double y, Double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
}
