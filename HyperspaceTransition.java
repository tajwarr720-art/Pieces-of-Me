import greenfoot.*;
import java.util.Random;

public class HyperspaceTransition extends Actor
{
    private static final int WIDTH = 480;
    private static final int HEIGHT = 360;

    // TIMELINE OF THE DEPARTURE (in frames, about 60 per second)
    private static final int DARKEN_LENGTH = 70;
    private static final int CAR_MOVE_START = 25;
    private static final int CAR_MOVE_LENGTH = 90;
    private static final int STARS_START = 60;
    private static final int JUMP = 280;
    private static final int FLASH_START = 290;
    private static final int FLASH_FULL = 316;
    private static final int SWITCH_WORLD = 320;

    // TIMELINE OF THE ARRIVAL
    private static final int ARRIVAL_LENGTH = 85;

    private static final int STAR_COUNT = 170;
    private static final int RING_COUNT = 10;

    private boolean arriving;
    private boolean started = false;
    private int frame = 0;

    private ParkedCar car;
    private GreenfootImage carBase;
    private int carStartX;
    private int carStartY;

    private GreenfootImage canvas = new GreenfootImage(WIDTH, HEIGHT);
    private Random random = new Random(11);

    private double[] starAngle = new double[STAR_COUNT];
    private double[] starRadius = new double[STAR_COUNT];
    private double[] starTone = new double[STAR_COUNT];
    private double[] ringRadius = new double[RING_COUNT];

    // DEPARTING: pass the parked car that the player just got into
    public HyperspaceTransition(ParkedCar car)
    {
        this.arriving = false;
        this.car = car;
        this.carBase = ParkedCar.createCarImage();
        this.carStartX = car.getX();
        this.carStartY = car.getY();

        createStars(70);
        setImage(canvas);
    }

    // ARRIVING: no car needed
    public HyperspaceTransition()
    {
        this.arriving = true;

        createStars(300);
        setImage(canvas);
    }

    public void act()
    {
        if (arriving)
            actArriving();
        else
            actDeparting();
    }

    // ---------------------------------------------------------------
    // DEPARTURE
    // ---------------------------------------------------------------
    private void actDeparting()
    {
        if (!started)
        {
            started = true;
            startDeparture();
        }

        frame++;
        canvas.clear();

        double dark = ease(clamp(frame / (double) DARKEN_LENGTH));
        double lin = clamp((frame - STARS_START) / (double) (JUMP - STARS_START));
        double carMove = ease(clamp((frame - CAR_MOVE_START) / (double) CAR_MOVE_LENGTH));

        // CAMERA SHAKE
        double shake = 0.4 + 2.6 * lin;
        if (frame > JUMP)
            shake += 4.5;
        if (frame < 20)
            shake = 0;
        int shakeX = (int) Math.round((random.nextDouble() - 0.5) * 2 * shake);
        int shakeY = (int) Math.round((random.nextDouble() - 0.5) * 2 * shake);

        int cx = WIDTH / 2 + shakeX;
        int cy = HEIGHT / 2 + shakeY;

        // 1. DARK SCREEN
        canvas.setColor(new Color(5, 7, 18, (int) (255 * dark)));
        canvas.fillRect(0, 0, WIDTH, HEIGHT);

        // 2. GLOW, RINGS, STARS
        if (frame > STARS_START - 20)
            drawGlow(cx, cy, lin);

        if (lin > 0.08)
            updateAndDrawRings(cx, cy, lin);

        if (frame > STARS_START - 25)
        {
            double speed = 1 + 13 * Math.pow(lin, 2.4);
            if (frame > JUMP)
                speed += (frame - JUMP) * 0.9;

            double starFade = clamp((frame - (STARS_START - 25)) / 30.0);
            double tail = 2 + 3 * lin;
            drawStars(speed, tail, starFade, lin, cx, cy);
        }

        // 3. THE CAR
        double carX = carStartX + (WIDTH / 2 - carStartX) * carMove + shakeX * 0.6;
        double carY = carStartY + (HEIGHT / 2 - carStartY) * carMove + shakeY * 0.6;

        double scale = 1.0 - 0.30 * ease(lin);
        if (frame > JUMP)
            scale -= 0.20 * clamp((frame - JUMP) / (double) (FLASH_FULL - JUMP));

        drawCar((int) Math.round(carX), (int) Math.round(carY), scale, lin);

        // 4. THE WHITE FLASH
        if (frame >= FLASH_START)
        {
            double f = clamp((frame - FLASH_START) / (double) (FLASH_FULL - FLASH_START));
            canvas.setColor(new Color(255, 255, 255, (int) (255 * f * f)));
            canvas.fillRect(0, 0, WIDTH, HEIGHT);
        }

        // 5. LOAD THE NEW WORLD
        if (frame >= SWITCH_WORLD)
        {
            Greenfoot.setWorld(new PCTIWorld());
        }
    }

