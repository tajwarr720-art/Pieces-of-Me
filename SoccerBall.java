
import greenfoot.*;

public class SoccerBall extends Actor
{
    private boolean rolling = false;
    private boolean collected = false;
    private boolean eWasDown = false;

    private int rollSpeed = 3;

    public SoccerBall()
    {
        drawBall();
    }

    // MAIN GAME LOOP
    public void act()
    {
        if (collected)
        {
            return;
        }

        if (!rolling)
        {
            checkForKick();
        }
        else
        {
            rollTowardGoal();
        }
    }

    // DRAW PIXEL-ART SOCCER BALL
    private void drawBall()
    {
        GreenfootImage ball = new GreenfootImage(28, 28);

        ball.setColor(Color.BLACK);
        ball.fillOval(1, 1, 26, 26);

        ball.setColor(Color.WHITE);
        ball.fillOval(3, 3, 22, 22);

        ball.setColor(Color.BLACK);

        ball.fillPolygon(
            new int[] {14, 19, 17, 11, 9},
            new int[] {7, 10, 16, 16, 10}, 5
        );

        ball.fillPolygon(
            new int[] {5, 8, 10, 6},
            new int[] {7, 5, 9, 12}, 4
        );

        ball.fillPolygon(
            new int[] {20, 24, 22, 18},
            new int[] {5, 9, 13, 10}, 4
        );

        ball.fillPolygon(
            new int[] {8, 12, 11, 6},
            new int[] {19, 17, 23, 21}, 4
        );

        ball.fillPolygon(
            new int[] {18, 22, 21, 15},
            new int[] {18, 21, 25, 23}, 4
        );

        setImage(ball);
    }

    // CHECK WHETHER THE PLAYER CAN KICK THE BALL
    private void checkForKick()
    {
        java.util.List<Player> players =
            getWorld().getObjects(Player.class);

        if (players.isEmpty())
        {
            return;
        }

        Player player = players.get(0);

        boolean nearby =
            Math.abs(player.getX() - getX()) < 45 &&
            Math.abs(player.getY() - getY()) < 50;

        boolean eDown = Greenfoot.isKeyDown("e");

        if (nearby)
        {
            getWorld().showText(
                "Press E to kick the ball",
                240, 145
            );

            if (eDown && !eWasDown)
            {
                rolling = true;

                getWorld().showText("", 240, 145);
            }
        }
        else
        {
            getWorld().showText("", 240, 145);
        }

        eWasDown = eDown;
    }

    // ROLL THE BALL TOWARD THE GOAL
    private void rollTowardGoal()
    {
        setLocation(getX(), getY() - rollSpeed);

        // ROTATE THE BALL WHILE IT ROLLS
        turn(25);

        // CHECK WHETHER THE BALL REACHED THE NET
        if (getY() <= 85)
        {
            finishMemory();
        }
    }

    // COLLECT THE SOCCER MEMORY
    private void finishMemory()
    {
        if (collected)
        {
            return;
        }

        collected = true;

        boolean newMemory =
            GameProgress.collectSoccerBallMemory();

        if (newMemory)
        {
            // UPDATE MEMORY COUNTER
            MemoryCounter counter = getWorld()
                .getObjects(MemoryCounter.class).get(0);

            counter.updateCounter();

            // DISPLAY MESSAGE USING DIALOGUE BOX
            java.util.List<DialogueBox> boxes =
                getWorld().getObjects(DialogueBox.class);

            if (!boxes.isEmpty())
            {
                boxes.get(0).showMessage(
                    "Soccer memory collected!",
                    "Memory collected: " +
                    GameProgress.bangladeshMemoriesCollected + "/5"
                );
            }

            // REMOVE MESSAGE AFTER A FEW SECONDS
            java.util.List<Player> players =
                getWorld().getObjects(Player.class);

            if (!players.isEmpty())
            {
                players.get(0).setCollectionMessageTimer(100);
            }
        }

        // REMOVE THE BALL AFTER IT REACHES THE NET
        getWorld().removeObject(this);
    }
}
