import greenfoot.*;

/**
 * AmericaWorld - a modest, modern American bedroom.
 *
 * The whole room is drawn into the background (decorative furniture for now).
 * Furniture that should become interactive later can be turned into its own Actor.
 */
public class AmericaWorld extends World
{
    // ROOM EDGES (the walkable floor is inside these lines)
    private static final int LEFT = 18;      // first floor pixel next to the left wall
    private static final int RIGHT = 462;    // first pixel of the right wall trim
    private static final int TOP = 50;       // first floor pixel under the top wall
    private static final int BOTTOM = 347;   // floor ends here (entrance wall below)

public AmericaWorld()
{
    super(480, 360, 1);

    drawBedroom();

    // AMERICA TV MEMORY
    addObject(new AmericaMemoryCounter(), 75, 20);
    addObject(new AmericaTV(), 240, 32);
    addObject(new ComputerMemory(), 73, 64);
    addObject(new ComicBookMemory(), 443, 266);

    addObject(new Player(), 240, 295);
    addObject(new DialogueBox(), 240, 320);
}

    // ---------------------------------------------------------------
    // MAIN DRAWING METHOD  (floor first, then rug, then furniture)
    // ---------------------------------------------------------------
    private void drawBedroom()
    {
        GreenfootImage bg = new GreenfootImage(480, 360);

        drawFloor(bg);
        drawWalls(bg);

        drawPrayerMat(bg);          // large mat in the open center

        drawTVUnit(bg);             // top wall, center
        drawDesk(bg);               // top-left corner
        drawPlant(bg);              // between desk and TV
        drawNightstand(bg);         // between TV and bed
        drawBed(bg);                // right wall
        drawWardrobe(bg);           // left wall, lower
        drawBookshelf(bg);          // right wall, lower
        drawWallDecor(bg);          // pictures and clock
        drawEntrance(bg);           // doorway and doormat at the bottom

        setBackground(bg);
    }

    // ---------------------------------------------------------------
    // SMALL HELPERS
    // ---------------------------------------------------------------

    // Filled rectangle with a 1-pixel outline.
    private void box(GreenfootImage g, int x, int y, int w, int h, Color fill, Color edge)
    {
        g.setColor(fill);
        g.fillRect(x, y, w, h);
        g.setColor(edge);
        g.drawRect(x, y, w - 1, h - 1);
    }

    // Soft dark shadow on the floor.
    private void shadow(GreenfootImage g, int x, int y, int w, int h)
    {
        g.setColor(new Color(0, 0, 0, 40));
        g.fillRect(x, y, w, h);
    }

    // ---------------------------------------------------------------
    // FLOOR AND WALLS
    // ---------------------------------------------------------------
    private void drawFloor(GreenfootImage bg)
    {
        Color base = new Color(181, 142, 103);
        Color alt = new Color(175, 136, 98);
        Color seam = new Color(146, 110, 78);
        Color shine = new Color(194, 156, 117);

        bg.setColor(base);
        bg.fill();

        int row = 0;
        for (int y = TOP; y < 360; y += 24)
        {
            if (row % 2 == 1)
            {
                bg.setColor(alt);
                bg.fillRect(0, y, 480, 24);
            }

            bg.setColor(seam);
            bg.drawLine(0, y, 480, y);
            bg.setColor(shine);
            bg.drawLine(0, y + 1, 480, y + 1);

            // Planks are staggered, so the short seams alternate every other row.
            int start = (row % 2 == 0) ? 40 : 100;
            bg.setColor(seam);
            for (int x = start; x < 480; x += 120)
            {
                bg.drawLine(x, y, x, y + 23);
            }
            row++;
        }
    }

