import greenfoot.*;
import java.util.Random;

/**
 * THE MOSQUE (OUTSIDE) - NIGHT SCENE
 *
 * Same layout, door position, exits and collision boxes as before
 * (Player.java still handles all walking and interaction), but with a
 * fully redrawn building:
 *
 *   - a central pointed-arch entrance (iwan) with a warm glowing doorway
 *   - one large teal dome on a drum with a gold finial and crescent,
 *     plus two smaller flanking domes
 *   - two slim minarets with balconies, pointed caps and crescents
 *   - pointed-arch windows with lattice, 8-pointed star medallions
 *     (the same star that is inlaid under the memory tree in World 3)
 *   - a night sky with stars and a crescent moon, lanterns, cypress trees
 *   - gentle animation: pulsing door light, lantern glow, twinkling stars
 *
 * EVERYTHING IS DRAWN IN CODE: NO IMAGE FILES ARE NEEDED.
 */
public class MosqueEntranceWorld extends World
{
    private GreenfootImage baseBackground;
    private int frame = 0;

    // Lantern positions (x, top of lamp head)
    private final int[][] lamps = {
        {40, 196}, {440, 196}, {160, 246}, {320, 246}
    };

    // Twinkling stars (filled while the sky is drawn)
    private int[][] twinkleStars = new int[8][2];

    public MosqueEntranceWorld()
    {
        super(480, 360, 1);

        baseBackground = drawBackground();
        setBackground(baseBackground);

        addObject(new Player(), 240, 300);
        addObject(new DialogueBox(), 240, 320);
        addObject(new AmericaMemoryCounter(), 75, 20);
    }

    // ---------------------------------------------------------------
    // GENTLE ANIMATION (door light, lanterns, stars)
    // ---------------------------------------------------------------
    public void act()
    {
        frame++;

        if (frame % 5 != 0)
            return;

        GreenfootImage image = new GreenfootImage(baseBackground);

        double pulse = 0.5 + 0.5 * Math.sin(frame * 0.045);

        // Warm light spilling out of the doorway
        image.setColor(new Color(255, 205, 120, (int) (14 + 22 * pulse)));
        image.fillOval(150, 238, 180, 62);
        image.setColor(new Color(255, 214, 140, (int) (18 + 26 * pulse)));
        image.fillOval(190, 244, 100, 36);

        // Lantern halos
        for (int i = 0; i < lamps.length; i++)
        {
            double f = 0.5 + 0.5 * Math.sin(frame * 0.09 + i * 1.9);
            int lx = lamps[i][0];
            int ly = lamps[i][1] + 6;

            image.setColor(new Color(255, 214, 120, (int) (22 + 22 * f)));
            image.fillOval(lx - 22, ly - 20, 44, 44);
            image.setColor(new Color(255, 230, 160, (int) (30 + 30 * f)));
            image.fillOval(lx - 10, ly - 9, 20, 20);
        }

        // Twinkling stars
        for (int i = 0; i < twinkleStars.length; i++)
        {
            double t = Math.sin(frame * 0.07 + i * 2.3);

            if (t > 0.3)
            {
                int sx = twinkleStars[i][0];
                int sy = twinkleStars[i][1];
                int a = (int) (110 + 140 * t);
                image.setColor(new Color(255, 250, 225, Math.min(255, a)));
                image.fillRect(sx - 1, sy, 4, 2);
                image.fillRect(sx, sy - 1, 2, 4);
            }
        }

        setBackground(image);
    }

    // ===============================================================
    // THE SCENE (drawn once)
    // ===============================================================
    private GreenfootImage drawBackground()
    {
        GreenfootImage bg = new GreenfootImage(480, 360);

        drawSky(bg);
        drawGround(bg);
        drawCypress(bg, 22, 232);
        drawCypress(bg, 458, 232);

        // Back to front
        drawFlankingDome(bg, 128);
        drawFlankingDome(bg, 352);
        drawMainDome(bg);
        drawBuildingBody(bg);
        drawIwan(bg);
        drawSideWindows(bg);
        drawMinaret(bg, 70);
        drawMinaret(bg, 410);

        drawSteps(bg);
        drawCourtyard(bg);
        drawRoad(bg);
        drawLamps(bg);

        return bg;
    }

