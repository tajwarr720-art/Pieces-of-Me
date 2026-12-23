import greenfoot.*;
import java.util.Random;

/**
 * THE MOSQUE (INSIDE)
 *
 * Same prayer-mat grid, spawn point and exit zone as before
 * (Player.java handles all interaction), redrawn with:
 *
 *   - a pointed-arch mihrab niche with depth and a hanging lamp
 *   - pointed-arch windows (no longer clipped by the wall)
 *   - a visible, softly glowing exit doorway at the bottom
 *   - shaded columns, lattice panels, a minbar and a small bookshelf
 *   - three hanging lamps that glow, light shafts and drifting dust
 *
 * EVERYTHING IS DRAWN IN CODE: NO IMAGE FILES ARE NEEDED.
 */
public class MosqueInteriorWorld extends World
{
    private GreenfootImage baseBackground;
    private int frame = 0;

    private final int[] lampX = {135, 240, 345};

    public MosqueInteriorWorld()
    {
        super(480, 360, 1);

        baseBackground = drawInterior();
        setBackground(baseBackground);

        addObject(new Player(), 240, 285);
        addObject(new DialogueBox(), 240, 320);
        addObject(new AmericaMemoryCounter(), 75, 20);
    }

    // ---------------------------------------------------------------
    // GENTLE ANIMATION (lamp glow, doorway shimmer, dust in the light)
    // ---------------------------------------------------------------
    public void act()
    {
        frame++;

        if (frame % 4 != 0)
            return;

        GreenfootImage image = new GreenfootImage(baseBackground);

        // Lamp glow
        for (int i = 0; i < lampX.length; i++)
        {
            double f = 0.5 + 0.5 * Math.sin(frame * 0.07 + i * 2.1);
            int lx = lampX[i] + 8;
            int ly = (i == 1 ? 40 : 34);

            image.setColor(new Color(255, 214, 120, (int) (16 + 18 * f)));
            image.fillOval(lx - 30, ly - 24, 60, 60);
            image.setColor(new Color(255, 232, 160, (int) (24 + 26 * f)));
            image.fillOval(lx - 14, ly - 8, 28, 28);

            // Soft pool of light on the carpet below
            image.setColor(new Color(255, 214, 140, (int) (6 + 6 * f)));
            image.fillOval(lx - 56, 190 + i % 2 * 10, 112, 46);
        }

        // Doorway shimmer
        double d = 0.5 + 0.5 * Math.sin(frame * 0.05);
        image.setColor(new Color(150, 190, 255, (int) (10 + 14 * d)));
        image.fillOval(190, 318, 100, 40);

        // Dust drifting through the light shafts
        for (int i = 0; i < 16; i++)
        {
            double t = frame * 0.004 + i * 0.173;
            double p = t - Math.floor(t);
            int side = i % 2;
            int baseX = side == 0 ? 96 : 384;
            int mx = (int) (baseX + (side == 0 ? 1 : -1) * (p * 90)
                            + 10 * Math.sin(frame * 0.03 + i));
            int my = (int) (80 + p * 170);
            int a = (int) (110 * Math.sin(Math.PI * p));

            if (a > 0)
            {
                image.setColor(new Color(255, 240, 200, a));
                image.fillRect(mx, my, 2, 2);
            }
        }

        setBackground(image);
    }

    // ===============================================================
    // THE ROOM (drawn once)
    // ===============================================================
    private GreenfootImage drawInterior()
    {
        GreenfootImage bg = new GreenfootImage(480, 360);

        drawWallsAndCeiling(bg);
        drawFloor(bg);
        drawQiblaWall(bg);
        drawSideWalls(bg);
        drawCarpetAndMats(bg);
        drawPillars(bg);
        drawLightShafts(bg);
        drawLamp(bg, lampX[0], 14, 1.0);
        drawLamp(bg, lampX[1], 18, 1.15);
        drawLamp(bg, lampX[2], 14, 1.0);
        drawExitDoor(bg);

        return bg;
    }