    private void drawWalls(GreenfootImage bg)
    {
        Color wall = new Color(226, 219, 204);
        Color sideWall = new Color(212, 204, 188);
        Color trim = new Color(238, 234, 224);
        Color trimLine = new Color(140, 112, 86);

        // TOP WALL
        bg.setColor(wall);
        bg.fillRect(0, 0, 480, 44);
        bg.setColor(new Color(236, 231, 219));
        bg.fillRect(0, 0, 480, 2);

        // SIDE WALLS (seen edge-on, a little darker)
        bg.setColor(sideWall);
        bg.fillRect(0, 44, 15, 316);
        bg.fillRect(465, 44, 15, 316);

        // WHITE BASEBOARD ALONG THE TOP WALL
        bg.setColor(trim);
        bg.fillRect(0, 44, 480, 5);
        bg.setColor(trimLine);
        bg.drawLine(0, 49, 480, 49);

        // SIDE TRIM
        bg.setColor(trim);
        bg.fillRect(15, 49, 2, 311);
        bg.fillRect(463, 49, 2, 311);
        bg.setColor(trimLine);
        bg.drawLine(17, 49, 17, 360);
        bg.drawLine(462, 49, 462, 360);

        // SOFT SHADOWS WHERE THE WALLS MEET THE FLOOR
        bg.setColor(new Color(0, 0, 0, 30));
        bg.fillRect(LEFT, TOP, RIGHT - LEFT, 5);
        bg.fillRect(LEFT, TOP, 4, BOTTOM - TOP);
        bg.fillRect(RIGHT - 4, TOP, 4, BOTTOM - TOP);
    }

    // ---------------------------------------------------------------
    // PRAYER MAT (large, in the open center of the room)
    // ---------------------------------------------------------------
    private void drawPrayerMat(GreenfootImage bg)
    {
        int w = 80;
        int h = 120;
        int x0 = 240 - w / 2;     // 200
        int y0 = 132;
        int cx = 240;

        Color cream = new Color(236, 226, 196);
        Color creamDark = new Color(196, 184, 150);
        Color green = new Color(44, 112, 74);
        Color field = new Color(31, 92, 60);
        Color deep = new Color(22, 70, 46);
        Color gold = new Color(214, 178, 94);

        // FRINGE AT THE TOP AND BOTTOM
        bg.setColor(creamDark);
        for (int x = x0 + 3; x < x0 + w - 2; x += 3)
        {
            bg.drawLine(x, y0 - 5, x, y0);
            bg.drawLine(x, y0 + h - 1, x, y0 + h + 4);
        }

        // OUTER CREAM EDGE AND GREEN BODY
        bg.setColor(cream);
        bg.fillRect(x0, y0, w, h);
        bg.setColor(creamDark);
        bg.drawRect(x0, y0, w - 1, h - 1);

        bg.setColor(green);
        bg.fillRect(x0 + 4, y0 + 4, w - 8, h - 8);

        // GOLD BORDER AND INNER FIELD
        bg.setColor(gold);
        bg.drawRect(x0 + 7, y0 + 7, w - 15, h - 15);
        bg.setColor(field);
        bg.fillRect(x0 + 9, y0 + 9, w - 18, h - 18);

        // POINTED ARCH (MIHRAB) AT THE TOP
        int[] ax = {cx - 22, cx - 22, cx - 20, cx - 15, cx - 8, cx, cx + 8, cx + 15, cx + 20, cx + 22, cx + 22};
        int[] ay = {y0 + 72, y0 + 46, y0 + 38, y0 + 30, y0 + 24, y0 + 18, y0 + 24, y0 + 30, y0 + 38, y0 + 46, y0 + 72};
        bg.setColor(deep);
        bg.fillPolygon(ax, ay, ax.length);
        bg.setColor(gold);
        for (int i = 0; i < ax.length - 1; i++)
        {
            bg.drawLine(ax[i], ay[i], ax[i + 1], ay[i + 1]);
        }
        bg.drawLine(cx - 22, y0 + 72, cx + 22, y0 + 72);

        // SMALL DIAMOND INSIDE THE ARCH
        int[] dx = {cx, cx + 7, cx, cx - 7};
        int[] dy = {y0 + 40, y0 + 52, y0 + 64, y0 + 52};
        bg.setColor(gold);
        bg.fillPolygon(dx, dy, 4);
        int[] ix = {cx, cx + 3, cx, cx - 3};
        int[] iy = {y0 + 47, y0 + 52, y0 + 57, y0 + 52};
        bg.setColor(deep);
        bg.fillPolygon(ix, iy, 4);

        // GOLD BANDS NEAR THE BOTTOM
        bg.setColor(gold);
        bg.drawLine(x0 + 14, y0 + h - 30, x0 + w - 15, y0 + h - 30);
        bg.drawLine(x0 + 14, y0 + h - 24, x0 + w - 15, y0 + h - 24);
        for (int x = x0 + 18; x < x0 + w - 16; x += 8)
        {
            bg.fillRect(x, y0 + h - 21, 2, 2);
        }
    }

