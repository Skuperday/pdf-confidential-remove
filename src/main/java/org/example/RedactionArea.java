package org.example;

public class RedactionArea {
    private final int pageIndex;
    private final float x;
    private final float y;
    private final float w;
    private final float h;
    private final float scale;

    public RedactionArea(int pageIndex, float x, float y, float w, float h, float scale) {
        this.pageIndex = pageIndex;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.scale = scale;
    }

    public int pageIndex() {
        return pageIndex;
    }

    public float x() {
        return x;
    }

    public float y() {
        return y;
    }

    public float w() {
        return w;
    }

    public float h() {
        return h;
    }

    public float scale() {
        return scale;
    }
}
