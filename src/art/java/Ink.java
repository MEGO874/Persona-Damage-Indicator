import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Build-only vector originals. Coordinates in atlas pixels. No installed fonts needed. */
public final class Ink {
    static final int BLACK = 0x090816, WHITE = 0xfffef6, RED = 0xff1039, GOLD = 0xffe514, MINT = 0x30ffbd;
    static final int[] ACCENT = {RED, GOLD, MINT};
    static final String[] DIGITS = {
        "12 0 54 0 66 11 66 80 52 94 11 94 0 82 0 14 / 24 21 24 74 39 74 42 71 42 20 27 20",
        "0 16 28 0 46 0 46 73 59 73 59 94 2 94 2 74 20 74 20 29 0 37",
        "0 29 0 14 14 0 56 0 66 10 66 43 26 72 66 72 66 94 0 94 0 65 42 33 42 21 24 21 24 29",
        "0 0 55 0 66 11 66 36 54 46 66 54 66 81 52 94 0 94 0 72 39 72 41 70 41 56 14 56 14 37 39 37 41 34 41 21 0 21",
        "27 0 49 0 24 53 40 53 40 30 63 23 63 53 72 53 72 74 63 74 63 94 39 94 39 74 0 74 0 55",
        "0 0 64 0 64 21 23 21 23 34 54 34 66 45 66 80 52 94 0 94 0 72 41 72 41 55 0 55",
        "16 0 62 0 62 21 28 21 24 25 24 34 55 34 66 46 66 81 53 94 12 94 0 82 0 16 / 24 53 24 74 42 74 42 53",
        "0 0 68 0 68 20 33 94 6 94 41 22 0 22",
        "12 0 54 0 66 12 66 36 55 46 66 55 66 82 54 94 12 94 0 82 0 56 10 47 0 38 0 12 / 24 19 24 37 42 37 42 19 / 24 56 24 75 42 75 42 56",
        "13 0 54 0 66 12 66 78 50 94 3 94 3 73 38 73 42 69 42 60 11 60 0 48 0 13 / 24 20 24 41 42 41 42 20",
        "0 71 23 71 23 94 0 94",
        "0 38 20 38 20 17 40 17 40 38 61 38 61 58 40 58 40 79 20 79 20 58 0 58"
    };
    static String letter(char c) {
        return switch (c) {
            case 'C' -> "7 0 30 0 30 10 11 10 11 32 30 32 30 42 6 42 0 36 0 7";
            case 'R' -> "0 0 25 0 31 6 31 21 24 26 33 42 20 42 12 27 11 27 11 42 0 42 / 11 9 11 18 20 18 20 9";
            case 'I' -> "0 0 12 0 12 42 0 42";
            case 'T' -> "0 0 31 0 31 10 21 10 21 42 10 42 10 10 0 10";
            case 'A' -> "0 42 8 0 26 0 34 42 22 42 21 34 13 34 12 42 / 14 25 20 25 17 8";
            case 'L' -> "0 0 11 0 11 32 28 32 28 42 0 42";
            case '!' -> "0 0 14 0 11 28 2 28 / 1 32 12 32 12 42 1 42";
            case 'H' -> "0 0 11 0 11 16 21 16 21 0 32 0 32 42 21 42 21 26 11 26 11 42 0 42";
            case 'E' -> "0 0 29 0 29 9 11 9 11 16 27 16 27 25 11 25 11 33 30 33 30 42 0 42";
            default -> throw new IllegalArgumentException();
        };
    }

    static Path2D path(String data) {
        var shape = new Path2D.Double(Path2D.WIND_EVEN_ODD);
        for (String ring : data.split(" / ")) {
            var point = ring.split(" ");
            shape.moveTo(Integer.parseInt(point[0]), Integer.parseInt(point[1]));
            for (int i=2; i<point.length; i+=2)
                shape.lineTo(Integer.parseInt(point[i]), Integer.parseInt(point[i+1]));
            shape.closePath();
        }
        return shape;
    }

