import greenfoot.*;

public class BackyardWorld extends World
{
    public BackyardWorld()
    {
        super(480, 360, 1);

        drawBackyard();

        // SHOW THE PORTAL AFTER THE PUZZLE IS COMPLETED
        if (GameProgress.bangladeshPuzzleStarted)
        {
            addObject(new Portal(), 240, 65);
        }
        else
        {
            // SOCCER GOAL BEFORE THE PORTAL IS UNLOCKED
            addObject(new GoalPost(), 240, 65);
        }

        // SOCCER BALL
        addObject(new SoccerBall(), 240, 180);

        // MEMORY COUNTER
        addObject(new MemoryCounter(), 75, 20);

        // PLAYER
        addObject(new Player(), 240, 285);

        // DIALOGUE BOX
        addObject(new DialogueBox(), 240, 320);

        // PUZZLE TRANSITION CONTROLLER
        addObject(new PuzzleTransition(), 240, 180);

        setPaintOrder(
            DialogueBox.class,
            MemoryCounter.class,
            MemoryPuzzlePiece.class,
            MemoryPuzzle.class,
            Portal.class,
            Player.class,
            PuzzleTransition.class
        );
    }

    // DRAW THE BACKYARD
    private void drawBackyard()
    {
        GreenfootImage bg = new GreenfootImage(480, 360);

        bg.setColor(new greenfoot.Color(119, 184, 83));
        bg.fill();

        // ALTERNATING GRASS PATCHES
        for (int x = 0; x < 480; x += 32)
        {
            for (int y = 0; y < 360; y += 32)
            {
                if ((x / 32 + y / 32) % 2 == 0)
                {
                    bg.setColor(new greenfoot.Color(126, 192, 88));
                }
                else
                {
                    bg.setColor(new greenfoot.Color(111, 175, 78));
                }

                bg.fillRect(x, y, 32, 32);
            }
        }

        // GRASS DETAILS
        bg.setColor(new greenfoot.Color(83, 151, 65));
        bg.fillRect(150, 65, 5, 5);
        bg.fillRect(300, 110, 5, 5);
        bg.fillRect(195, 290, 5, 5);
        bg.fillRect(355, 260, 5, 5);

        bg.setColor(new greenfoot.Color(151, 207, 105));
        bg.fillRect(145, 85, 4, 4);
        bg.fillRect(260, 165, 4, 4);
        bg.fillRect(310, 285, 4, 4);

        // TREES ALONG THE LEFT SIDE
        drawTree(bg, 12, 35);
        drawTree(bg, 43, 85);
        drawTree(bg, 10, 145);
        drawTree(bg, 47, 205);
        drawTree(bg, 12, 270);
        drawTree(bg, 45, 335);

        // TREES ALONG THE RIGHT SIDE
        drawTree(bg, 468, 30);
        drawTree(bg, 437, 90);
        drawTree(bg, 470, 150);
        drawTree(bg, 435, 215);
        drawTree(bg, 470, 280);
        drawTree(bg, 438, 340);

        // ORIGINAL BACKYARD EXIT
        drawExitLight(bg);

        setBackground(bg);
    }

    // DRAW THE SMALL STAIRCASE-SHAPED EXIT
    private void drawExitLight(GreenfootImage bg)
    {
        bg.setColor(new greenfoot.Color(190, 220, 190));
        bg.fillOval(211, 326, 58, 25);

        bg.setColor(new greenfoot.Color(235, 245, 235));
        bg.fillRect(218, 326, 44, 8);

        bg.setColor(new greenfoot.Color(248, 250, 248));
        bg.fillRect(222, 318, 36, 8);

        bg.fillRect(226, 310, 28, 8);

        bg.setColor(new greenfoot.Color(255, 255, 255));
        bg.fillRect(228, 294, 24, 18);
        bg.fillOval(228, 288, 24, 14);
    }

    // DRAW POKEMON-STYLE TREE
    private void drawTree(GreenfootImage bg, int x, int y)
    {
        bg.setColor(new greenfoot.Color(65, 125, 57));
        bg.fillOval(x - 17, y + 8, 36, 15);

        bg.setColor(new greenfoot.Color(116, 76, 43));
        bg.fillRect(x - 5, y + 3, 10, 18);

        bg.setColor(new greenfoot.Color(35, 91, 47));
        bg.fillRect(x - 17, y - 15, 34, 23);

        bg.setColor(new greenfoot.Color(42, 125, 58));
        bg.fillRect(x - 14, y - 18, 28, 22);
        bg.fillRect(x - 19, y - 12, 38, 12);

        bg.setColor(new greenfoot.Color(65, 157, 67));
        bg.fillRect(x - 10, y - 16, 12, 8);
        bg.fillRect(x + 3, y - 10, 10, 7);

        bg.setColor(new greenfoot.Color(99, 183, 75));
        bg.fillRect(x - 7, y - 15, 5, 4);
        bg.fillRect(x + 5, y - 8, 4, 4);
    }
}