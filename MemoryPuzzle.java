import greenfoot.*;

public class MemoryPuzzle extends Actor
{
    public MemoryPuzzle()
    {
        // LOAD THE PUZZLE IMAGE
        GreenfootImage image = new GreenfootImage("MemoryPuzzle.png");

        // SET THE DISPLAY SIZE
        image.scale(240, 150);

        setImage(image);
    }
}