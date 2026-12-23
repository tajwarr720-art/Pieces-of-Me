
import greenfoot.*;

public class TVMemory extends Actor
{
    // ANIMATION STATE
    private boolean playing = false;
    private boolean firstWatch = false;

    // TIMING
    private long phaseStartTime;
    private long animationStartTime;

    // ANIMATION FRAME
    private int animationFrame = 0;

    // TIMING SETTINGS
    private final long WHITE_SCREEN_DURATION = 2000;
    private final long ANIMATION_DURATION = 4000;

    public TVMemory()
    {
        drawOffScreen();
    }

    // UPDATE TV ANIMATION
    public void act()
    {
        if (!playing)
        {
            return;
        }

        long currentTime = System.currentTimeMillis();

        // FIRST PHASE: WHITE SCREEN
        if (animationStartTime == 0)
        {
            if (currentTime - phaseStartTime >=
                WHITE_SCREEN_DURATION)
            {
                // BEGIN FOOTBALL ANIMATION
                animationStartTime = currentTime;
                animationFrame = 0;

                drawMatchScreen();

                DialogueBox box = (DialogueBox)
                    getWorld().getObjects(DialogueBox.class).get(0);

                box.showMessage("Brazil vs Colombia!",
                                "An unforgettable football match...");
            }

            return;
        }

        // SECOND PHASE: FOOTBALL ANIMATION
        long animationElapsed =
            currentTime - animationStartTime;

        // UPDATE ANIMATION FRAME
        animationFrame = (int)(animationElapsed / 150);

        drawMatchScreen();

        // END AFTER SEVEN SECONDS
        if (animationElapsed >= ANIMATION_DURATION)
        {
            turnOff();
        }
    }

    // CHECK WHETHER TV IS PLAYING
    public boolean isPlaying()
    {
        return playing;
    }

    // TURN ON THE TV
    public void turnOn()
    {
        if (playing)
        {
            return;
        }

        playing = true;

        // RESET TIMERS
        phaseStartTime = System.currentTimeMillis();
        animationStartTime = 0;
        animationFrame = 0;

        // CHECK WHETHER THIS MEMORY HAS BEEN COLLECTED
        firstWatch = !GameProgress.tvMemoryCollected;

        // SHOW WHITE SCREEN
        drawWhiteScreen();

        // DISPLAY MESSAGE
        DialogueBox box = (DialogueBox)
            getWorld().getObjects(DialogueBox.class).get(0);

        box.showMessage("The television flickers...",
                        "Wait for the picture to appear.");
    }

    // DRAW WHITE SCREEN
    private void drawWhiteScreen()
    {
        GreenfootImage image = new GreenfootImage(50, 19);

        image.setColor(Color.WHITE);
        image.fill();

        setImage(image);
    }

    // DRAW TV WHEN IT IS OFF
    private void drawOffScreen()
    {
        GreenfootImage image = new GreenfootImage(50, 19);

        image.setColor(new Color(35, 49, 52));
        image.fill();

        // SCREEN REFLECTION
        image.setColor(new Color(85, 101, 98));
        image.fillRect(4, 2, 13, 3);

        setImage(image);
    }

    // DRAW FOOTBALL MATCH
    private void drawMatchScreen()
    {
        GreenfootImage image = new GreenfootImage(50, 19);

        // DARK FOOTBALL BROADCAST BACKGROUND
        image.setColor(new Color(25, 45, 35));
        image.fill();

        // MATCH TITLE
        image.setColor(Color.WHITE);
        image.setFont(new Font("Arial", true, false, 4));
        image.drawString("BRAZIL VS COLOMBIA", 1, 5);

        // FOOTBALL FIELD
        image.setColor(new Color(35, 105, 55));
        image.fillRect(0, 7, 50, 12);

        image.setColor(new Color(100, 155, 85));
        image.drawLine(0, 7, 50, 7);

        // FOOTBALLER
        drawFootballer(image);

        // MOVING FOOTBALL
        int ballX = 5 + ((animationFrame * 7) % 39);

        image.setColor(Color.WHITE);
        image.fillOval(ballX, 14, 4, 4);

        image.setColor(Color.BLACK);
        image.fillOval(ballX + 1, 15, 2, 2);

        setImage(image);
    }

    // DRAW FOOTBALLER IN BRAZIL KIT
    private void drawFootballer(GreenfootImage image)
    {
        int movement = animationFrame % 2;

        // HAIR
        image.setColor(new Color(35, 25, 20));
        image.fillRect(22, 7, 5, 3);

        // FACE
        image.setColor(new Color(205, 150, 110));
        image.fillRect(23, 9, 4, 3);

        // BRAZIL YELLOW JERSEY
        image.setColor(new Color(255, 220, 35));
        image.fillRect(20, 11, 10, 5);

        // GREEN JERSEY DETAIL
        image.setColor(new Color(30, 125, 65));
        image.fillRect(20, 11, 2, 5);

        // BLUE SHORTS
        image.setColor(new Color(35, 75, 175));
        image.fillRect(21, 16, 8, 2);

        // LEGS
        image.setColor(new Color(205, 150, 110));
        image.fillRect(22 - movement, 18, 2, 1);
        image.fillRect(27 + movement, 18, 2, 1);
    }

    // TURN OFF TV AUTOMATICALLY
    private void turnOff()
    {
        playing = false;

        // RESTORE ORIGINAL TV SCREEN
        drawOffScreen();

        DialogueBox box = (DialogueBox)
            getWorld().getObjects(DialogueBox.class).get(0);

        // COLLECT MEMORY AFTER FIRST COMPLETED VIEWING
        if (firstWatch)
        {
            boolean collected = GameProgress.collectTVMemory();

            if (collected)
            {
                MemoryCounter counter = (MemoryCounter)
                    getWorld().getObjects(MemoryCounter.class).get(0);

                counter.updateCounter();

                box.showMessage("Memory collected!",
                    "Football match memory: " +
                    GameProgress.bangladeshMemoriesCollected + "/5");
            }
        }
        else
        {
            box.showMessage("The match has ended.",
                            "You remember watching it again.");
        }
    }
}
