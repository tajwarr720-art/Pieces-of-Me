
import greenfoot.*;

public class GoalPost extends Actor
{
    public GoalPost()
    {
        drawGoal();
    }

    // DRAW A PIXEL-ART GOALPOST
    private void drawGoal()
    {
        GreenfootImage goal = new GreenfootImage(110, 55);

        // NET BACKGROUND
        goal.setColor(new Color(205, 220, 205));
        goal.fillRect(10, 5, 90, 38);

        // NET GRID
        goal.setColor(new Color(145, 165, 145));

        for (int x = 15; x < 100; x += 10)
        {
            goal.drawLine(x, 6, x, 42);
        }

        for (int y = 12; y < 43; y += 9)
        {
            goal.drawLine(11, y, 99, y);
        }

        // DARK OUTLINE
        goal.setColor(Color.DARK_GRAY);
        goal.fillRect(5, 3, 100, 5);
        goal.fillRect(5, 3, 6, 44);
        goal.fillRect(99, 3, 6, 44);

        // WHITE GOAL FRAME
        goal.setColor(Color.WHITE);
        goal.fillRect(8, 5, 4, 40);
        goal.fillRect(98, 5, 4, 40);
        goal.fillRect(8, 3, 94, 5);

        // FRONT POSTS
        goal.setColor(new Color(210, 210, 210));
        goal.fillRect(8, 39, 5, 7);
        goal.fillRect(97, 39, 5, 7);

        setImage(goal);
    }
}