    // ---------------------------------------------------------------
    // SKY
    // ---------------------------------------------------------------
    private Color skyAt(int y)
    {
        double t = Math.max(0.0, Math.min(1.0, y / 200.0));
        return new Color((int) (10 + 44 * t),
                         (int) (14 + 46 * t),
                         (int) (40 + 62 * t));
    }

    private void drawSky(GreenfootImage bg)
    {
        for (int y = 0; y < 360; y++)
        {
            bg.setColor(skyAt(y));
            bg.fillRect(0, y, 480, 1);
        }

        // Warm horizon haze
        for (int i = 0; i < 7; i++)
        {
            bg.setColor(new Color(255, 170, 110, 5 + i * 2));
            bg.fillOval(60 - i * 8, 120 + i * 9, 360 + i * 16, 130 - i * 8);
        }

        // Stars
        Random random = new Random(24);
        int twinkle = 0;

        for (int i = 0; i < 80; i++)
        {
            int sx = random.nextInt(480);
            int sy = random.nextInt(150);
            int b = 150 + random.nextInt(105);

            bg.setColor(new Color(b, b, Math.min(255, b + 15), 200));
            bg.fillRect(sx, sy, 1 + random.nextInt(2), 1);

            if (twinkle < twinkleStars.length && i % 9 == 0 &&
                (sx < 40 || sx > 100) && (sx < 390 || sx > 430))
            {
                twinkleStars[twinkle][0] = sx;
                twinkleStars[twinkle][1] = sy;
                twinkle++;
            }
        }

        while (twinkle < twinkleStars.length)
        {
            twinkleStars[twinkle][0] = 200 + twinkle * 11;
            twinkleStars[twinkle][1] = 6 + twinkle * 3;
            twinkle++;
        }

        // Crescent moon with a soft glow
        for (int i = 5; i >= 1; i--)
        {
            bg.setColor(new Color(240, 232, 200, 8));
            bg.fillOval(33 - 14 - i * 4, 40 - 14 - i * 4,
                        28 + i * 8, 28 + i * 8);
        }

        bg.setColor(new Color(244, 236, 205));
        bg.fillOval(19, 26, 28, 28);
        bg.setColor(skyAt(40));
        bg.fillOval(27, 22, 26, 26);
    }

    // ---------------------------------------------------------------
    // GROUND, LAWN, TREES
    // ---------------------------------------------------------------
    private void drawGround(GreenfootImage bg)
    {
        // Lawn behind the courtyard
        for (int y = 175; y < 240; y++)
        {
            double t = (y - 175) / 65.0;
            bg.setColor(new Color((int) (24 + 12 * t),
                                  (int) (42 + 14 * t),
                                  (int) (40 + 6 * t)));
            bg.fillRect(0, y, 480, 1);
        }

        // Courtyard paving
        for (int y = 235; y < 360; y++)
        {
            double t = (y - 235) / 125.0;
            bg.setColor(new Color((int) (98 - 18 * t),
                                  (int) (98 - 18 * t),
                                  (int) (108 - 16 * t)));
            bg.fillRect(0, y, 480, 1);
        }

        // Paving joints
        bg.setColor(new Color(70, 70, 82, 120));
        for (int y = 246; y < 360; y += 14)
            bg.drawLine(0, y, 479, y);

        for (int row = 0; row < 9; row++)
        {
            int offset = (row % 2) * 16;

            for (int x = offset; x < 480; x += 32)
                bg.drawLine(x, 246 + row * 14, x, 260 + row * 14);
        }

        // Walking path (warm sandstone)
        for (int y = 235; y < 360; y++)
        {
            double t = (y - 235) / 125.0;
            bg.setColor(new Color((int) (170 - 28 * t),
                                  (int) (160 - 28 * t),
                                  (int) (136 - 22 * t)));
            bg.fillRect(170, y, 140, 1);
        }

        bg.setColor(new Color(120, 110, 92));
        bg.drawLine(170, 235, 170, 359);
        bg.drawLine(310, 235, 310, 359);

        bg.setColor(new Color(128, 118, 98, 130));
        for (int y = 248; y < 360; y += 14)
            bg.drawLine(171, y, 309, y);

        for (int row = 0; row < 9; row++)
        {
            int offset = (row % 2) * 14;

            for (int x = 171 + offset; x < 310; x += 28)
                bg.drawLine(x, 248 + row * 14, x, 262 + row * 14);
        }

        // 8-pointed star inlaid in the path (echoes the memory tree plaza)
        bg.setColor(new Color(60, 130, 112, 150));
        drawStar8Flat(bg, 240, 284, 26, 0.5);
        bg.setColor(new Color(235, 205, 120, 170));
        drawStar8Flat(bg, 240, 284, 15, 0.5);
    }

