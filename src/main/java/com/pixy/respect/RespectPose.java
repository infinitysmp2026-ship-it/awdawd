package com.pixy.respect;

public enum RespectPose {
    NONE, BOW_DOWN, SALUTE, KNEEL;

    public int id() {
        return ordinal();
    }

    public static RespectPose fromId(int id) {
        RespectPose[] v = values();
        return id >= 0 && id < v.length ? v[id] : NONE;
    }
}
