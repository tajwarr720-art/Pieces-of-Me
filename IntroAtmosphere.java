import greenfoot.*;
import java.util.Random;

/**
 * IntroAtmosphere - the moving "air" of the title screen.
 *
 * A full-screen transparent layer that draws:
 *   - twinkling stars in the sky
 *   - a soft pulsing glow where the two hillsides meet
 *   - TEN dim memory orbs: five green on the left (Bangladesh side) and
 *     five blue on the right (America side). They match the ten memories
 *     the player will collect, but they only drift here. Nothing is collected.
 *   - slowly rising golden dust
 *
 * It only DRAWS. It never touches GameProgress or any other class.
 */
public class IntroAtmosphere extends Actor
{
    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;

    private static final int STAR_COUNT = 46;
    private static final int DUST_COUNT = 34;
    private static final int ORB_COUNT = 10;

    // ORBS 0-4 = GREEN (left), ORBS 5-9 = BLUE (right)
    private static final int[] ORB_X = {46, 74, 128, 170, 204, 434, 406, 352, 310, 276};
    private static final int[] ORB_Y = {104, 196, 226, 196, 250, 104, 196, 226, 196, 250};

    private GreenfootImage canvas = new GreenfootImage(WIDTH, HEIGHT);
    private Random random = new Random(5);
    private int frame = 0;

    private int[] starX = new int[STAR_COUNT];
    private int[] starY = new int[STAR_COUNT];
    private int[] starSize = new int[STAR_COUNT];
    private double[] starPhase = new double[STAR_COUNT];

    private double[] dustX = new double[DUST_COUNT];
    private double[] dustY = new double[DUST_COUNT];
    private double[] dustRise = new double[DUST_COUNT];
    private double[] dustPhase = new double[DUST_COUNT];
    private int[] dustSize = new int[DUST_COUNT];

    public IntroAtmosphere()
    {
        Random stars = new Random(21);

        for (int i = 0; i < STAR_COUNT; i++)
        {
            starX[i] = 12 + stars.nextInt(WIDTH - 24);
            starY[i] = 10 + stars.nextInt(165);
            starPhase[i] = stars.nextDouble() * 6.28;
            starSize[i] = (i % 9 == 0) ? 3 : 1 + stars.nextInt(2);
        }

        for (int i = 0; i < DUST_COUNT; i++)
        {
            dustX[i] = random.nextInt(WIDTH);
            dustY[i] = 20 + random.nextInt(HEIGHT - 20);
            dustRise[i] = 0.12 + random.nextInt(28) / 100.0;
            dustPhase[i] = random.nextDouble() * 6.28;
            dustSize[i] = 1 + random.nextInt(2);
        }

        setImage(canvas);
    }

    public void act()
    {
        if (getWorld() == null)
            return;

        frame++;
        canvas.clear();

        // ORBS AND DUST FADE IN GENTLY AS THE SCREEN OPENS
        double reveal = clamp01((frame - 15) / 70.0);

        drawHorizonGlow();
        drawStars();
        drawOrbs(reveal);
        drawDust(reveal);

        setImage(canvas);
    }

    // ---------------------------------------------------------------
    // SOFT GLOW WHERE THE TWO SIDES MEET
    // ---------------------------------------------------------------
    private void drawHorizonGlow()
    {
        double pulse = 0.5 + 0.5 * Math.sin(frame * 0.035);

        for (int i = 0; i < 14; i++)
        {
            int rx = 170 - i * 11;
            int ry = (int) (rx * 0.28);

            canvas.setColor(new Color(255, 205, 120, alphaOf(3 + 2 * pulse)));
            canvas.fillOval(240 - rx, 248 - ry, rx * 2, ry * 2);
        }
    }

    // ---------------------------------------------------------------
    // TWINKLING STARS (the bigger ones get a small cross of light)
    // ---------------------------------------------------------------
    private void drawStars()
    {
        for (int i = 0; i < STAR_COUNT; i++)
        {
            double twinkle = 0.5 + 0.5 * Math.sin(frame * 0.04 + starPhase[i]);
            int alpha = alphaOf(80 + 160 * twinkle);

            canvas.setColor(new Color(255, 248, 225, alpha));
            canvas.fillRect(starX[i], starY[i], starSize[i], starSize[i]);

            if (starSize[i] == 3)
            {
                canvas.setColor(new Color(255, 248, 225, alpha / 2));
                canvas.fillRect(starX[i] - 3, starY[i] + 1, 9, 1);
                canvas.fillRect(starX[i] + 1, starY[i] - 3, 1, 9);
            }
        }
    }