    private void drawCypress(GreenfootImage bg, int cx, int baseY)
    {
        bg.setColor(new Color(18, 40, 34));
        bg.fillOval(cx - 12, baseY - 100, 24, 100);
        bg.setColor(new Color(26, 56, 46));
        bg.fillOval(cx - 8, baseY - 94, 14, 86);
        bg.setColor(new Color(36, 72, 58, 160));
        bg.fillOval(cx - 6, baseY - 86, 6, 60);
        bg.setColor(new Color(10, 24, 20, 140));
        bg.fillOval(cx - 14, baseY - 6, 28, 12);
    }

    // ---------------------------------------------------------------
    // DOMES
    // ---------------------------------------------------------------
    private void drawMainDome(GreenfootImage bg)
    {
        // Dome first, then the drum covers its lower half
        drawDome(bg, 240, 18, 100, 62);

        // Drum
        bg.setColor(new Color(214, 205, 180));
        bg.fillRect(190, 80, 100, 32);
        bg.setColor(new Color(196, 186, 160));
        bg.fillRect(262, 80, 28, 32);

        // Drum windows (small pointed arches, warm light)
        for (int i = 0; i < 5; i++)
        {
            int wx = 200 + i * 18;
            fillArch(bg, wx, wx + 10, 90, 106, new Color(255, 205, 120));
            drawArchOutline(bg, wx, wx + 10, 90, 106, new Color(150, 120, 60));
        }

        // Drum cornice
        bg.setColor(new Color(35, 100, 88));
        bg.fillRect(186, 76, 108, 5);
        bg.setColor(new Color(230, 195, 110));
        bg.drawLine(186, 76, 293, 76);
        bg.drawLine(186, 80, 293, 80);

        // Finial with crescent
        bg.setColor(new Color(235, 195, 100));
        bg.fillRect(239, 4, 2, 16);
        drawCrescent(bg, 240, 8, 7);
    }

    private void drawFlankingDome(GreenfootImage bg, int cx)
    {
        drawDome(bg, cx, 50, 48, 36);

        // Small drum
        bg.setColor(new Color(212, 203, 178));
        bg.fillRect(cx - 24, 86, 48, 22);
        bg.setColor(new Color(35, 100, 88));
        bg.fillRect(cx - 27, 84, 54, 4);
        bg.setColor(new Color(230, 195, 110));
        bg.drawLine(cx - 27, 84, cx + 26, 84);

        for (int i = 0; i < 3; i++)
        {
            int wx = cx - 17 + i * 12;
            fillArch(bg, wx, wx + 8, 96, 106, new Color(255, 205, 120));
        }

        bg.setColor(new Color(235, 195, 100));
        bg.fillRect(cx - 1, 40, 2, 12);
        drawCrescent(bg, cx, 44, 4);
    }

