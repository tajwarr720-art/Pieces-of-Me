import greenfoot.*;

public class ParkedCar extends Actor
{
    public static final int IMAGE_WIDTH = 100;
    public static final int IMAGE_HEIGHT = 60;

    public ParkedCar()
    {
        setImage(createCarImage());
    }

    // BUILDS A FRESH COPY OF THE CAR PICTURE (also used by HyperspaceTransition)
    public static GreenfootImage createCarImage()
    {
        GreenfootImage img = new GreenfootImage(IMAGE_WIDTH, IMAGE_HEIGHT);

        int x = 8;
        int y = 16;

        // SHADOW
        img.setColor(new Color(0, 0, 0, 70));
        img.fillOval(x - 8, y + 34 - 8, 100, 13);

        // CAR BODY
        img.setColor(new Color(38, 91, 145));
        img.fillRect(x, y + 10 - 8, 88, 32);

        // CAR ROOF
        img.setColor(new Color(43, 105, 158));
        img.fillPolygon(
            new int[] {x + 17, x + 29, x + 65, x + 76},
            new int[] {y + 10 - 8, y - 8 - 8, y - 8 - 8, y + 10 - 8},
            4
        );

        // WINDOWS
        img.setColor(new Color(137, 177, 194));
        img.fillPolygon(
            new int[] {x + 30, x + 34, x + 49, x + 49},
            new int[] {y + 7 - 8, y - 4 - 8, y - 4 - 8, y + 7 - 8},
            4
        );
        img.fillPolygon(
            new int[] {x + 53, x + 53, x + 69, x + 73},
            new int[] {y - 4 - 8, y + 7 - 8, y + 7 - 8, y + 7 - 8},
            4
        );

        // DOOR LINE AND HANDLE
        img.setColor(new Color(28, 70, 114));
        img.drawLine(x + 50, y + 10 - 8, x + 50, y + 40 - 8);
        img.setColor(new Color(190, 205, 215));
        img.fillRect(x + 44, y + 17 - 8, 4, 2);

        // HEADLIGHT AND TAIL LIGHT
        img.setColor(new Color(255, 232, 160));
        img.fillRect(x + 84, y + 18 - 8, 5, 9);
        img.setColor(new Color(190, 50, 45));
        img.fillRect(x, y + 18 - 8, 3, 7);

        // WHEELS
        img.setColor(new Color(25, 27, 30));
        img.fillOval(x + 12, y + 32 - 8, 20, 20);
        img.fillOval(x + 61, y + 32 - 8, 20, 20);

        img.setColor(new Color(150, 150, 150));
        img.fillOval(x + 18, y + 38 - 8, 9, 9);
        img.fillOval(x + 67, y + 38 - 8, 9, 9);

        return img;
    }
}