import greenfoot.*;

public class AmericaOutsideWorld extends World
{
    public AmericaOutsideWorld()
    {
        super(480, 360, 1);

        drawOutsideWorld();

        // AMERICA MEMORY COUNTER
        addObject(new AmericaMemoryCounter(), 75, 20);

        // PARKED CAR (AN ACTOR SO IT CAN DRIVE AWAY)
        addObject(new ParkedCar(), 342, 267);

        // PLAYER
        addObject(new Player(), 240, 310);

        // DIALOGUE BOX
        addObject(new DialogueBox(), 240, 320);

        setPaintOrder(
            HyperspaceTransition.class,
            DialogueBox.class,
            AmericaMemoryCounter.class,
            Player.class,
            ParkedCar.class
        );
    }

    private void drawOutsideWorld()
    {
        GreenfootImage bg = new GreenfootImage(480, 360);

        // EVENING SKY
        bg.setColor(new greenfoot.Color(42, 58, 83));
        bg.fill();

        // DISTANT SKY GLOW
        bg.setColor(new greenfoot.Color(75, 91, 112));
        bg.fillRect(0, 0, 480, 115);

        // GRASS AND FRONT YARDS
        bg.setColor(new greenfoot.Color(76, 126, 67));
        bg.fillRect(0, 105, 480, 255);

        // SIDEWALKS
        bg.setColor(new greenfoot.Color(164, 164, 153));
        bg.fillRect(0, 125, 480, 38);
        bg.fillRect(0, 305, 480, 55);

        // MAIN STREET
        bg.setColor(new greenfoot.Color(57, 61, 68));
        bg.fillRect(105, 0, 270, 360);

        // ROAD EDGES
        bg.setColor(new greenfoot.Color(205, 199, 178));
        bg.fillRect(99, 0, 6, 360);
        bg.fillRect(375, 0, 6, 360);

        // ROAD CENTER LINE
        bg.setColor(new greenfoot.Color(226, 211, 151));

        for (int y = 15; y < 360; y += 55)
        {
            bg.fillRect(237, y, 6, 28);
        }

        // DISTANT NEIGHBORHOOD HOUSES
        drawHouse(bg, 20, 45, 65, 75);
        drawHouse(bg, 395, 40, 65, 80);

        // NEARBY HOUSES
        drawHouse(bg, 15, 175, 75, 105);
        drawHouse(bg, 390, 165, 75, 115);

        // TREES
        drawTree(bg, 95, 190);
        drawTree(bg, 385, 145);
        drawTree(bg, 85, 290);
        drawTree(bg, 395, 295);

        // STREET LIGHTS
        drawStreetLight(bg, 105, 105);
        drawStreetLight(bg, 375, 105);

        // LARGE GLOW AT THE END OF THE ROAD
        drawMosqueDirectionLight(bg);

        // BEDROOM ENTRANCE
        drawBedroomEntrance(bg);

        setBackground(bg);
    }

    private void drawHouse(
        GreenfootImage bg, int x, int y, int w, int h)
    {
        // HOUSE BODY
        bg.setColor(new greenfoot.Color(202, 190, 165));
        bg.fillRect(x, y, w, h);

        // ROOF
        bg.setColor(new greenfoot.Color(75, 65, 65));
        bg.fillPolygon(
            new int[] {x - 8, x + w / 2, x + w + 8},
            new int[] {y, y - 27, y},
            3
        );

        // WINDOWS
        bg.setColor(new greenfoot.Color(75, 105, 125));
        bg.fillRect(x + 10, y + 20, 16, 20);
        bg.fillRect(x + w - 26, y + 20, 16, 20);

        // WINDOW LIGHT
        bg.setColor(new greenfoot.Color(241, 208, 135));
        bg.fillRect(x + 12, y + 22, 12, 16);
        bg.fillRect(x + w - 24, y + 22, 12, 16);

        // FRONT DOOR
        bg.setColor(new greenfoot.Color(91, 66, 51));
        bg.fillRect(x + w / 2 - 9, y + h - 35, 18, 35);

        bg.setColor(new greenfoot.Color(220, 190, 120));
        bg.fillOval(x + w / 2 + 3, y + h - 19, 4, 4);
    }

    private void drawTree(GreenfootImage bg, int x, int y)
    {
        bg.setColor(new greenfoot.Color(100, 70, 45));
        bg.fillRect(x - 5, y, 10, 28);

        bg.setColor(new greenfoot.Color(32, 91, 48));
        bg.fillOval(x - 21, y - 30, 42, 42);

        bg.setColor(new greenfoot.Color(48, 125, 59));
        bg.fillOval(x - 16, y - 37, 32, 35);

        bg.setColor(new greenfoot.Color(83, 157, 72));
        bg.fillOval(x - 8, y - 30, 14, 13);
    }

    private void drawStreetLight(GreenfootImage bg, int x, int y)
    {
        bg.setColor(new greenfoot.Color(45, 48, 50));
        bg.fillRect(x - 2, y, 4, 75);

        bg.setColor(new greenfoot.Color(235, 220, 164));
        bg.fillOval(x - 8, y - 7, 16, 12);

        bg.setColor(new greenfoot.Color(255, 240, 185));
        bg.fillOval(x - 5, y - 4, 10, 7);
    }

    private void drawMosqueDirectionLight(GreenfootImage bg)
    {
        // THE MOSQUE IS HIDDEN BEYOND THIS LIGHT.
        // THE PLAYER WILL WALK INTO THIS GLOW TO REACH IT.

        bg.setColor(new greenfoot.Color(78, 103, 145, 35));
        bg.fillOval(145, -25, 190, 145);

        bg.setColor(new greenfoot.Color(112, 143, 188, 55));
        bg.fillOval(165, -10, 150, 110);

        bg.setColor(new greenfoot.Color(170, 194, 224, 100));
        bg.fillOval(190, 0, 100, 75);

        bg.setColor(new greenfoot.Color(224, 232, 245, 190));
        bg.fillOval(210, 8, 60, 48);

        bg.setColor(new greenfoot.Color(255, 255, 255));
        bg.fillOval(225, 15, 30, 28);
    }

    private void drawBedroomEntrance(GreenfootImage bg)
    {
        // MATCHING ENTRANCE BACK TO THE BEDROOM
        bg.setColor(new greenfoot.Color(35, 39, 43));
        bg.fillRect(207, 326, 66, 34);

        bg.setColor(new greenfoot.Color(95, 101, 107));
        bg.fillRect(213, 320, 54, 8);

        bg.setColor(new greenfoot.Color(150, 157, 163));
        bg.fillRect(219, 314, 42, 6);

        bg.setColor(new greenfoot.Color(220, 230, 235));
        bg.fillRect(225, 307, 30, 7);
    }
}