    // ---------------------------------------------------------------
    // WALLS AND CEILING
    // ---------------------------------------------------------------
    private void drawWallsAndCeiling(GreenfootImage bg)
    {
        // Warm plaster
        for (int y = 0; y < 360; y++)
        {
            double t = y / 360.0;
            bg.setColor(new Color((int) (226 - 12 * t),
                                  (int) (216 - 14 * t),
                                  (int) (190 - 16 * t)));
            bg.fillRect(0, y, 480, 1);
        }

        // Upper teal band with a repeating star lattice
        bg.setColor(new Color(33, 78, 70));
        bg.fillRect(0, 0, 480, 65);

        for (int row = 0; row < 3; row++)
        {
            for (int x = -10 + (row % 2) * 12; x < 490; x += 24)
            {
                int y = 12 + row * 18;
                bg.setColor(new Color(48, 104, 92));
                drawStar8(bg, x + 12, y + 9, 6);
                bg.setColor(new Color(33, 78, 70));
                bg.fillRect(x + 11, y + 8, 3, 3);
            }
        }

        // Ceiling beam
        bg.setColor(new Color(238, 226, 194));
        bg.fillRect(0, 0, 480, 11);
        bg.setColor(new Color(194, 157, 86));
        bg.drawLine(0, 11, 479, 11);

        // Gold border under the band
        bg.setColor(new Color(194, 157, 86));
        bg.fillRect(0, 62, 480, 4);
        bg.setColor(new Color(236, 204, 130));
        bg.drawLine(0, 62, 479, 62);

        // Dado (lower wall panel) in the same teal as the band
        bg.setColor(new Color(176, 160, 128));
        bg.fillRect(0, 150, 480, 15);
    }

    private void drawFloor(GreenfootImage bg)
    {
        for (int y = 165; y < 360; y++)
        {
            double t = (y - 165) / 195.0;
            bg.setColor(new Color((int) (184 - 24 * t),
                                  (int) (165 - 24 * t),
                                  (int) (130 - 22 * t)));
            bg.fillRect(0, y, 480, 1);
        }

        // Tile joints
        bg.setColor(new Color(130, 112, 84, 90));
        for (int y = 176; y < 360; y += 20)
            bg.drawLine(0, y, 479, y);

        for (int row = 0; row < 10; row++)
        {
            int offset = (row % 2) * 20;

            for (int x = offset; x < 480; x += 40)
                bg.drawLine(x, 176 + row * 20, x, 196 + row * 20);
        }
    }

    // ---------------------------------------------------------------
    // QIBLA WALL: MIHRAB, MINBAR, BOOKSHELF
    // ---------------------------------------------------------------
    private void drawQiblaWall(GreenfootImage bg)
    {
        // Wall panel
        bg.setColor(new Color(208, 196, 166));
        bg.fillRect(105, 65, 270, 100);

        // Subtle tile pattern on the wall
        bg.setColor(new Color(186, 172, 140, 80));
        for (int y = 76; y < 165; y += 14)
            bg.drawLine(105, y, 374, y);

        // Teal dado and gold line
        bg.setColor(new Color(33, 78, 70));
        bg.fillRect(105, 150, 270, 15);
        bg.setColor(new Color(194, 157, 86));
        bg.drawLine(105, 150, 374, 150);

        for (int x = 111; x < 375; x += 14)
        {
            bg.setColor(new Color(48, 104, 92));
            drawStar8(bg, x, 158, 4);
        }

        drawMihrab(bg);
        drawBookshelf(bg, 114, 106);
        drawMinbar(bg, 314, 78);
    }

    private void drawMihrab(GreenfootImage bg)
    {
        // Outer frame: teal, gold, cream
        fillArch(bg, 183, 297, 152, 165, new Color(30, 72, 64));
        fillArch(bg, 187, 293, 152, 165, new Color(194, 157, 86));
        fillArch(bg, 190, 290, 152, 165, new Color(232, 220, 188));

        // Niche with depth: nested arches from edge to centre
        for (int k = 0; k < 9; k++)
        {
            double t = k / 8.0;
            Color c = new Color((int) (24 + 20 * t),
                                (int) (58 + 34 * t),
                                (int) (54 + 30 * t));
            fillArch(bg, 198 + k * 3, 282 - k * 3, 152 - k * 2, 165, c);
        }

        // Semi-dome shell lines in the top of the niche
        bg.setColor(new Color(194, 157, 86, 130));
        bg.drawLine(240, 82, 240, 112);
        bg.drawLine(226, 94, 232, 112);
        bg.drawLine(254, 94, 248, 112);
        bg.drawLine(214, 112, 266, 112);

        // Small star above the arch
        bg.setColor(new Color(33, 78, 70));
        bg.fillOval(231, 56, 18, 18);
        bg.setColor(new Color(236, 204, 130));
        drawStar8(bg, 240, 65, 7);

        // Gold outline
        drawArchOutline(bg, 183, 297, 152, 165, new Color(236, 204, 130));
        drawArchOutline(bg, 198, 282, 152, 165, new Color(194, 157, 86));

        // Small floor step in front of the niche
        bg.setColor(new Color(150, 130, 98));
        bg.fillRect(190, 160, 100, 5);
    }