    // ---------------------------------------------------------------
    // TV AND MEDIA CONSOLE (touching the top wall, center)
    // ---------------------------------------------------------------
    private void drawTVUnit(GreenfootImage bg)
    {
        int cx = 160;     // console left
        int cw = 160;     // console width

        shadow(bg, cx + 2, 82, cw, 6);

        // LEGS
        bg.setColor(new Color(50, 36, 28));
        bg.fillRect(cx + 4, 82, 4, 4);
        bg.fillRect(cx + cw - 8, 82, 4, 4);

        // CONSOLE: TOP SURFACE AND FRONT
        box(bg, cx, 50, cw, 9, new Color(160, 118, 82), new Color(66, 46, 34));
        box(bg, cx, 58, cw, 24, new Color(112, 78, 54), new Color(66, 46, 34));

        // LEFT OPEN CUBBY WITH A GAME CONSOLE
        box(bg, cx + 6, 62, 38, 16, new Color(52, 38, 30), new Color(40, 29, 23));
        bg.setColor(new Color(28, 28, 32));
        bg.fillRect(cx + 11, 70, 26, 6);
        bg.setColor(new Color(60, 200, 120));
        bg.fillRect(cx + 13, 72, 2, 2);

        // CENTER DOORS
        box(bg, cx + 48, 62, 31, 16, new Color(130, 94, 64), new Color(76, 54, 40));
        box(bg, cx + 81, 62, 31, 16, new Color(130, 94, 64), new Color(76, 54, 40));
        bg.setColor(new Color(212, 186, 130));
        bg.fillRect(cx + 74, 68, 2, 5);
        bg.fillRect(cx + 83, 68, 2, 5);

        // RIGHT OPEN CUBBY WITH A BASKET
        box(bg, cx + 116, 62, 38, 16, new Color(52, 38, 30), new Color(40, 29, 23));
        box(bg, cx + 121, 68, 28, 9, new Color(186, 146, 92), new Color(120, 90, 56));
        bg.setColor(new Color(150, 114, 72));
        bg.drawLine(cx + 121, 72, cx + 148, 72);

        // THE TELEVISION (LARGE)
        int tx = 177;
        int ty = 16;
        int tw = 126;
        int th = 36;

        // neck and base
        bg.setColor(new Color(28, 28, 32));
        bg.fillRect(234, ty + th, 12, 5);
        bg.fillRect(218, ty + th + 5, 44, 3);

        // bezel and screen
        box(bg, tx, ty, tw, th, new Color(24, 26, 30), new Color(10, 10, 12));
        bg.setColor(new Color(36, 50, 64));
        bg.fillRect(tx + 4, ty + 3, tw - 8, th - 9);
        bg.setColor(new Color(44, 60, 76));
        bg.fillRect(tx + 4, ty + 3, tw - 8, 12);

        // glare across the screen
        bg.setColor(new Color(78, 100, 122));
        bg.drawLine(tx + 12, ty + 4, tx + 30, ty + 4);
        bg.drawLine(tx + 10, ty + 7, tx + 22, ty + 7);
        bg.drawLine(tx + 8, ty + 10, tx + 15, ty + 10);

        // standby light
        bg.setColor(new Color(60, 200, 100));
        bg.fillRect(tx + tw - 10, ty + th - 4, 2, 2);
    }

