import greenfoot.*;
import java.util.Random;

/**
 * The glowing Memory Tree in the center of Becoming Myself.
 *
 * The trunk, branches and leaves are drawn once. Every frame only the golden
 * aura, the ground glow and the twinkling lights are redrawn on top, so the
 * tree stays cheap to animate. The glow gets stronger while a memory is being
 * revisited (it asks the world through getFocus()).
 *
 * Image size 280 x 250, placed at (240, 135), so its top-left corner is at
 * world (100, 10).
 */
public class MemoryTree extends Actor
{
    private static final int WIDTH = 280;
    private static final int HEIGHT = 250;
    private static final int ORIGIN_X = 100;   // world x of the image's left edge
    private static final int ORIGIN_Y = 10;    // world y of the image's top edge

    private static final int TWINKLES = 22;

    private GreenfootImage base;
    private GreenfootImage canvas = new GreenfootImage(WIDTH, HEIGHT);
    private int frame = 0;

    private int[] twinkleX = new int[TWINKLES];
    private int[] twinkleY = new int[TWINKLES];
    private double[] twinklePhase = new double[TWINKLES];

    public MemoryTree()
    {
        buildBase();
        drawFrame(0.0, 0.0);
    }

    public void act()
    {
        if (getWorld() == null)
            return;

        frame++;

        double focus = 0.0;

        if (getWorld() instanceof BecomingMyselfWorld)
            focus = ((BecomingMyselfWorld) getWorld()).getFocus();

        double pulse = 0.5 + 0.5 * Math.sin(frame * 0.04);
        drawFrame(pulse, focus);
    }

    // ---------------------------------------------------------------
    // ANIMATED PART
    // ---------------------------------------------------------------
    private void drawFrame(double pulse, double focus)
    {
        canvas.clear();

        // GOLDEN AURA BEHIND THE CANOPY
        for (int i = 0; i < 10; i++)
        {
            double t = i / 9.0;
            int rx = (int) (125 * (1.0 - t * 0.75));
            int ry = (int) (100 * (1.0 - t * 0.75));

            canvas.setColor(new Color(255, 205, 90,
                                      alphaOf(5 + 4 * pulse + 8 * focus)));
            canvas.fillOval(140 - rx, 110 - ry, rx * 2, ry * 2);
        }

        // GLOW ON THE GROUND AT THE ROOTS
        canvas.setColor(new Color(255, 215, 120, alphaOf(22 + 10 * pulse + 20 * focus)));
        canvas.fillOval(62, 226, 156, 24);

        // THE TREE ITSELF
        canvas.drawImage(base, 0, 0);

        // TWINKLING GOLDEN LIGHTS IN THE LEAVES
        for (int i = 0; i < TWINKLES; i++)
        {
            double a = 0.5 + 0.5 * Math.sin(frame * 0.07 + twinklePhase[i]);

            if (a > 0.45)
            {
                int alpha = alphaOf(255 * a);

                canvas.setColor(new Color(255, 230, 140, alpha / 3));
                canvas.fillOval(twinkleX[i] - 3, twinkleY[i] - 3, 7, 7);

                canvas.setColor(new Color(255, 245, 190, alpha));
                canvas.fillOval(twinkleX[i] - 1, twinkleY[i] - 1, 3, 3);
            }
        }

        setImage(canvas);
    }

    // ---------------------------------------------------------------
    // STATIC PART (drawn once)
    // ---------------------------------------------------------------
    private void buildBase()
    {
        base = new GreenfootImage(WIDTH, HEIGHT);

        drawBranches();
        drawTrunk();
        drawCanopy();
    }

    // ONE BRANCH REACHES TOWARD EACH MEMORY BUBBLE
    private void drawBranches()
    {
        for (int id = 0; id < MemoryBubble.MEMORY_COUNT; id++)
        {
            int endX = MemoryBubble.getSlotX(id) - ORIGIN_X;
            int endY = MemoryBubble.getSlotY(id) - ORIGIN_Y;

            // PULL BACK A LITTLE SO THE BRANCH STOPS NEXT TO THE BUBBLE
            int dirX = endX < 140 ? 1 : -1;
            endX += dirX * 14;

            int startY = Math.max(110, Math.min(200, endY - 30));

            drawBranch(140, startY, endX, endY);
        }
    }

    private void drawBranch(int x0, int y0, int x1, int y1)
    {
        int steps = 28;

        for (int i = 0; i <= steps; i++)
        {
            double t = i / (double) steps;

            int x = (int) (x0 + (x1 - x0) * t);
            int y = (int) (y0 + (y1 - y0) * t - Math.sin(Math.PI * t) * 16);

            int w = (int) Math.round(6 - 4 * t);
            if (w < 2) w = 2;

            base.setColor(new Color(96, 66, 44));
            base.fillOval(x - w / 2, y - w / 2, w, w);

            base.setColor(new Color(255, 205, 110, 120));
            base.fillOval(x - 1, y - w / 2, 2, 2);
        }
    }