    private void drawBookshelf(GreenfootImage bg, int x, int y)
    {
        int w = 52;
        int h = 50;

        bg.setColor(new Color(92, 58, 34));
        bg.fillRect(x, y, w, h);
        bg.setColor(new Color(60, 38, 22));
        bg.fillRect(x + 3, y + 3, w - 6, h - 6);

        Random random = new Random(9);
        Color[] bookColors = {
            new Color(33, 98, 84), new Color(150, 40, 48),
            new Color(194, 157, 86), new Color(236, 224, 190),
            new Color(40, 70, 120)
        };

        for (int shelf = 0; shelf < 3; shelf++)
        {
            int sy = y + 5 + shelf * 15;
            int bx = x + 5;

            while (bx < x + w - 8)
            {
                int bw = 3 + random.nextInt(3);
                int bh = 9 + random.nextInt(4);
                bg.setColor(bookColors[random.nextInt(bookColors.length)]);
                bg.fillRect(bx, sy + 12 - bh, bw, bh);
                bx += bw + 1;
            }

            bg.setColor(new Color(110, 72, 42));
            bg.fillRect(x + 3, sy + 12, w - 6, 3);
        }

        bg.setColor(new Color(194, 157, 86));
        bg.drawRect(x, y, w - 1, h - 1);
    }

    private void drawMinbar(GreenfootImage bg, int x, int y)
    {
        int w = 50;

        // Back panel with pointed arch top
        fillArch(bg, x, x + w, y + 36, 165, new Color(96, 60, 34));
        fillArch(bg, x + 4, x + w - 4, y + 36, 165, new Color(66, 40, 24));

        // Canopy arch trim
        drawArchOutline(bg, x, x + w, y + 36, 165, new Color(194, 157, 86));

        // Stairs (front view): three stepped treads
        for (int i = 0; i < 4; i++)
        {
            bg.setColor(new Color(124, 82, 48));
            bg.fillRect(x + 6 + i * 2, 134 + i * 8, w - 12 - i * 4, 7);
            bg.setColor(new Color(170, 118, 70));
            bg.fillRect(x + 6 + i * 2, 134 + i * 8, w - 12 - i * 4, 2);
        }

        // Railings
        bg.setColor(new Color(110, 70, 40));
        bg.fillRect(x + 2, 120, 4, 45);
        bg.fillRect(x + w - 6, 120, 4, 45);

        // Gold finial
        bg.setColor(new Color(236, 204, 130));
        bg.fillOval(x + w / 2 - 3, y - 2, 6, 6);
    }

    // ---------------------------------------------------------------
    // SIDE WALLS: LATTICE PANELS AND WINDOWS
    // ---------------------------------------------------------------
    private void drawSideWalls(GreenfootImage bg)
    {
        drawWindow(bg, 68);
        drawWindow(bg, 382);

        drawLatticePanel(bg, 66, 80, 32, 68);
        drawLatticePanel(bg, 382, 80, 32, 68);
    }