    static void fill(Graphics2D g, int rgb, Shape shape) {
        g.setColor(new Color(rgb));
        g.fill(shape);
    }
    static void polygon(Graphics2D g, int rgb, String data) { fill(g, rgb, path(data)); }

    static void digit(Graphics2D g, int row, int i) {
        var shape = path(DIGITS[i]);
        g.translate(70 - shape.getBounds().width/2, 14);
        g.shear(-0.14, 0);
        g.setStroke(new BasicStroke(15, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.translate(5, 6);
        fill(g, BLACK, shape);
        g.draw(shape);
        g.translate(-5,-6);
        g.draw(shape);
        fill(g, row == 0 ? WHITE : ACCENT[row], shape);
    }

    static void burst(Graphics2D g, int row, int variant) {
        int color = ACCENT[row];
        if (variant == 1) {
            g.translate(384,0);
            g.scale(-1,1);
        }
        polygon(g, WHITE, "5 53 91 63 55 16 156 46 355 16 320 69 382 56 302 131 330 169 223 148 53 182 83 126 24 133 68 99");
        polygon(g, BLACK, "15 57 105 70 64 21 154 49 348 20 312 76 374 60 296 130 320 164 220 144 61 176 88 120 32 130 76 99");
        polygon(g, row == 2 ? 0x007bff : RED, "4 91 126 74 98 31 189 64 366 31 296 98 381 91 244 134 284 180 184 142 20 166 100 111");
        polygon(g, BLACK, "57 99 279 51 261 74 350 63 266 110 297 117 114 146 136 124");
        polygon(g, color, "12 29 63 51 40 50 / 332 128 376 118 345 147 / 281 34 308 4 299 29");
        polygon(g, WHITE, "14 144 105 122 69 139 / 317 48 379 14 361 35");
        if (row != 0) polygon(g, color, "59 21 69 38 84 42 70 48 59 69 55 50 36 46 54 39 / 307 113 316 132 334 136 317 142 307 164 302 144 282 141 300 132");
    }

    static void banner(Graphics2D g, int row) {
        String word = row == 1 ? "CRITICAL!" : "HEAL";
        var text = new Path2D.Double(Path2D.WIND_EVEN_ODD);
        double x=0;
        for (char c : word.toCharArray()) {
            var glyph = path(letter(c));
            text.append(AffineTransform.getTranslateInstance(x,0).createTransformedShape(glyph), false);
            x += glyph.getBounds().width + 4;
        }
        int w = (int)x;
        g.translate((384-w)/2,25);
        g.shear(-0.18,0);
        g.translate(6,7);
        polygon(g, BLACK, "-24 -12 "+(w+22)+" -12 "+(w+14)+" 53 -13 55");
        g.translate(-6,-7);
        polygon(g, ACCENT[row], "-22 -8 "+(w+24)+" -15 "+(w+12)+" 51 -13 53");
        fill(g, BLACK, text);
    }

    public static void main(String[] args) throws Exception {
        var atlas = new BufferedImage(2048, 1024, BufferedImage.TYPE_INT_ARGB);
        var g = atlas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int row=0; row<3; row++) {
            for (int i=0; i<DIGITS.length; i++) {
                g.setTransform(AffineTransform.getTranslateInstance(i*128, row*128));
                digit(g, row, i);
            }
            for (int variant=0; variant<2; variant++) {
                g.setTransform(AffineTransform.getTranslateInstance(384*variant,384+row*192));
                burst(g, row, variant);
            }
            g.setTransform(AffineTransform.getTranslateInstance(768,384+row*192));
            if (row != 0) banner(g, row);
        }
        g.dispose();
        File file = new File(args[0], "assets/persona_damage_indicator/textures/ink.png");
        file.getParentFile().mkdirs();
        ImageIO.write(atlas,"png",file);
    }
}