    // ---------------------------------------------------------------
    // STUDY DESK, COMPUTER AND CHAIR (top-left corner, touching both walls)
    // ---------------------------------------------------------------
    private void drawDesk(GreenfootImage bg)
    {
        int x = LEFT;     // touches the left wall
        int y = TOP;      // touches the top wall
        int w = 110;

        shadow(bg, x + 2, 93, w, 5);

        // DESK TOP AND FRONT EDGE
        box(bg, x, y, w, 38, new Color(166, 124, 86), new Color(68, 48, 34));
        box(bg, x, y + 37, w, 7, new Color(112, 78, 52), new Color(68, 48, 34));
        bg.setColor(new Color(186, 146, 108));
        bg.drawLine(x + 1, y + 1, x + w - 2, y + 1);

        // NOTEBOOK AND PAPER
        box(bg, 24, 56, 20, 24, new Color(238, 234, 222), new Color(160, 152, 136));
        bg.setColor(new Color(150, 170, 200));
        for (int ly = 61; ly < 78; ly += 4)
        {
            bg.drawLine(27, ly, 41, ly);
        }
        box(bg, 30, 60, 12, 16, new Color(70, 100, 140), new Color(40, 62, 92));

        // MONITOR
        box(bg, 52, 54, 42, 20, new Color(34, 36, 42), new Color(12, 12, 14));
        bg.setColor(new Color(92, 134, 162));
        bg.fillRect(55, 57, 36, 14);
        bg.setColor(new Color(142, 182, 204));
        bg.fillRect(58, 59, 14, 2);
        bg.fillRect(58, 63, 20, 2);
        bg.fillRect(58, 67, 10, 2);
        bg.setColor(new Color(40, 42, 46));
        bg.fillRect(70, 74, 6, 4);
        bg.fillRect(64, 78, 18, 2);

        // KEYBOARD AND MOUSE
        box(bg, 57, 81, 34, 6, new Color(212, 214, 220), new Color(120, 122, 130));
        bg.setColor(new Color(150, 152, 160));
        bg.drawLine(59, 84, 89, 84);
        box(bg, 96, 82, 5, 7, new Color(205, 206, 212), new Color(120, 122, 130));

        // DESK LAMP
        bg.setColor(new Color(50, 50, 56));
        bg.fillRect(110, 80, 9, 5);
        bg.drawLine(114, 80, 114, 66);
        bg.drawLine(114, 66, 108, 60);
        bg.setColor(new Color(238, 208, 110));
        bg.fillOval(103, 56, 12, 7);

        // OFFICE CHAIR (pulled out a little)
        bg.setColor(new Color(0, 0, 0, 40));
        bg.fillOval(59, 106, 30, 20);
        bg.setColor(new Color(58, 60, 68));
        bg.fillRect(58, 120, 32, 6);
        bg.setColor(new Color(78, 80, 90));
        bg.fillOval(60, 100, 28, 22);
        bg.setColor(new Color(102, 104, 114));
        bg.fillOval(64, 104, 20, 14);
        bg.setColor(new Color(30, 30, 34));
        bg.fillRect(56, 100, 3, 3);
        bg.fillRect(89, 100, 3, 3);
        bg.fillRect(56, 120, 3, 3);
        bg.fillRect(89, 120, 3, 3);
    }

    // ---------------------------------------------------------------
    // FLOOR PLANT (between desk and TV console)
    // ---------------------------------------------------------------
    private void drawPlant(GreenfootImage bg)
    {
        shadow(bg, 134, 92, 22, 4);

        // POT
        box(bg, 138, 80, 14, 12, new Color(176, 104, 72), new Color(110, 62, 42));
        box(bg, 136, 78, 18, 4, new Color(196, 124, 88), new Color(110, 62, 42));

        // LEAVES
        bg.setColor(new Color(64, 124, 70));
        bg.fillOval(132, 58, 12, 22);
        bg.fillOval(139, 50, 13, 28);
        bg.fillOval(146, 58, 12, 22);
        bg.fillOval(134, 66, 10, 12);
        bg.fillOval(148, 66, 10, 12);

        bg.setColor(new Color(96, 162, 96));
        bg.fillOval(142, 54, 5, 14);
        bg.fillOval(135, 62, 4, 10);
        bg.fillOval(150, 62, 4, 10);
    }