    /** A segmented teal dome whose widest point sits at topY + h. */
    private void drawDome(GreenfootImage bg, int cx, int topY, int w, int h)
    {
        int left = cx - w / 2;

        // Shadow
        bg.setColor(new Color(16, 66, 58));
        bg.fillOval(left, topY, w, h * 2);

        // Body
        bg.setColor(new Color(30, 104, 90));
        bg.fillOval(left + 2, topY + 1, w - 6, h * 2 - 4);

        // Light from the moon (upper left)
        bg.setColor(new Color(52, 138, 118));
        bg.fillOval(left + 6, topY + 4, (int) (w * 0.55), (int) (h * 1.3));
        bg.setColor(new Color(92, 176, 152, 140));
        bg.fillOval(left + 10, topY + 8, (int) (w * 0.22), (int) (h * 0.7));

        // Meridian ribs
        bg.setColor(new Color(14, 60, 52, 150));
        for (int i = 1; i <= 3; i++)
        {
            int rw = (int) (w * i / 4.2);
            bg.drawOval(cx - rw / 2, topY, rw, h * 2);
        }

        // Gold band at the base
        bg.setColor(new Color(230, 195, 110));
        bg.drawLine(left + 1, topY + h, left + w - 2, topY + h);
    }

    private void drawCrescent(GreenfootImage bg, int cx, int cy, int r)
    {
        bg.setColor(new Color(240, 202, 100));
        bg.fillOval(cx - r, cy - r, r * 2, r * 2);
        bg.setColor(skyAt(Math.max(0, cy)));
        bg.fillOval(cx - r + r / 2 + 1, cy - r + 1, r * 2 - 1, r * 2 - 2);
        bg.setColor(new Color(240, 202, 100));
        bg.fillRect(cx, cy + r - 1, 1, 2);
    }

    // ---------------------------------------------------------------
    // BUILDING BODY
    // ---------------------------------------------------------------
    private void drawBuildingBody(GreenfootImage bg)
    {
        // Wall (lit softly from the entrance, darker toward the outer edges)
        for (int x = 95; x < 385; x++)
        {
            double d = Math.abs(x - 240) / 145.0;
            bg.setColor(new Color((int) (232 - 26 * d),
                                  (int) (223 - 28 * d),
                                  (int) (196 - 30 * d)));
            bg.fillRect(x, 106, 1, 139);
        }

        // Stone courses
        bg.setColor(new Color(170, 160, 135, 60));
        for (int y = 122; y < 236; y += 12)
            bg.drawLine(95, y, 384, y);

        // Roof parapet with merlons
        for (int x = 95; x < 385; x += 12)
        {
            bg.setColor(new Color(224, 215, 188));
            bg.fillRect(x + 1, 98, 8, 9);
            bg.setColor(new Color(176, 166, 140));
            bg.fillRect(x + 7, 98, 2, 9);
        }

        // Cornice (teal band with gold lines)
        bg.setColor(new Color(35, 100, 88));
        bg.fillRect(92, 106, 296, 8);
        bg.setColor(new Color(232, 196, 108));
        bg.drawLine(92, 106, 387, 106);
        bg.drawLine(92, 113, 387, 113);

        // Frieze of small gold diamonds
        for (int x = 100; x < 380; x += 10)
        {
            bg.setColor(new Color(214, 176, 92));
            bg.fillPolygon(new int[]{x, x + 3, x, x - 3},
                           new int[]{118, 121, 124, 121}, 4);
        }

        // Base: teal tile band with gold diamonds
        bg.setColor(new Color(35, 100, 88));
        bg.fillRect(92, 228, 296, 17);
        bg.setColor(new Color(232, 196, 108));
        bg.drawLine(92, 228, 387, 228);

        for (int x = 98; x < 384; x += 14)
        {
            bg.setColor(new Color(20, 68, 60));
            bg.fillPolygon(new int[]{x, x + 5, x, x - 5},
                           new int[]{231, 236, 241, 236}, 4);
            bg.setColor(new Color(232, 196, 108));
            bg.fillRect(x - 1, 235, 2, 2);
        }

        // Grounding shadow
        bg.setColor(new Color(0, 0, 0, 60));
        bg.fillRect(92, 245, 296, 4);
    }

