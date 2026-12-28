package dev.saeta.milf.data;


public record Color(int r, int g, int b, int a) {

    public static Color fromRgb(int color) {
        return new Color(
                (color >>> 16) & 0xFF,
                (color >>> 8) & 0xFF,
                color & 0xFF,
                255
        );
    }

    public static Color fromARgb(int color) {
        return new Color(
                (color >>> 16) & 0xFF,
                (color >>> 8) & 0xFF,
                color & 0xFF,
                (color >>> 24)
        );
    }

    public float rFloat() {
        return r / 255f;
    }

    public float gFloat() {
        return g / 255f;
    }

    public float bFloat() {
        return b / 255f;
    }

    public float aFloat() {
        return a / 255f;
    }

    public int getWithAlpha() {
        return ((a & 0xFF) << 24) |
                ((r & 0xFF) << 16) |
                ((g & 0xFF) << 8) |
                (b & 0xFF);
    }

    public int getWithoutAlpha(boolean isOpaque) {
        int rgb = ((r & 0xFF) << 16) |
                ((g & 0xFF) << 8) |
                (b & 0xFF);

        return isOpaque ? (0xFF << 24) | rgb : rgb;
    }

}