    private void drawWindow(GreenfootImage bg, int x)
    {
        int cx = x + 15;

        // Frame
        fillArch(bg, x - 3, x + 33, 50, 74, new Color(194, 157, 86));
        fillArch(bg, x - 1, x + 31, 50, 74, new Color(30, 72, 64));

        // Stained glass panes (teal, amber, blue)
        Color[] glass = {
            new Color(86, 170, 160), new Color(236, 180, 90),
            new Color(110, 150, 210), new Color(236, 180, 90)
        };

        fillArch(bg, x + 2, x + 28, 50, 72, new Color(120, 168, 160));

        // Coloured panes below the spring line
        for (int i = 0; i < 4; i++)
        {
            bg.setColor(glass[i]);
            bg.fillRect(x + 3 + (i % 2) * 12, 52 + (i / 2) * 10, 11, 9);
        }

        // Coloured panes in the pointed top
        bg.setColor(new Color(236, 180, 90));
        bg.fillPolygon(new int[]{cx, cx - 6, cx + 6},
                       new int[]{30, 46, 46}, 3);

        bg.setColor(new Color(194, 157, 86));
        bg.drawLine(cx, 30, cx, 72);
        bg.drawLine(x + 2, 50, x + 28, 50);
        bg.drawLine(x + 2, 62, x + 28, 62);

        // Sill
        bg.setColor(new Color(176, 160, 124));
        bg.fillRect(x - 4, 72, 38, 4);
        bg.setColor(new Color(194, 157, 86));
        bg.drawLine(x - 4, 72, x + 33, 72);
    }

    private void drawLatticePanel(GreenfootImage bg, int x, int y,
                                  int w, int h)
    {
        bg.setColor(new Color(194, 157, 86));
        bg.drawRect(x - 1, y - 1, w + 1, h + 1);

        bg.setColor(new Color(33, 78, 70));
        bg.fillRect(x, y, w, h);

        // Repeating gold stars on the teal field
        for (int sy = y + 9; sy < y + h - 4; sy += 17)
        {
            bg.setColor(new Color(236, 204, 130));
            drawStar8(bg, x + w / 2, sy, 7);
            bg.setColor(new Color(33, 78, 70));
            bg.fillOval(x + w / 2 - 2, sy - 2, 4, 4);
        }

        bg.setColor(new Color(194, 157, 86, 160));
        bg.drawRect(x + 3, y + 3, w - 6, h - 6);
    }

    // ---------------------------------------------------------------
    // CARPET AND PRAYER MATS
    // (mat positions must match Player.java: x = 73 + col*68,
    //  y = 178 + row*45, size 60 x 39)
    // ---------------------------------------------------------------
    private void drawCarpetAndMats(GreenfootImage bg)
    {
        // Carpet base with borders
        bg.setColor(new Color(110, 24, 34));
        bg.fillRect(65, 170, 350, 190);

        bg.setColor(new Color(236, 204, 130));
        bg.drawRect(65, 170, 349, 189);
        bg.setColor(new Color(33, 78, 70));
        bg.drawRect(67, 172, 345, 185);

        // Gold diamonds along the carpet margins
        for (int y = 186; y < 355; y += 22)
        {
            bg.setColor(new Color(236, 204, 130));
            bg.fillPolygon(new int[]{69, 72, 69, 66},
                           new int[]{y - 3, y, y + 3, y}, 4);
            bg.fillPolygon(new int[]{411, 414, 411, 408},
                           new int[]{y - 3, y, y + 3, y}, 4);
        }

        for (int row = 0; row < 4; row++)
        {
            int y = 178 + row * 45;

            for (int col = 0; col < 5; col++)
            {
                // The exit doorway replaces this mat
                if (row == 3 && col == 2)
                    continue;

                int x = 73 + col * 68;

                bg.setColor(new Color(0, 0, 0, 50));
                bg.fillRect(x + 2, y + 3, 60, 39);

                bg.setColor(new Color(151, 39, 48));
                bg.fillRect(x, y, 60, 39);

                // Slightly lighter field for depth
                bg.setColor(new Color(166, 48, 56));
                bg.fillRect(x + 5, y + 5, 50, 29);

                bg.setColor(new Color(211, 174, 103));
                bg.drawRect(x, y, 60, 39);

                bg.setColor(new Color(225, 190, 120));
                bg.drawRect(x + 4, y + 4, 52, 31);

                // Pointed prayer niche
                drawArchOutline(bg, x + 20, x + 40, y + 21, y + 34,
                                new Color(235, 202, 133));

                // Small star
                bg.setColor(new Color(235, 202, 133));
                drawStar8(bg, x + 30, y + 17, 3);
            }
        }

        // Threshold tile where the missing mat was
        bg.setColor(new Color(214, 198, 160));
        bg.fillRect(209, 313, 60, 31);
        bg.setColor(new Color(194, 157, 86));
        bg.drawRect(209, 313, 60, 31);
        bg.setColor(new Color(33, 78, 70));
        bg.drawRect(212, 316, 54, 25);
    }