    // THE PLAYER GETS IN: REMOVE THE PLAYER AND THE PARKED CAR
    private void startDeparture()
    {
        World world = getWorld();

        java.util.List<Player> players = world.getObjects(Player.class);
        for (int i = 0; i < players.size(); i++)
            world.removeObject(players.get(i));

        java.util.List<DialogueBox> boxes = world.getObjects(DialogueBox.class);
        for (int i = 0; i < boxes.size(); i++)
            boxes.get(i).hideMessage();

        if (car != null && car.getWorld() != null)
            world.removeObject(car);

        // OPTIONAL SOUND (sounds/hyperspace.wav). The game works without it.
        try
        {
            Greenfoot.playSound("hyperspace.wav");
        }
        catch (Exception e)
        {
            // no sound file found, skip it
        }
    }

    // ---------------------------------------------------------------
    // ARRIVAL
    // ---------------------------------------------------------------
    private void actArriving()
    {
        frame++;
        canvas.clear();

        double white = 1 - ease(clamp(frame / 62.0));
        canvas.setColor(new Color(255, 255, 255, (int) (255 * white)));
        canvas.fillRect(0, 0, WIDTH, HEIGHT);

        double starFade = 1 - clamp(frame / 55.0);
        if (starFade > 0)
        {
            double speed = 1 + 28 * (1 - ease(clamp(frame / 50.0)));
            drawStars(speed, 5, starFade, 1.0, WIDTH / 2, HEIGHT / 2);
        }

        if (frame >= ARRIVAL_LENGTH)
            getWorld().removeObject(this);
    }

    // ---------------------------------------------------------------
    // DRAWING PIECES
    // ---------------------------------------------------------------
    private void drawGlow(int cx, int cy, double lin)
    {
        for (int k = 0; k < 6; k++)
        {
            int radius = (int) ((10 + k * 14) * (0.7 + lin * 1.6));
            int alpha = (int) (8 + 16 * lin);

            canvas.setColor(new Color(150, 200, 255, alpha));
            canvas.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        }

        if (lin > 0.7)
        {
            int core = (int) (8 + 30 * (lin - 0.7));
            canvas.setColor(new Color(235, 245, 255, 70));
            canvas.fillOval(cx - core, cy - core, core * 2, core * 2);
        }
    }

    private void updateAndDrawRings(int cx, int cy, double lin)
    {
        if (frame % 14 == 0)
        {
            for (int i = 0; i < RING_COUNT; i++)
            {
                if (ringRadius[i] <= 0)
                {
                    ringRadius[i] = 6;
                    break;
                }
            }
        }

        for (int i = 0; i < RING_COUNT; i++)
        {
            if (ringRadius[i] <= 0)
                continue;

            double r = ringRadius[i] * (1.045 + 0.04 * lin) + 1.2;

            if (r > 360)
            {
                ringRadius[i] = 0;
                continue;
            }

            ringRadius[i] = r;

            int alpha = (int) (170 * (1 - r / 360.0) * Math.min(1.0, r / 25.0));
            int radius = (int) r;

            canvas.setColor(new Color(150, 205, 255, Math.max(0, alpha)));
            canvas.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
            canvas.drawOval(cx - radius - 1, cy - radius - 1, radius * 2 + 2, radius * 2 + 2);
        }
    }

