import greenfoot.*;

public class PuzzleTransition extends Actor
{
    private int stage = 0;
    private int timer = 0;

    private MemoryPuzzle puzzle;
    private MemoryPuzzlePiece[] pieces;

    private int[] startX = {80, 400, 80, 400, 240};
    private int[] startY = {75, 75, 285, 285, 330};

    private int puzzleX = 240;
    private int puzzleY = 180;

    private boolean[] pieceArrived = new boolean[5];

    public PuzzleTransition()
    {
        setImage(new GreenfootImage(1, 1));
    }

    public void act()
    {
        // WAIT UNTIL ALL FIVE MEMORIES ARE COLLECTED
        if (stage == 0)
        {
            if (GameProgress.bangladeshMemoriesCollected >= 5 &&
                !GameProgress.bangladeshPuzzleStarted)
            {
                startDialogue();
            }
        }

        // WAIT FOR THE PLAYER TO CLICK THE FIRST DIALOGUE
        else if (stage == 1)
        {
            java.util.List<DialogueBox> boxes =
                getWorld().getObjects(DialogueBox.class);

            if (!boxes.isEmpty() &&
                Greenfoot.mouseClicked(boxes.get(0)))
            {
                hideDialogue();
                startPuzzleAnimation();

                stage = 2;
                timer = 0;
            }
        }

        // ANIMATE THE FIVE MEMORY PIECES
        else if (stage == 2)
        {
            animatePieces();

            if (allPiecesArrived())
            {
                stage = 3;
                timer = 0;
            }
        }

        // HOLD THE COMPLETED PUZZLE LONGER
        else if (stage == 3)
        {
            timer++;

            // About 5 seconds
            if (timer >= 300)
            {
                showDialogue(
                    "My memories are part of me,",
                    "but my story is still unfolding."
                );

                stage = 4;
                timer = 0;
            }
        }

        // FINAL DIALOGUE BEFORE THE PORTAL APPEARS
        else if (stage == 4)
        {
            timer++;

            // Give the player time to read
            if (timer >= 240)
            {
                finishPuzzleTransition();
            }
        }
    }

    // BEGIN THE TRANSITION
    private void startDialogue()
    {
        GameProgress.transitioning = true;
        GameProgress.bangladeshPuzzleStarted = true;

        showDialogue(
            "Five memories. Each one holds a piece",
            "of where I began. Click to continue."
        );

        stage = 1;
        timer = 0;
    }

    // DISPLAY THE LARGE PUZZLE AND MEMORY PIECES
    private void startPuzzleAnimation()
    {
        puzzle = new MemoryPuzzle();
        getWorld().addObject(puzzle, puzzleX, puzzleY);

        pieces = new MemoryPuzzlePiece[5];

        pieces[0] = new MemoryPuzzlePiece(MemoryPuzzlePiece.TV);
        pieces[1] = new MemoryPuzzlePiece(MemoryPuzzlePiece.CAR_STICKERS);
        pieces[2] = new MemoryPuzzlePiece(MemoryPuzzlePiece.BOOK);
        pieces[3] = new MemoryPuzzlePiece(MemoryPuzzlePiece.PRAYER_MAT);
        pieces[4] = new MemoryPuzzlePiece(MemoryPuzzlePiece.SOCCER_BALL);

        for (int i = 0; i < pieces.length; i++)
        {
            getWorld().addObject(pieces[i], startX[i], startY[i]);
        }
    }

    // MOVE EACH PIECE TOWARD ITS PUZZLE SLOT
    private void animatePieces()
    {
        for (int i = 0; i < pieces.length; i++)
        {
            if (pieceArrived[i])
            {
                continue;
            }

            int targetX = pieces[i].getSlotX(puzzleX);
            int targetY = pieces[i].getSlotY(puzzleY);

            int dx = targetX - pieces[i].getX();
            int dy = targetY - pieces[i].getY();

            double distance = Math.sqrt(dx * dx + dy * dy);

            // SLOWER MOVEMENT
            double speed = 2.5;

            if (distance <= speed)
            {
                pieces[i].setLocation(targetX, targetY);
                pieceArrived[i] = true;
            }
            else
            {
                int moveX = (int)Math.round(dx * speed / distance);
                int moveY = (int)Math.round(dy * speed / distance);

                pieces[i].setLocation(
                    pieces[i].getX() + moveX,
                    pieces[i].getY() + moveY
                );
            }
        }
    }

    // CHECK WHETHER ALL FIVE PIECES HAVE ARRIVED
    private boolean allPiecesArrived()
    {
        for (int i = 0; i < pieceArrived.length; i++)
        {
            if (!pieceArrived[i])
            {
                return false;
            }
        }

        return true;
    }

    // FINISH THE PUZZLE AND UNLOCK THE PORTAL
    private void finishPuzzleTransition()
    {
        hideDialogue();

        // REMOVE THE PUZZLE AND ITS PIECES
        if (puzzle != null)
        {
            getWorld().removeObject(puzzle);
        }

        if (pieces != null)
        {
            for (int i = 0; i < pieces.length; i++)
            {
                if (pieces[i] != null)
                {
                    getWorld().removeObject(pieces[i]);
                }
            }
        }

        GameProgress.transitioning = false;

        // IF ALREADY IN THE BACKYARD, ADD THE PORTAL HERE
        if (getWorld() instanceof BackyardWorld)
        {
            // THE GOAL POST STANDS WHERE THE PORTAL APPEARS: REMOVE IT
            // SO THE NET IS NOT DRAWN OVER THE PORTAL
            java.util.List<GoalPost> goals =
                getWorld().getObjects(GoalPost.class);

            for (int i = 0; i < goals.size(); i++)
            {
                getWorld().removeObject(goals.get(i));
            }

            if (getWorld().getObjects(Portal.class).isEmpty())
            {
                getWorld().addObject(new Portal(), 240, 65);
            }

            getWorld().removeObject(this);
        }
        else
        {
            // OTHERWISE, TAKE THE PLAYER TO THE BACKYARD.
            // BACKYARDWORLD WILL DISPLAY THE UNLOCKED PORTAL.
            Greenfoot.setWorld(new BackyardWorld());
        }
    }

    // DIALOGUE HELPERS
    private void showDialogue(String line1, String line2)
    {
        java.util.List<DialogueBox> boxes =
            getWorld().getObjects(DialogueBox.class);

        if (!boxes.isEmpty())
        {
            boxes.get(0).showMessage(line1, line2);
        }
    }

    private void hideDialogue()
    {
        java.util.List<DialogueBox> boxes =
            getWorld().getObjects(DialogueBox.class);

        if (!boxes.isEmpty())
        {
            boxes.get(0).hideMessage();
        }
    }
}