    // ---------------------------------------------------------------
    // CENTRAL ENTRANCE (IWAN) AND DOORWAY
    // ---------------------------------------------------------------
    private void drawIwan(GreenfootImage bg)
    {
        // Projecting panel
        bg.setColor(new Color(238, 230, 204));
        bg.fillRect(196, 112, 88, 133);
        bg.setColor(new Color(214, 204, 176));
        bg.fillRect(274, 112, 10, 133);
        bg.setColor(new Color(35, 100, 88));
        bg.drawRect(196, 112, 87, 132);

        // Gold edging
        bg.setColor(new Color(232, 196, 108));
        bg.drawLine(198, 114, 281, 114);
        bg.drawLine(198, 114, 198, 226);
        bg.drawLine(281, 114, 281, 226);

        // Star medallion above the arch
        bg.setColor(new Color(35, 100, 88));
        bg.fillOval(231, 112, 18, 18);
        bg.setColor(new Color(240, 202, 100));
        drawStar8(bg, 240, 121, 8);

        // Arch frame: teal, then gold, then white inner border
        fillArch(bg, 205, 275, 190, 245, new Color(35, 100, 88));
        fillArch(bg, 209, 271, 190, 245, new Color(232, 196, 108));
        fillArch(bg, 211, 269, 190, 245, new Color(246, 238, 214));

        // Glowing doorway (nested arches from dark amber to bright gold)
        for (int k = 0; k < 11; k++)
        {
            double t = k / 10.0;
            Color c = new Color((int) (120 + 135 * t),
                                (int) (74 + 148 * t),
                                (int) (38 + 100 * t));
            fillArch(bg, 215 + k * 2, 265 - k * 2, 190 - k, 245, c);
        }

        // Deeper hall seen through the door
        fillArch(bg, 228, 252, 202, 245, new Color(255, 232, 170));
        fillArch(bg, 232, 248, 206, 245, new Color(255, 244, 205));

        // Door frame detail
        drawArchOutline(bg, 215, 265, 190, 245, new Color(150, 110, 50));

        // Small lattice on the glow (adds depth to the door light)
        bg.setColor(new Color(190, 130, 60, 110));
        bg.drawLine(240, 150, 240, 244);
        bg.drawLine(222, 205, 258, 205);
    }

    private void drawSideWindows(GreenfootImage bg)
    {
        drawWindowBay(bg, 140);
        drawWindowBay(bg, 340);
    }

    private void drawWindowBay(GreenfootImage bg, int cx)
    {
        // Star medallion
        bg.setColor(new Color(35, 100, 88));
        bg.fillOval(cx - 10, 120, 20, 20);
        bg.setColor(new Color(240, 202, 100));
        drawStar8(bg, cx, 130, 8);

        // Frame
        fillArch(bg, cx - 24, cx + 24, 188, 222, new Color(35, 100, 88));
        fillArch(bg, cx - 21, cx + 21, 188, 222, new Color(232, 196, 108));
        fillArch(bg, cx - 19, cx + 19, 188, 222, new Color(246, 238, 214));

        // Glass (warm light from within)
        for (int k = 0; k < 7; k++)
        {
            double t = k / 6.0;
            Color c = new Color((int) (150 + 105 * t),
                                (int) (98 + 114 * t),
                                (int) (48 + 80 * t));
            fillArch(bg, cx - 17 + k * 2, cx + 17 - k * 2,
                     188 - k, 222, c);
        }

        // Lattice
        bg.setColor(new Color(120, 80, 36, 190));
        bg.drawLine(cx, 160, cx, 221);
        bg.drawLine(cx - 15, 196, cx + 15, 196);
        bg.drawLine(cx - 15, 208, cx + 15, 208);
        bg.drawLine(cx - 15, 188, cx, 172);
        bg.drawLine(cx + 15, 188, cx, 172);

        // Sill
        bg.setColor(new Color(176, 160, 124));
        bg.fillRect(cx - 24, 222, 48, 5);
        bg.setColor(new Color(232, 196, 108));
        bg.drawLine(cx - 24, 222, cx + 23, 222);
    }

