import greenfoot.*;

/**
 * Full-screen golden flash.
 *
 * Timeline (about 60 frames per second):
 *   A. concentrated glow appears and grows
 *   B. three pulses (the whole screen brightens at each peak)
 *   C. the light expands until the screen is completely gold
 *   D. brief hold, then the light fades away
 *
 * AmericaPuzzleTransition asks isFullyCovered() so it can swap the scene
 * while the screen is solid gold, and isFinished() to know when it is over.
 */
public class GoldenFlash extends Actor
{
    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;
    private static final int CENTER_X = 240;
    private static final int CENTER_Y = 180;

    private static final int GROW_END = 45;
    private static final int PULSE_LENGTH = 40;
    private static final int PULSE_END = GROW_END + PULSE_LENGTH * 3;
    private static final int FILL_END = PULSE_END + 60;
    private static final int HOLD_END = FILL_END + 12;
    private static final int FADE_END = HOLD_END + 70;

    private GreenfootImage canvas = new GreenfootImage(WIDTH, HEIGHT);
    private int frame = 0;
    private boolean fullyCovered = false;
    private boolean finished = false;

    public GoldenFlash()
    {
        setImage(canvas);
    }

    // TRUE once the whole screen is solid gold
    public boolean isFullyCovered()
    {
        return fullyCovered;
    }

    // TRUE once the flash has faded away completely
    public boolean isFinished()
    {
        return finished;
    }

    public void act()
    {
        if (finished || getWorld() == null)
            return;

        frame++;

        int radius;
        double intensity;
        double wash;    // 0 = no gold over the whole screen, 1 = solid gold
        double rays;    // strength of the light rays

        if (frame <= GROW_END)
        {
            // A. CONCENTRATED GLOW
            double p = easeOut(frame / (double) GROW_END);
            radius = 12 + (int) (50 * p);
            intensity = p;
            wash = 0;
            rays = 0.3 * p;
        }
        else if (frame <= PULSE_END)
        {
            // B. THREE PULSES
            int f = frame - GROW_END;
            double p = (f % PULSE_LENGTH) / (double) PULSE_LENGTH;
            double wave = Math.sin(Math.PI * p);

            radius = 62 + (int) (f * 0.7) + (int) (55 * wave);
            intensity = 0.75 + 0.25 * wave;
            wash = 0.30 * wave * wave;
            rays = 0.5 + 0.5 * wave;
        }
        else if (frame <= FILL_END)
        {
            // C. EXPAND TO FILL THE SCREEN
            double p = (frame - PULSE_END) / (double) (FILL_END - PULSE_END);

            radius = 146 + (int) (300 * p);
            intensity = 0.75 + 0.25 * p;
            wash = p * p;
            rays = 1.0 - 0.3 * p;
        }
        else if (frame <= HOLD_END)
        {
            // D1. SOLID GOLD
            radius = 446;
            intensity = 1.0;
            wash = 1.0;
            rays = 0.7;
        }
        else
        {
            // D2. FADE AWAY
            double g = (frame - HOLD_END) / (double) (FADE_END - HOLD_END);
            if (g > 1.0) g = 1.0;

            radius = 446 - (int) (330 * g);
            intensity = 1.0 - g;
            wash = 1.0 - g * g;
            rays = 0.7 * (1.0 - g);
        }

        drawFrame(radius, intensity, wash, rays);

        if (frame >= FILL_END)
            fullyCovered = true;

        if (frame >= FADE_END)
        {
            finished = true;
            getWorld().removeObject(this);
        }
    }

    private void drawFrame(int radius, double intensity,
                           double wash, double rays)
    {
        canvas.clear();

        // GOLD OVER THE WHOLE SCREEN
        if (wash > 0)
        {
            canvas.setColor(new Color(255, 226, 120, alphaOf(wash * 255)));
            canvas.fillRect(0, 0, WIDTH, HEIGHT);
        }

        // SOFT GLOW: stacked circles, gold at the edge, white-gold in the middle
        int layers = 36;

        for (int i = 0; i < layers; i++)
        {
            double t = i / (double) (layers - 1);

            int r = (int) Math.round(radius * (1.0 - t * 0.92));
            if (r < 1)
                r = 1;

            int green = 190 + (int) (60 * t);
            int blue = 40 + (int) (190 * t * t);
            int alpha = alphaOf(intensity * 26);

            if (alpha > 0)
            {
                canvas.setColor(new Color(255, green, blue, alpha));
                canvas.fillOval(CENTER_X - r, CENTER_Y - r, r * 2, r * 2);
            }
        }

        // LIGHT RAYS
        if (rays > 0)
        {
            int rayAlpha = alphaOf(55 * rays * intensity);
            int rayCount = 14;
            int length = (int) (radius * 1.5) + 60;
            double rotation = frame * 0.012;

            canvas.setColor(new Color(255, 240, 170, rayAlpha));

            for (int k = 0; k < rayCount; k++)
            {
                double angle = rotation + k * (2 * Math.PI / rayCount);
                double half = 0.05;

                int[] xs = {
                    CENTER_X,
                    CENTER_X + (int) (Math.cos(angle - half) * length),
                    CENTER_X + (int) (Math.cos(angle + half) * length)
                };
                int[] ys = {
                    CENTER_Y,
                    CENTER_Y + (int) (Math.sin(angle - half) * length),
                    CENTER_Y + (int) (Math.sin(angle + half) * length)
                };

                canvas.fillPolygon(xs, ys, 3);
            }
        }

        // SPARKLES
        int sparkles = (int) (22 * intensity);

        for (int i = 0; i < sparkles; i++)
        {
            double angle = Greenfoot.getRandomNumber(360) * Math.PI / 180.0;
            int distance = Greenfoot.getRandomNumber(Math.max(1, radius));
            int size = 2 + Greenfoot.getRandomNumber(3);

            int x = CENTER_X + (int) (Math.cos(angle) * distance);
            int y = CENTER_Y + (int) (Math.sin(angle) * distance);

            canvas.setColor(new Color(255, 250, 210,
                                      140 + Greenfoot.getRandomNumber(100)));
            canvas.fillOval(x, y, size, size);
        }

        setImage(canvas);
    }

    private double easeOut(double p)
    {
        return 1.0 - (1.0 - p) * (1.0 - p);
    }

    private int alphaOf(double value)
    {
        int a = (int) Math.round(value);

        if (a < 0) a = 0;
        if (a > 255) a = 255;

        return a;
    }
}