    // ---------------------------------------------------------------
    // PILLARS (shaded columns with capitals)
    // ---------------------------------------------------------------
    private void drawPillars(GreenfootImage bg)
    {
        drawColumn(bg, 35);
        drawColumn(bg, 421);
    }

    private void drawColumn(GreenfootImage bg, int x)
    {
        // Shaft with cylindrical shading
        for (int i = 0; i < 24; i++)
        {
            double d = Math.abs(i - 9) / 15.0;
            bg.setColor(new Color((int) (236 - 54 * d),
                                  (int) (224 - 56 * d),
                                  (int) (192 - 58 * d)));
            bg.fillRect(x + i, 64, 1, 232);
        }

        // Gold rings
        bg.setColor(new Color(194, 157, 86));
        bg.fillRect(x, 120, 24, 3);
        bg.fillRect(x, 250, 24, 3);

        // Capital (teal and gold, stepped)
        bg.setColor(new Color(33, 78, 70));
        bg.fillRect(x - 6, 52, 36, 12);
        bg.setColor(new Color(194, 157, 86));
        bg.drawRect(x - 6, 52, 35, 11);
        bg.setColor(new Color(48, 104, 92));
        bg.fillRect(x - 2, 56, 28, 4);
        bg.setColor(new Color(33, 78, 70));
        bg.fillRect(x - 3, 64, 30, 6);
        bg.setColor(new Color(194, 157, 86));
        bg.drawLine(x - 3, 70, x + 26, 70);

        // Base
        bg.setColor(new Color(170, 156, 124));
        bg.fillRect(x - 4, 290, 32, 10);
        bg.setColor(new Color(194, 157, 86));
        bg.drawLine(x - 4, 290, x + 27, 290);
        bg.setColor(new Color(0, 0, 0, 50));
        bg.fillOval(x - 8, 297, 40, 10);
    }

    // ---------------------------------------------------------------
    // LIGHT SHAFTS FROM THE WINDOWS
    // ---------------------------------------------------------------
    private void drawLightShafts(GreenfootImage bg)
    {
        bg.setColor(new Color(255, 236, 180, 16));
        bg.fillPolygon(new int[]{74, 94, 190, 120},
                       new int[]{74, 74, 260, 260}, 4);
        bg.setColor(new Color(255, 236, 180, 11));
        bg.fillPolygon(new int[]{80, 90, 150, 124},
                       new int[]{74, 74, 255, 255}, 4);

        bg.setColor(new Color(255, 236, 180, 16));
        bg.fillPolygon(new int[]{388, 408, 360, 290},
                       new int[]{74, 74, 260, 260}, 4);
        bg.setColor(new Color(255, 236, 180, 11));
        bg.fillPolygon(new int[]{394, 404, 356, 330},
                       new int[]{74, 74, 255, 255}, 4);
    }

    // ---------------------------------------------------------------
    // HANGING LAMPS
    // ---------------------------------------------------------------
    private void drawLamp(GreenfootImage bg, int x, int y, double s)
    {
        int cx = x + 8;
        int w = (int) (16 * s);
        int h = (int) (23 * s);

        // Chain
        bg.setColor(new Color(194, 157, 86));
        bg.drawLine(cx, 12, cx, y + 10);

        // Cap
        bg.setColor(new Color(194, 157, 86));
        bg.fillPolygon(new int[]{cx - w / 2, cx + w / 2, cx},
                       new int[]{y + 14, y + 14, y + 6}, 3);

        // Glass body
        bg.setColor(new Color(255, 215, 125));
        bg.fillOval(cx - w / 2, y + 12, w, h);
        bg.setColor(new Color(255, 242, 190));
        bg.fillOval(cx - w / 4, y + 16, w / 2, h / 2);

        // Frame
        bg.setColor(new Color(150, 112, 54));
        bg.drawOval(cx - w / 2, y + 12, w, h);
        bg.drawLine(cx, y + 12, cx, y + 12 + h);

        // Tip
        bg.setColor(new Color(194, 157, 86));
        bg.fillRect(cx - 1, y + 12 + h, 3, 4);
    }

