package ch.unisg.pitas.Common;

import lombok.Getter;

@Getter
public class Tcp {

    private final Coordinate coordinate;

    private final Rotation rotation;

    public Tcp(Coordinate coordinate, Rotation rotation) {
        this.coordinate = coordinate;
        this.rotation = rotation;
    }
}