    private void drawStars(double speed, double tailLength, double fade,
                           double blueMix, int cx, int cy)
    {
        for (int i = 0; i < STAR_COUNT; i++)
        {
            double r = starRadius[i];
            double step = (r * 0.02 + 0.3) * speed;
            double head = r + step;
            double tail = Math.max(0, head - Math.min(head, step * tailLength));

            double cos = Math.cos(starAngle[i]);
            double sin = Math.sin(starAngle[i]);

            double mix = clamp(0.25 * starTone[i] + 0.75 * blueMix);
            int red = (int) (242 - 132 * mix);
            int green = (int) (247 - 82 * mix);
            int blue = 255;

            double baseAlpha = 255 * fade * Math.min(1.0, head / 45.0);

            double[] from = {0.0, 0.45, 0.8};
            double[] to = {0.45, 0.8, 1.0};
            double[] bright = {0.25, 0.55, 1.0};

            for (int part = 0; part < 3; part++)
            {
                double r1 = tail + (head - tail) * from[part];
                double r2 = tail + (head - tail) * to[part];

                int x1 = cx + (int) Math.round(cos * r1);
                int y1 = cy + (int) Math.round(sin * r1);
                int x2 = cx + (int) Math.round(cos * r2);
                int y2 = cy + (int) Math.round(sin * r2);

                canvas.setColor(new Color(red, green, blue,
                    (int) (baseAlpha * bright[part])));
                canvas.drawLine(x1, y1, x2, y2);

                if (starTone[i] > 0.6 && speed > 5)
                    canvas.drawLine(x1 + 1, y1, x2 + 1, y2);
            }

            int hx = cx + (int) Math.round(cos * head);
            int hy = cy + (int) Math.round(sin * head);
            int size = starTone[i] > 0.7 ? 2 : 1;
            canvas.setColor(new Color(255, 255, 255, (int) baseAlpha));
            canvas.fillRect(hx, hy, size, size);

            starRadius[i] = head;

            if (head > 340)
                respawnStar(i);
        }
    }

    private void drawCar(int x, int y, double scale, double lin)
    {
        int w = Math.max(4, (int) (ParkedCar.IMAGE_WIDTH * scale));
        int h = Math.max(3, (int) (ParkedCar.IMAGE_HEIGHT * scale));

        // HEADLIGHT BEAM
        double beam = 1 - clamp((frame - 50) / 70.0);
        if (beam > 0)
        {
            int ox = x + (int) (44 * scale);
            int oy = y;

            canvas.setColor(new Color(255, 240, 170, (int) (80 * beam)));
            canvas.fillPolygon(
                new int[] {ox, ox + 190, ox + 190, ox},
                new int[] {oy - 3, oy - 46, oy + 46, oy + 3},
                4
            );
        }

        // ENGINE GLOW BEHIND THE CAR
        int rx = x - (int) (46 * scale);
        int ry = y + (int) (6 * scale);
        for (int k = 0; k < 4; k++)
        {
            int gw = (int) ((16 + k * 11) * scale * (1 + lin * 1.5));
            int gh = (int) ((10 + k * 6) * scale * (1 + lin));
            int alpha = (int) ((70 - k * 14) * (0.25 + lin));

            canvas.setColor(new Color(120, 190, 255, Math.max(0, Math.min(255, alpha))));
            canvas.fillOval(rx - gw, ry - gh / 2, gw, gh);
        }

        // THE CAR PICTURE
        GreenfootImage picture = new GreenfootImage(carBase);
        picture.scale(w, h);
        canvas.drawImage(picture, x - w / 2, y - h / 2);
    }

    private void createStars(int maxStartRadius)
    {
        for (int i = 0; i < STAR_COUNT; i++)
        {
            respawnStar(i);
            starRadius[i] = 3 + random.nextDouble() * maxStartRadius;
        }
    }

    private void respawnStar(int i)
    {
        starAngle[i] = random.nextDouble() * Math.PI * 2;
        starRadius[i] = 3 + random.nextDouble() * 18;
        starTone[i] = random.nextDouble();
    }

    private double clamp(double value)
    {
        return Math.max(0.0, Math.min(1.0, value));
    }

    private double ease(double t)
    {
        return t * t * (3 - 2 * t);
    }
}