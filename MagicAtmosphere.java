import greenfoot.*;

/**
 * A full-screen transparent layer that holds the "air" of Becoming Myself:
 *   - slowly drifting golden particles
 *   - a soft dark tint that fades in while a memory is being revisited
 *     (so the glowing bubble and the tree stand out)
 */
public class MagicAtmosphere extends Actor
{
    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;
    private static final int COUNT = 38;

    private GreenfootImage canvas = new GreenfootImage(WIDTH, HEIGHT);
    private int frame = 0;

    private double[] x = new double[COUNT];
    private double[] y = new double[COUNT];
    private double[] rise = new double[COUNT];
    private double[] phase = new double[COUNT];
    private int[] size = new int[COUNT];

    public MagicAtmosphere()
    {
        for (int i = 0; i < COUNT; i++)
        {
            x[i] = Greenfoot.getRandomNumber(WIDTH);
            y[i] = 40 + Greenfoot.getRandomNumber(HEIGHT - 40);
            rise[i] = 0.10 + Greenfoot.getRandomNumber(25) / 100.0;
            phase[i] = Greenfoot.getRandomNumber(628) / 100.0;
            size[i] = 2 + Greenfoot.getRandomNumber(2);
        }

        setImage(canvas);
    }

    public void act()
    {
        if (getWorld() == null)
            return;

        frame++;
        canvas.clear();

        // DARKEN THE SCENE WHILE A MEMORY IS PLAYING
        double focus = 0.0;

        if (getWorld() instanceof BecomingMyselfWorld)
            focus = ((BecomingMyselfWorld) getWorld()).getFocus();

        if (focus > 0.01)
        {
            canvas.setColor(new Color(6, 8, 26, (int) (focus * 95)));
            canvas.fillRect(0, 0, WIDTH, HEIGHT);
        }

        // GOLDEN PARTICLES
        for (int i = 0; i < COUNT; i++)
        {
            y[i] -= rise[i];
            x[i] += Math.sin(frame * 0.02 + phase[i]) * 0.25 + 0.05;

            if (y[i] < 30)
            {
                y[i] = HEIGHT + 5;
                x[i] = Greenfoot.getRandomNumber(WIDTH);
            }

            if (x[i] > WIDTH + 10)
                x[i] = -10;

            int alpha = (int) (70 + 110 * (0.5 + 0.5 * Math.sin(frame * 0.05 + phase[i])));
            int px = (int) x[i];
            int py = (int) y[i];

            canvas.setColor(new Color(255, 220, 120, alpha / 4));
            canvas.fillOval(px - 3, py - 3, size[i] + 5, size[i] + 5);

            canvas.setColor(new Color(255, 240, 170, alpha));
            canvas.fillOval(px, py, size[i], size[i]);
        }

        setImage(canvas);
    }
}