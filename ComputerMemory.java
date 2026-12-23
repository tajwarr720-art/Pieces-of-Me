
import greenfoot.*;

public class ComputerMemory extends Actor
{
    private boolean playing = false;
    private boolean firstWatch = false;

    private long startTime;
    private int animationFrame = 0;

    private final long ANIMATION_DURATION = 8000;
    private final int FRAME_SPEED = 350;

    public ComputerMemory()
    {
        drawIdleScreen();
    }

    public void act()
    {
        if (!playing)
        {
            return;
        }

        long elapsed = System.currentTimeMillis() - startTime;
        animationFrame = (int)(elapsed / FRAME_SPEED);

        drawRobloxMemory();

        if (elapsed >= ANIMATION_DURATION)
        {
            finishMemory();
        }
    }

    public boolean isPlaying()
    {
        return playing;
    }

    // START THE COMPUTER MEMORY
    public void turnOn()
    {
        if (playing)
        {
            return;
        }

        playing = true;
        firstWatch = !GameProgress.americaComputerMemoryCollected;

        startTime = System.currentTimeMillis();
        animationFrame = 0;

        drawLoadingScreen();

        DialogueBox box = (DialogueBox)
            getWorld().getObjects(DialogueBox.class).get(0);

        box.showMessage("The computer screen lights up...",
                        "A familiar world begins to load.");
    }

    // FINISH THE ANIMATION AND COLLECT THE MEMORY
    private void finishMemory()
    {
        playing = false;
        drawIdleScreen();

        DialogueBox box = (DialogueBox)
            getWorld().getObjects(DialogueBox.class).get(0);

        if (firstWatch)
        {
            boolean collected =
                GameProgress.collectAmericaComputerMemory();

            if (collected)
            {
                AmericaMemoryCounter counter =
                    (AmericaMemoryCounter)
                    getWorld().getObjects(
                        AmericaMemoryCounter.class
                    ).get(0);

                counter.updateCounter();

                box.showMessage(
                    "Memory collected!",
                    "Roblox memories: " +
                    GameProgress.americaMemoriesCollected + "/5"
                );
            }
        }
        else
        {
            box.showMessage(
                "The familiar worlds disappear.",
                "Some adventures were shared; others were your own."
            );
        }
    }

    // NORMAL COMPUTER SCREEN
    private void drawIdleScreen()
    {
        GreenfootImage image = new GreenfootImage(36, 14);

        image.setColor(new Color(92, 134, 162));
        image.fill();

        image.setColor(new Color(142, 182, 204));
        image.fillRect(3, 2, 14, 2);
        image.fillRect(3, 6, 20, 2);
        image.fillRect(3, 10, 10, 2);

        setImage(image);
    }

    // COMPUTER LOADING SCREEN
    private void drawLoadingScreen()
    {
        GreenfootImage image = new GreenfootImage(36, 14);

        image.setColor(new Color(18, 20, 32));
        image.fill();

        image.setColor(new Color(100, 170, 220));
        image.fillRect(3, 5, 30, 4);

        image.setColor(Color.WHITE);
        image.fillRect(3, 5, 2, 4);

        setImage(image);
    }

    // PIXEL-ART ROBLOX-INSPIRED MEMORY
    private void drawRobloxMemory()
    {
        GreenfootImage image = new GreenfootImage(36, 14);

        int phase = animationFrame % 20;

        // SKY
        image.setColor(new Color(90, 155, 210));
        image.fill();

        // DISTANT LAND
        image.setColor(new Color(75, 145, 90));
        image.fillRect(0, 10, 36, 4);

        // BLOCKY BUILDINGS
        image.setColor(new Color(180, 120, 85));
        image.fillRect(2, 6, 6, 5);

        image.setColor(new Color(130, 100, 175));
        image.fillRect(27, 5, 7, 6);

        // WINDOWS
        image.setColor(new Color(245, 220, 120));
        image.fillRect(4, 8, 2, 2);
        image.fillRect(29, 7, 2, 2);

        // FIRST CHARACTER MOVES ACROSS THE WORLD
        int playerX = 9 + (phase % 10);

        drawBlockCharacter(image, playerX, 5,
                           new Color(230, 175, 125),
                           new Color(45, 95, 190));

        // SECOND CHARACTER APPEARS LATER
        if (phase >= 7)
        {
            drawBlockCharacter(image, 25, 5,
                               new Color(225, 175, 135),
                               new Color(190, 75, 85));
        }

        // SMALL STAR-LIKE PIXEL DETAILS
        image.setColor(Color.WHITE);

        if (phase % 4 == 0)
        {
            image.fillRect(17, 2, 1, 1);
        }

        if (phase % 5 == 0)
        {
            image.fillRect(21, 4, 1, 1);
        }

        setImage(image);
    }

    // DRAW A SIMPLE BLOCKY GAME CHARACTER
    private void drawBlockCharacter(
        GreenfootImage image,
        int x,
        int y,
        Color skin,
        Color shirt)
    {
        // HEAD
        image.setColor(skin);
        image.fillRect(x + 1, y, 4, 3);

        // BODY
        image.setColor(shirt);
        image.fillRect(x, y + 3, 6, 4);

        // LEGS
        image.setColor(new Color(45, 50, 65));
        image.fillRect(x, y + 7, 2, 3);
        image.fillRect(x + 4, y + 7, 2, 3);
    }
}