    // ---------------------------------------------------------------
    // MINARETS (collision box in Player.java: x 55-85 / 395-425)
    // ---------------------------------------------------------------
    private void drawMinaret(GreenfootImage bg, int cx)
    {
        // Plinth
        bg.setColor(new Color(186, 176, 150));
        bg.fillRect(cx - 15, 226, 30, 19);
        bg.setColor(new Color(35, 100, 88));
        bg.fillRect(cx - 15, 224, 30, 3);

        // Main shaft
        bg.setColor(new Color(232, 223, 196));
        bg.fillRect(cx - 10, 122, 20, 104);
        bg.setColor(new Color(204, 194, 166));
        bg.fillRect(cx + 3, 122, 7, 104);
        bg.setColor(new Color(246, 240, 218, 150));
        bg.fillRect(cx - 9, 122, 3, 104);

        // Tile bands
        int[] bands = {148, 190};
        for (int i = 0; i < bands.length; i++)
        {
            bg.setColor(new Color(35, 100, 88));
            bg.fillRect(cx - 10, bands[i], 20, 4);
            bg.setColor(new Color(232, 196, 108));
            bg.drawLine(cx - 10, bands[i], cx + 9, bands[i]);
        }

        // Slit windows with glow
        int[] slits = {128, 160, 204};
        for (int i = 0; i < slits.length; i++)
        {
            int y = slits[i];
            fillArch(bg, cx - 3, cx + 3, y + 4, y + 16,
                     new Color(255, 210, 125));
            drawArchOutline(bg, cx - 3, cx + 3, y + 4, y + 16,
                            new Color(130, 100, 50));
        }

        // Lower balcony
        bg.setColor(new Color(214, 204, 176));
        bg.fillRect(cx - 17, 116, 34, 6);
        bg.setColor(new Color(35, 100, 88));
        bg.fillRect(cx - 17, 122, 34, 3);
        bg.setColor(new Color(232, 196, 108));
        bg.drawLine(cx - 17, 116, cx + 16, 116);

        // Railing
        bg.setColor(new Color(60, 60, 66));
        for (int x = cx - 15; x <= cx + 15; x += 5)
            bg.drawLine(x, 106, x, 115);

        bg.drawLine(cx - 16, 106, cx + 15, 106);

        // Upper shaft
        bg.setColor(new Color(232, 223, 196));
        bg.fillRect(cx - 7, 80, 14, 26);
        bg.setColor(new Color(204, 194, 166));
        bg.fillRect(cx + 2, 80, 5, 26);

        fillArch(bg, cx - 3, cx + 3, 90, 102, new Color(255, 210, 125));

        // Upper balcony
        bg.setColor(new Color(214, 204, 176));
        bg.fillRect(cx - 11, 76, 22, 5);
        bg.setColor(new Color(35, 100, 88));
        bg.fillRect(cx - 11, 81, 22, 2);

        // Pointed cap (teal)
        bg.setColor(new Color(22, 82, 72));
        bg.fillOval(cx - 9, 56, 18, 22);
        bg.setColor(new Color(40, 118, 102));
        bg.fillOval(cx - 7, 58, 10, 16);
        bg.setColor(new Color(22, 82, 72));
        bg.fillPolygon(new int[]{cx, cx - 4, cx + 4},
                       new int[]{44, 62, 62}, 3);

        // Finial and crescent (kept below the memory counter box)
        bg.setColor(new Color(235, 195, 100));
        bg.fillRect(cx, 40, 1, 10);
        drawCrescent(bg, cx, 40, 4);
    }

