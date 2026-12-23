
import greenfoot.*;

public class PuzzlePreviewWorld extends World
{
    public PuzzlePreviewWorld()
    {
        super(480, 360, 1);

        // PIECES ARE PAINTED ON TOP OF THE LARGE PUZZLE
        setPaintOrder(MemoryPuzzlePiece.class, MemoryPuzzle.class);

        // PREVIEW BACKGROUND
        GreenfootImage bg = new GreenfootImage(480, 360);
        bg.setColor(new Color(35, 27, 20));
        bg.fill();
        setBackground(bg);

        // LARGE PUZZLE (CENTER OF THE PUZZLE IMAGE)
        int puzzleX = 240;
        int puzzleY = 105;
        addObject(new MemoryPuzzle(), puzzleX, puzzleY);

        // FIVE BANGLADESH MEMORY PIECES, EACH PLACED IN ITS OWN SLOT
        addPieceInSlot(MemoryPuzzlePiece.TV, puzzleX, puzzleY);
        addPieceInSlot(MemoryPuzzlePiece.CAR_STICKERS, puzzleX, puzzleY);
        addPieceInSlot(MemoryPuzzlePiece.BOOK, puzzleX, puzzleY);
        addPieceInSlot(MemoryPuzzlePiece.PRAYER_MAT, puzzleX, puzzleY);
        addPieceInSlot(MemoryPuzzlePiece.SOCCER_BALL, puzzleX, puzzleY);

        // THE SAME FIVE PIECES AGAIN, LOOSE, SO EACH ONE CAN BE INSPECTED
        int[] types = {
            MemoryPuzzlePiece.TV,
            MemoryPuzzlePiece.CAR_STICKERS,
            MemoryPuzzlePiece.BOOK,
            MemoryPuzzlePiece.PRAYER_MAT,
            MemoryPuzzlePiece.SOCCER_BALL
        };

        int nextLeft = 10;
        for (int i = 0; i < types.length; i++)
        {
            MemoryPuzzlePiece piece = new MemoryPuzzlePiece(types[i]);
            int width = piece.getImage().getWidth();
            addObject(piece, nextLeft + width / 2, 290);
            nextLeft = nextLeft + width + 12;
        }

        showText("BANGLADESH PUZZLE PREVIEW", 240, 15);
        showText("LOOSE PIECES", 240, 225);
    }

    // PUT ONE PIECE EXACTLY WHERE IT BELONGS ON THE LARGE PUZZLE
    private void addPieceInSlot(int memoryType, int puzzleX, int puzzleY)
    {
        MemoryPuzzlePiece piece = new MemoryPuzzlePiece(memoryType);
        addObject(piece, piece.getSlotX(puzzleX), piece.getSlotY(puzzleY));
    }
}