    // ---------------------------------------------------------------
    // EXIT DOORWAY (at the bottom of the room)
    // The exit zone in Player.java is x 210-270, y >= 300.
    // ---------------------------------------------------------------
    private void drawExitDoor(GreenfootImage bg)
    {
        // Front wall strip
        bg.setColor(new Color(214, 202, 172));
        bg.fillRect(0, 346, 480, 14);
        bg.setColor(new Color(33, 78, 70));
        bg.fillRect(0, 346, 480, 4);
        bg.setColor(new Color(194, 157, 86));
        bg.drawLine(0, 346, 479, 346);

        // Doorway frame
        fillArch(bg, 208, 272, 358, 360, new Color(194, 157, 86));
        fillArch(bg, 211, 269, 358, 360, new Color(33, 78, 70));

        // Night outside, brighter near the horizon
        for (int k = 0; k < 8; k++)
        {
            double t = k / 7.0;
            Color c = new Color((int) (30 + 50 * t),
                                (int) (42 + 56 * t),
                                (int) (90 + 70 * t));
            fillArch(bg, 214 + k * 3, 266 - k * 3, 358 - k, 360, c);
        }

        // A few stars seen through the doorway
        bg.setColor(new Color(255, 250, 225));
        bg.fillRect(232, 336, 1, 1);
        bg.fillRect(246, 332, 2, 1);
        bg.fillRect(240, 342, 1, 1);

        // Gold arch outline
        drawArchOutline(bg, 208, 272, 358, 360, new Color(236, 204, 130));

        // Small hanging lamp over the exit
        bg.setColor(new Color(255, 214, 120));
        bg.fillOval(236, 318, 8, 11);
        bg.setColor(new Color(194, 157, 86));
        bg.drawLine(240, 312, 240, 318);
    }

    // ===============================================================
    // SHAPE HELPERS
    // ===============================================================

    /**
     * Pointed ("equilateral") arch. The two sides are circles whose centres
     * sit on the opposite spring points. Returns {xs, ys}.
     */
    private int[][] archPoints(int x1, int x2, int springY, int bottomY)
    {
        int w = x2 - x1;
        int steps = 12;
        int n = (steps + 1) * 2 + 2;
        int[] xs = new int[n];
        int[] ys = new int[n];
        int p = 0;

        for (int i = 0; i <= steps; i++)
        {
            double a = Math.toRadians(180 - 60.0 * i / steps);
            xs[p] = (int) Math.round(x2 + w * Math.cos(a));
            ys[p] = (int) Math.round(springY - w * Math.sin(a));
            p++;
        }

        for (int i = 0; i <= steps; i++)
        {
            double a = Math.toRadians(60 - 60.0 * i / steps);
            xs[p] = (int) Math.round(x1 + w * Math.cos(a));
            ys[p] = (int) Math.round(springY - w * Math.sin(a));
            p++;
        }

        xs[p] = x2;
        ys[p] = bottomY;
        p++;
        xs[p] = x1;
        ys[p] = bottomY;

        return new int[][]{xs, ys};
    }

    private void fillArch(GreenfootImage bg, int x1, int x2,
                          int springY, int bottomY, Color c)
    {
        int[][] pts = archPoints(x1, x2, springY, bottomY);
        bg.setColor(c);
        bg.fillPolygon(pts[0], pts[1], pts[0].length);
    }

    private void drawArchOutline(GreenfootImage bg, int x1, int x2,
                                 int springY, int bottomY, Color c)
    {
        int[][] pts = archPoints(x1, x2, springY, bottomY);
        bg.setColor(c);
        bg.drawPolygon(pts[0], pts[1], pts[0].length);
    }

    /** 8-pointed star made of two overlapping squares. */
    private void drawStar8(GreenfootImage bg, int cx, int cy, int r)
    {
        for (int sq = 0; sq < 2; sq++)
        {
            int[] xs = new int[4];
            int[] ys = new int[4];
            double start = sq == 0 ? 45.0 : 0.0;

            for (int i = 0; i < 4; i++)
            {
                double a = Math.toRadians(start + 90.0 * i);
                xs[i] = cx + (int) Math.round(r * 1.2 * Math.cos(a));
                ys[i] = cy + (int) Math.round(r * 1.2 * Math.sin(a));
            }

            bg.fillPolygon(xs, ys, 4);
        }
    }
}