    // ---------------------------------------------------------------
    // NIGHTSTAND AND LAMP (next to the bed, touching the top wall)
    // ---------------------------------------------------------------
    private void drawNightstand(GreenfootImage bg)
    {
        int x = 338;

        shadow(bg, x + 2, 80, 32, 5);

        // LAMP
        bg.setColor(new Color(60, 60, 66));
        bg.fillRect(x + 11, 47, 10, 5);
        bg.fillRect(x + 15, 38, 2, 10);
        int[] sx = {x + 5, x + 27, x + 23, x + 9};
        int[] sy = {26, 26, 39, 39};
        bg.setColor(new Color(242, 228, 176));
        bg.fillPolygon(sx, sy, 4);
        bg.setColor(new Color(190, 170, 110));
        bg.drawLine(x + 5, 26, x + 27, 26);
        bg.drawLine(x + 5, 26, x + 9, 39);
        bg.drawLine(x + 27, 26, x + 23, 39);
        bg.drawLine(x + 9, 39, x + 23, 39);

        // TABLE TOP AND FRONT
        box(bg, x, 50, 32, 8, new Color(160, 118, 82), new Color(66, 46, 34));
        box(bg, x, 57, 32, 23, new Color(118, 84, 58), new Color(66, 46, 34));

        // DRAWERS
        box(bg, x + 4, 61, 24, 8, new Color(138, 100, 70), new Color(80, 56, 40));
        box(bg, x + 4, 70, 24, 8, new Color(138, 100, 70), new Color(80, 56, 40));
        bg.setColor(new Color(212, 186, 130));
        bg.fillRect(x + 13, 64, 6, 2);
        bg.fillRect(x + 13, 73, 6, 2);
    }

    // ---------------------------------------------------------------
    // BED (touching the right wall and the top wall)
    // ---------------------------------------------------------------
    private void drawBed(GreenfootImage bg)
    {
        int x = 374;      // 374 + 88 = 462 -> touches the right wall
        int y = TOP;      // touches the top wall
        int w = 88;
        int h = 152;

        shadow(bg, x + 2, y + h, w - 2, 5);

        // FRAME AND HEADBOARD
        box(bg, x, y, w, h, new Color(98, 68, 48), new Color(60, 42, 32));
        bg.setColor(new Color(76, 52, 38));
        bg.fillRect(x + 1, y + 1, w - 2, 7);
        bg.setColor(new Color(120, 86, 62));
        bg.drawLine(x + 2, y + 2, x + w - 3, y + 2);

        // MATTRESS AND SHEET
        box(bg, x + 5, y + 9, w - 10, h - 14, new Color(234, 230, 218), new Color(176, 170, 156));

        // PILLOWS
        box(bg, x + 9, y + 13, 32, 19, new Color(248, 246, 238), new Color(186, 182, 170));
        box(bg, x + 47, y + 13, 32, 19, new Color(248, 246, 238), new Color(186, 182, 170));
        bg.setColor(new Color(222, 218, 206));
        bg.drawLine(x + 13, y + 28, x + 37, y + 28);
        bg.drawLine(x + 51, y + 28, x + 75, y + 28);

        // BLUE STRIPED BLANKET
        int by = y + 44;
        int bh = h - 53;
        bg.setColor(new Color(96, 132, 174));
        bg.fillRect(x + 6, by, w - 12, bh);
        bg.setColor(new Color(118, 152, 192));
        for (int sy2 = by + 10; sy2 < by + bh - 4; sy2 += 16)
        {
            bg.fillRect(x + 6, sy2, w - 12, 8);
        }

        // FOLDED TOP EDGE OF THE BLANKET
        bg.setColor(new Color(236, 240, 246));
        bg.fillRect(x + 6, by - 3, w - 12, 5);
        bg.setColor(new Color(150, 180, 210));
        bg.drawLine(x + 6, by + 2, x + w - 7, by + 2);

        // BLANKET OUTLINE
        bg.setColor(new Color(62, 92, 128));
        bg.drawRect(x + 6, by - 3, w - 13, bh + 2);
    }

