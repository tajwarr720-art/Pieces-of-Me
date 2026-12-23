
import greenfoot.*;

public class AmericaTV extends Actor
{
    private boolean playing = false;
    private boolean firstWatch = false;

    private long startTime;
    private int animationFrame = 0;

    private final long ANIMATION_DURATION = 8000;
    private final int FRAME_SPEED = 350;

    public AmericaTV()
    {
        drawOffScreen();
    }

    public void act()
    {
        if (!playing)
        {
            return;
        }

        long elapsed = System.currentTimeMillis() - startTime;

        animationFrame = (int)(elapsed / FRAME_SPEED);

        drawCelebration();

        if (elapsed >= ANIMATION_DURATION)
        {
            turnOff();
        }
    }

    public boolean isPlaying()
    {
        return playing;
    }

    // TURN ON THE TELEVISION
    public void turnOn()
    {
        if (playing)
        {
            return;
        }

        playing = true;
        firstWatch = !GameProgress.americaTVMemoryCollected;

        startTime = System.currentTimeMillis();
        animationFrame = 0;

        drawWhiteScreen();

        DialogueBox box = (DialogueBox)
            getWorld().getObjects(DialogueBox.class).get(0);

        box.showMessage("The television flickers...",
                        "A familiar celebration appears.");
    }

    // TURN OFF THE TELEVISION AND COLLECT THE MEMORY
    private void turnOff()
    {
        playing = false;

        drawOffScreen();

        DialogueBox box = (DialogueBox)
            getWorld().getObjects(DialogueBox.class).get(0);

        if (firstWatch)
        {
            boolean collected =
                GameProgress.collectAmericaTVMemory();

            if (collected)
            {
                AmericaMemoryCounter counter =
                    (AmericaMemoryCounter)
                    getWorld().getObjects(
                        AmericaMemoryCounter.class
                    ).get(0);

                counter.updateCounter();

                box.showMessage("Memory collected!",
                    "Argentina World Cup memory: " +
                    GameProgress.americaMemoriesCollected + "/5");
            }
        }
        else
        {
            box.showMessage("The celebration has ended.",
                            "You remember that unforgettable moment.");
        }
    }

    private void drawOffScreen()
    {
        GreenfootImage image = new GreenfootImage(118, 27);

        image.setColor(new Color(36, 50, 64));
        image.fill();

        image.setColor(new Color(78, 100, 122));
        image.drawLine(8, 4, 26, 4);
        image.drawLine(6, 7, 18, 7);

        setImage(image);
    }

    private void drawWhiteScreen()
    {
        GreenfootImage image = new GreenfootImage(118, 27);

        image.setColor(Color.WHITE);
        image.fill();

        setImage(image);
    }

    private void drawCelebration()
    {
        GreenfootImage image = new GreenfootImage(118, 27);

        // DARK STADIUM BACKGROUND
        image.setColor(new Color(20, 35, 48));
        image.fill();

        // STADIUM LIGHTS
        image.setColor(new Color(190, 205, 210));
        image.fillRect(5, 1, 3, 2);
        image.fillRect(110, 1, 3, 2);

        // CROWD
        image.setColor(new Color(70, 85, 100));
        image.fillRect(0, 4, 118, 5);

        // CELEBRATION LIGHTS
        image.setColor(new Color(230, 210, 120));
        image.fillRect(15, 5, 2, 2);
        image.fillRect(92, 6, 2, 2);

        // MESSI AND TROPHY
        drawMessi(image);

        setImage(image);
    }

    private void drawMessi(GreenfootImage image)
    {
        int phase = animationFrame % 12;

        // MESSI'S HEAD
        image.setColor(new Color(185, 125, 85));
        image.fillRect(53, 5, 11, 8);

        // HAIR
        image.setColor(new Color(65, 43, 30));
        image.fillRect(52, 4, 13, 3);
        image.fillRect(52, 6, 2, 3);

        // FACE
        image.setColor(new Color(30, 25, 20));
        image.fillRect(56, 8, 2, 1);
        image.fillRect(61, 8, 2, 1);

        // ARGENTINA JERSEY
        image.setColor(Color.WHITE);
        image.fillRect(47, 13, 23, 10);

        image.setColor(new Color(100, 180, 225));
        image.fillRect(48, 13, 5, 10);
        image.fillRect(57, 13, 5, 10);
        image.fillRect(66, 13, 3, 10);

        // BODY MOVEMENT
        int armHeight = phase < 3 ? 0 :
                        phase < 7 ? 3 : 0;

        // ARMS RAISE THE TROPHY
        image.setColor(new Color(185, 125, 85));

        if (phase < 3)
        {
            image.fillRect(44, 13, 4, 7);
            image.fillRect(69, 13, 4, 7);
        }
        else
        {
            image.fillRect(44, 6 - armHeight, 4, 9);
            image.fillRect(69, 6 - armHeight, 4, 9);
        }

        // TROPHY
        if (phase >= 3 && phase < 7)
        {
            drawTrophy(image, 55, 1);
        }
        else if (phase >= 7)
        {
            // TROPHY MOVES TOWARD MESSI'S FACE
            drawTrophy(image, 62, 5);
        }

        // SHORTS
        image.setColor(new Color(35, 55, 100));
        image.fillRect(50, 23, 8, 4);
        image.fillRect(60, 23, 8, 4);
    }

    private void drawTrophy(GreenfootImage image, int x, int y)
    {
        image.setColor(new Color(255, 205, 40));

        // CUP
        image.fillRect(x + 2, y, 7, 5);

        // HANDLES
        image.drawRect(x, y + 1, 2, 3);
        image.drawRect(x + 9, y + 1, 2, 3);

        // STEM AND BASE
        image.fillRect(x + 4, y + 5, 3, 3);
        image.fillRect(x + 2, y + 8, 7, 2);

        // GOLD HIGHLIGHT
        image.setColor(new Color(255, 240, 140));
        image.fillRect(x + 4, y + 1, 2, 2);
    }
}