    private void drawTrunk()
    {
        // MAIN TRUNK WITH FLARED ROOTS
        int[] xs = {96, 118, 126, 128, 122, 158, 152, 154, 162, 184, 140};
        int[] ys = {240, 226, 190, 150, 112, 112, 150, 190, 226, 240, 246};

        base.setColor(new Color(92, 62, 42));
        base.fillPolygon(xs, ys, xs.length);

        // SHADED RIGHT SIDE
        int[] sx = {140, 158, 152, 154, 162, 184, 140};
        int[] sy = {112, 112, 150, 190, 226, 240, 246};

        base.setColor(new Color(66, 44, 32, 170));
        base.fillPolygon(sx, sy, sx.length);

        // ROOTS SPREADING ALONG THE GROUND
        for (int i = 0; i <= 12; i++)
        {
            double t = i / 12.0;
            int w = (int) Math.round(7 - 4 * t);

            base.setColor(new Color(92, 62, 42));
            base.fillOval((int) (118 - 40 * t) - w / 2, (int) (228 + 18 * t) - w / 2, w, w);
            base.fillOval((int) (162 + 40 * t) - w / 2, (int) (228 + 18 * t) - w / 2, w, w);
        }

        // GOLDEN LIGHT RUNNING UP THE TRUNK
        base.setColor(new Color(255, 215, 120, 150));
        base.drawLine(138, 240, 139, 120);
        base.drawLine(142, 238, 141, 128);

        base.setColor(new Color(255, 235, 170, 90));
        base.drawLine(137, 238, 138, 130);
        base.drawLine(143, 236, 142, 136);
    }

    // THE LEAVES: EMERALD ON THE BANGLADESH SIDE, TEAL-BLUE ON THE AMERICA SIDE
    private void drawCanopy()
    {
        Random random = new Random(11);

        int centerX = 140;
        int centerY = 80;
        int radiusX = 84;
        int radiusY = 58;

        // PASS 1: DARK BODY OF THE CANOPY
        for (int i = 0; i < 120; i++)
        {
            int[] p = randomPointInCanopy(random, centerX, centerY, radiusX, radiusY);
            int size = 24 + random.nextInt(16);

            base.setColor(leafColor(p[0], 0.55));
            base.fillOval(p[0] - size / 2, p[1] - size / 2, size, size);
        }

        // PASS 2: LIGHTER LEAVES ON TOP
        for (int i = 0; i < 80; i++)
        {
            int[] p = randomPointInCanopy(random, centerX, centerY - 4, radiusX - 6, radiusY - 6);
            int size = 12 + random.nextInt(12);

            base.setColor(leafColor(p[0], 0.9));
            base.fillOval(p[0] - size / 2, p[1] - size / 2 - 2, size, size);
        }

        // PASS 3: GOLDEN HIGHLIGHTS
        for (int i = 0; i < 55; i++)
        {
            int[] p = randomPointInCanopy(random, centerX, centerY - 8, radiusX - 4, radiusY - 8);
            int size = 4 + random.nextInt(4);

            base.setColor(new Color(255, 220, 110, 190));
            base.fillOval(p[0] - size / 2, p[1] - size / 2, size, size);
        }

        // POSITIONS FOR THE ANIMATED TWINKLES
        for (int i = 0; i < TWINKLES; i++)
        {
            int[] p = randomPointInCanopy(random, centerX, centerY - 4, radiusX - 8, radiusY - 8);
            twinkleX[i] = p[0];
            twinkleY[i] = p[1];
            twinklePhase[i] = random.nextDouble() * 6.28;
        }
    }

    private int[] randomPointInCanopy(Random random, int cx, int cy, int rx, int ry)
    {
        double angle = random.nextDouble() * Math.PI * 2;
        double dist = Math.sqrt(random.nextDouble());

        return new int[] {
            cx + (int) (Math.cos(angle) * rx * dist),
            cy + (int) (Math.sin(angle) * ry * dist)
        };
    }

    // LEFT = EMERALD, RIGHT = TEAL-BLUE; brightness 0.55 (dark) to 0.9 (light)
    private Color leafColor(int x, double brightness)
    {
        double t = Math.max(0.0, Math.min(1.0, (x - 60) / 160.0));

        int red = (int) ((50 + 10 * t) * brightness + 20);
        int green = (int) ((160 - 30 * t) * brightness);
        int blue = (int) ((80 + 70 * t) * brightness);

        return new Color(Math.min(255, red), Math.min(255, green), Math.min(255, blue));
    }

    private int alphaOf(double value)
    {
        int a = (int) Math.round(value);

        if (a < 0) a = 0;
        if (a > 255) a = 255;

        return a;
    }
}