    // ---------------------------------------------------------------
    // WARDROBE (smaller, touching the left wall)
    // ---------------------------------------------------------------
    private void drawWardrobe(GreenfootImage bg)
    {
        int x = LEFT;
        int y = 214;
        int w = 54;
        int h = 86;

        shadow(bg, x + 2, y + h, w, 5);

        // FEET
        bg.setColor(new Color(60, 42, 32));
        bg.fillRect(x + 4, y + h - 3, 7, 4);
        bg.fillRect(x + w - 11, y + h - 3, 7, 4);

        // BODY AND TOP EDGE
        box(bg, x, y, w, h - 2, new Color(124, 88, 60), new Color(66, 46, 34));
        box(bg, x, y, w, 7, new Color(160, 118, 82), new Color(66, 46, 34));

        // TWO DOORS WITH PANELS
        box(bg, x + 3, y + 10, 23, h - 15, new Color(146, 106, 74), new Color(84, 58, 42));
        box(bg, x + 28, y + 10, 23, h - 15, new Color(146, 106, 74), new Color(84, 58, 42));
        bg.setColor(new Color(112, 78, 54));
        bg.drawRect(x + 7, y + 15, 14, 24);
        bg.drawRect(x + 32, y + 15, 14, 24);
        bg.drawRect(x + 7, y + 45, 14, 24);
        bg.drawRect(x + 32, y + 45, 14, 24);

        // HANDLES
        bg.setColor(new Color(214, 190, 134));
        bg.fillRect(x + 22, y + 40, 2, 7);
        bg.fillRect(x + 29, y + 40, 2, 7);
    }

    // ---------------------------------------------------------------
    // BOOKSHELF (right wall, lower area)
    // ---------------------------------------------------------------
    private void drawBookshelf(GreenfootImage bg)
    {
        int x = 424;      // 424 + 38 = 462 -> touches the right wall
        int y = 232;
        int w = 38;
        int h = 68;

        shadow(bg, x + 2, y + h, w - 2, 5);

        box(bg, x, y, w, h, new Color(124, 88, 60), new Color(66, 46, 34));
        bg.setColor(new Color(62, 44, 34));
        bg.fillRect(x + 3, y + 4, w - 6, h - 8);

        // SHELF BOARDS
        bg.setColor(new Color(124, 88, 60));
        bg.fillRect(x + 3, y + 25, w - 6, 3);
        bg.fillRect(x + 3, y + 46, w - 6, 3);

        // BOOKS (simple colored spines)
        Color[] spine = {
            new Color(176, 70, 60), new Color(70, 110, 160), new Color(230, 200, 100),
            new Color(80, 140, 90), new Color(210, 210, 200), new Color(130, 90, 150)
        };
        int[] tall = {17, 14, 16, 13, 15, 12};
        int[] shelfBottom = {y + 25, y + 46, y + h - 4};

        for (int s = 0; s < 3; s++)
        {
            int bx = x + 5;
            for (int b = 0; b < 7 && bx < x + w - 6; b++)
            {
                int idx = (b + s * 2) % 6;
                int bw = 3 + (b + s) % 2;
                bg.setColor(spine[idx]);
                bg.fillRect(bx, shelfBottom[s] - tall[idx], bw, tall[idx]);
                bg.setColor(new Color(0, 0, 0, 50));
                bg.drawLine(bx + bw - 1, shelfBottom[s] - tall[idx], bx + bw - 1, shelfBottom[s] - 1);
                bx += bw;
            }
        }
    }