    // ---------------------------------------------------------------
    // ENTRANCE STEPS, COURTYARD DETAILS, ROAD, LANTERNS
    // ---------------------------------------------------------------
    private void drawSteps(GreenfootImage bg)
    {
        bg.setColor(new Color(214, 204, 176));
        bg.fillRect(200, 240, 80, 5);
        bg.setColor(new Color(196, 186, 158));
        bg.fillRect(194, 245, 92, 5);
        bg.setColor(new Color(176, 166, 140));
        bg.fillRect(188, 250, 104, 5);

        bg.setColor(new Color(255, 214, 140, 70));
        bg.fillRect(206, 240, 68, 3);
        bg.setColor(new Color(120, 110, 90));
        bg.drawLine(200, 245, 279, 245);
        bg.drawLine(194, 250, 285, 250);
        bg.drawLine(188, 255, 291, 255);

        // Warm light on the ground in front of the door
        for (int i = 0; i < 5; i++)
        {
            bg.setColor(new Color(255, 205, 120, 10));
            bg.fillOval(180 - i * 8, 250 - i * 3, 120 + i * 16, 50 + i * 8);
        }
    }

    private void drawCourtyard(GreenfootImage bg)
    {
        // Low hedges along the lawn edge
        for (int x = 0; x < 480; x += 22)
        {
            if (x > 70 && x < 410)
                continue;

            bg.setColor(new Color(20, 50, 40));
            bg.fillOval(x, 226, 26, 16);
            bg.setColor(new Color(30, 68, 54));
            bg.fillOval(x + 3, 226, 14, 8);
        }
    }

    private void drawRoad(GreenfootImage bg)
    {
        // Road leading back to the neighborhood
        bg.setColor(new Color(58, 58, 64));
        bg.fillRect(185, 320, 110, 40);

        bg.setColor(new Color(190, 180, 145));
        bg.fillRect(180, 320, 5, 40);
        bg.fillRect(295, 320, 5, 40);

        bg.setColor(new Color(225, 215, 180));
        bg.fillRect(237, 330, 6, 15);

        // Exit marker
        bg.setColor(new Color(255, 214, 110, 170));
        bg.drawOval(220, 325, 40, 25);
        bg.drawOval(221, 326, 38, 23);
    }

    private void drawLamps(GreenfootImage bg)
    {
        for (int i = 0; i < lamps.length; i++)
        {
            int lx = lamps[i][0];
            int ly = lamps[i][1];

            // Pool of light on the ground
            bg.setColor(new Color(255, 214, 130, 28));
            bg.fillOval(lx - 26, ly + 36, 52, 16);

            // Post
            bg.setColor(new Color(40, 40, 48));
            bg.fillRect(lx - 1, ly + 10, 3, 34);
            bg.fillRect(lx - 4, ly + 42, 9, 3);

            // Lantern head
            bg.setColor(new Color(60, 54, 44));
            bg.fillPolygon(new int[]{lx - 6, lx + 6, lx + 3, lx - 3},
                           new int[]{ly + 1, ly + 1, ly - 3, ly - 3}, 4);
            bg.setColor(new Color(255, 218, 130));
            bg.fillRect(lx - 4, ly + 2, 9, 9);
            bg.setColor(new Color(255, 245, 205));
            bg.fillRect(lx - 2, ly + 4, 5, 5);
            bg.setColor(new Color(60, 54, 44));
            bg.drawRect(lx - 5, ly + 1, 10, 10);
        }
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

        // Left side: circle centred on the right spring point
        for (int i = 0; i <= steps; i++)
        {
            double a = Math.toRadians(180 - 60.0 * i / steps);
            xs[p] = (int) Math.round(x2 + w * Math.cos(a));
            ys[p] = (int) Math.round(springY - w * Math.sin(a));
            p++;
        }

        // Right side: circle centred on the left spring point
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
        drawStar8Flat(bg, cx, cy, r, 1.0);
    }

    private void drawStar8Flat(GreenfootImage bg, int cx, int cy,
                               int r, double squash)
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
                ys[i] = cy + (int) Math.round(r * 1.2 * Math.sin(a) * squash);
            }

            bg.fillPolygon(xs, ys, 4);
        }
    }
}