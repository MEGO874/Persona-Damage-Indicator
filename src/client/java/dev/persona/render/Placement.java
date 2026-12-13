package dev.persona.render;

/** Screen-space fallback for targets that line up along the camera axis. */
public final class Placement {
    private final float[] xs, ys, widths, heights;
    private int count;
    public float x, y;

    public Placement(int capacity) {
        xs = new float[capacity];
        ys = new float[capacity];
        widths = new float[capacity];
        heights = new float[capacity];
    }

    public void reset() { count = 0; }

    public void place(float cx, float cy, float w, float h, float direction, int screenW, int screenH) {
        x = cx;
        y = cy;
        for (int slot=0; slot<9; slot++) {
            int col = slot/3;
            int row = switch (slot%3) { case 1 -> -1; case 2 -> 1; default -> 0; };
            float px = cx + (col == 0 ? 0 : col == 1 ? direction : -direction) * w;
            float py = cy + row*h;
            if (px < 0 || py < 0 || px > screenW || py > screenH) continue;
            if (!occupied(px, py, w, h)) {
                x = px;
                y = py;
                break;
            }
        }
        xs[count] = x;
        ys[count] = y;
        widths[count] = w;
        heights[count++] = h;
    }

    private boolean occupied(float px, float py, float w, float h) {
        for (int i=0; i<count; i++)
            if (Math.abs(px-xs[i])*2 < (widths[i]+w)*0.98f &&
                Math.abs(py-ys[i])*2 < (heights[i]+h)*0.98f) return true;
        return false;
    }
}