    // ---------------------------------------------------------------
    // WALL DECORATIONS: two framed prints and a round clock
    // ---------------------------------------------------------------
    private void drawWallDecor(GreenfootImage bg)
    {
        // PRINT 1: SUNNY HILLS
        box(bg, 32, 12, 26, 24, new Color(98, 70, 50), new Color(60, 42, 32));
        bg.setColor(new Color(150, 192, 216));
        bg.fillRect(34, 14, 22, 20);
        bg.setColor(new Color(240, 212, 112));
        bg.fillOval(44, 17, 8, 8);
        int[] h1x = {34, 34, 38, 43, 48, 50, 50};
        int[] h1y = {33, 27, 24, 23, 26, 33, 33};
        bg.setColor(new Color(90, 148, 92));
        bg.fillPolygon(h1x, h1y, 7);
        int[] h2x = {42, 44, 48, 53, 55, 55};
        int[] h2y = {33, 28, 25, 25, 28, 33};
        bg.setColor(new Color(70, 124, 80));
        bg.fillPolygon(h2x, h2y, 6);
        bg.setColor(new Color(98, 70, 50));
        bg.drawRect(33, 13, 23, 21);

        // PRINT 2: MOUNTAINS
        box(bg, 68, 12, 26, 24, new Color(98, 70, 50), new Color(60, 42, 32));
        bg.setColor(new Color(228, 208, 178));
        bg.fillRect(70, 14, 22, 20);
        int[] mx = {70, 78, 84, 92, 92, 70};
        int[] my = {34, 20, 28, 22, 34, 34};
        bg.setColor(new Color(60, 104, 118));
        bg.fillPolygon(mx, my, 6);
        bg.setColor(new Color(240, 240, 236));
        bg.fillRect(76, 20, 4, 2);

        // ROUND WALL CLOCK ABOVE THE BED
        bg.setColor(new Color(70, 50, 38));
        bg.fillOval(405, 11, 26, 26);
        bg.setColor(new Color(246, 243, 233));
        bg.fillOval(408, 14, 20, 20);
        bg.setColor(new Color(60, 50, 44));
        bg.fillRect(417, 16, 2, 2);
        bg.fillRect(417, 30, 2, 2);
        bg.fillRect(410, 23, 2, 2);
        bg.fillRect(424, 23, 2, 2);
        bg.drawLine(418, 24, 418, 18);
        bg.drawLine(418, 24, 422, 26);
    }

    // ---------------------------------------------------------------
    // ENTRANCE: wall strip, doorway, and doormat at the bottom
    // ---------------------------------------------------------------
    private void drawEntrance(GreenfootImage bg)
    {
        // WALL STRIP ALONG THE BOTTOM
        bg.setColor(new Color(226, 219, 204));
        bg.fillRect(0, BOTTOM + 1, 480, 360 - BOTTOM);
        bg.setColor(new Color(238, 234, 224));
        bg.fillRect(0, BOTTOM + 1, 480, 3);
        bg.setColor(new Color(140, 112, 86));
        bg.drawLine(0, BOTTOM, 480, BOTTOM);

        // DOORWAY OPENING (the floor continues through it)
        bg.setColor(new Color(160, 124, 90));
        bg.fillRect(212, BOTTOM + 1, 56, 360 - BOTTOM);
        bg.setColor(new Color(90, 64, 46));
        bg.fillRect(212, BOTTOM + 1, 56, 2);

        // DOOR FRAME POSTS
        bg.setColor(new Color(118, 84, 56));
        bg.fillRect(207, BOTTOM - 4, 5, 17);
        bg.fillRect(268, BOTTOM - 4, 5, 17);
        bg.setColor(new Color(66, 46, 34));
        bg.drawRect(207, BOTTOM - 4, 4, 16);
        bg.drawRect(268, BOTTOM - 4, 4, 16);

        // DOORMAT
        box(bg, 216, 326, 48, 15, new Color(96, 110, 126), new Color(60, 72, 88));
        bg.setColor(new Color(130, 146, 162));
        bg.drawLine(220, 330, 259, 330);
        bg.drawLine(220, 334, 259, 334);
        bg.drawLine(220, 338, 259, 338);
    }
}