    // ---------------------------------------------------------------
    // THE TEN MEMORY ORBS (dim, far away, gently bobbing)
    // ---------------------------------------------------------------
    private void drawOrbs(double reveal)
    {
        double strength = 0.7 * reveal;

        if (strength <= 0.0)
            return;

        for (int i = 0; i < ORB_COUNT; i++)
        {
            boolean green = i < 5;

            Color glow = green ? new Color(90, 225, 130) : new Color(100, 160, 255);
            Color body = green ? new Color(120, 235, 150) : new Color(130, 185, 255);
            Color core = green ? new Color(215, 255, 200) : new Color(220, 238, 255);

            // A SLOW WAVE OF BRIGHTNESS TRAVELS ACROSS THE ORBS
            double phase = i * 0.65;
            double pulse = 0.5 + 0.5 * Math.sin(frame * 0.05 - phase);

            int cx = ORB_X[i] + (int) Math.round(3 * Math.cos(frame * 0.021 + phase * 1.7));
            int cy = ORB_Y[i] + (int) Math.round(4 * Math.sin(frame * 0.03 + phase));

            int radius = 4 + (pulse > 0.7 ? 1 : 0);

            // SOFT HALO
            for (int k = 0; k < 4; k++)
            {
                int r = 16 - k * 3;

                canvas.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(),
                                          alphaOf((6 + 7 * pulse + 3 * k) * strength)));
                canvas.fillOval(cx - r, cy - r, r * 2, r * 2);
            }

            // THE ORB
            canvas.setColor(new Color(body.getRed(), body.getGreen(), body.getBlue(),
                                      alphaOf(235 * strength)));
            canvas.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

            canvas.setColor(new Color(core.getRed(), core.getGreen(), core.getBlue(),
                                      alphaOf(220 * strength)));
            canvas.fillOval(cx - 2, cy - 2, 4, 4);

            canvas.setColor(new Color(255, 255, 255, alphaOf(230 * strength)));
            canvas.fillRect(cx - 2, cy - 2, 2, 2);

            // GOLD RIM
            canvas.setColor(new Color(255, 214, 110, alphaOf(150 * strength)));
            canvas.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
        }
    }

    // ---------------------------------------------------------------
    // GOLDEN DUST RISING SLOWLY
    // ---------------------------------------------------------------
    private void drawDust(double reveal)
    {
        for (int i = 0; i < DUST_COUNT; i++)
        {
            dustY[i] -= dustRise[i];
            dustX[i] += Math.sin(frame * 0.02 + dustPhase[i]) * 0.25 + 0.05;

            if (dustY[i] < 20)
            {
                dustY[i] = HEIGHT + 5;
                dustX[i] = random.nextInt(WIDTH);
            }

            if (dustX[i] > WIDTH + 10)
                dustX[i] = -10;

            int alpha = (int) (60 + 90 * (0.5 + 0.5 * Math.sin(frame * 0.05 + dustPhase[i])));
            int px = (int) dustX[i];
            int py = (int) dustY[i];

            canvas.setColor(new Color(255, 220, 120, alphaOf(alpha * reveal / 4.0)));
            canvas.fillOval(px - 3, py - 3, dustSize[i] + 5, dustSize[i] + 5);

            canvas.setColor(new Color(255, 238, 170, alphaOf(alpha * reveal)));
            canvas.fillOval(px, py, dustSize[i], dustSize[i]);
        }
    }

    // ---------------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------------
    private double clamp01(double v)
    {
        if (v < 0) return 0;
        if (v > 1) return 1;
        return v;
    }

    // KEEPS EVERY ALPHA VALUE LEGAL (0 - 255)
    private int alphaOf(double value)
    {
        int a = (int) Math.round(value);

        if (a < 0) a = 0;
        if (a > 255) a = 255;

        return a;
    }
}