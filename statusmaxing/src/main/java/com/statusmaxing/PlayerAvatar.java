package com.statusmaxing;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * Draws a retro pixel-art player character.
 */
public class PlayerAvatar extends Canvas {

    /**
     * Creates the player avatar.
     */
    public PlayerAvatar() {
        super(180, 190);
        draw();
    }

    private void draw() {
        GraphicsContext g = getGraphicsContext2D();

        g.setFill(Color.web("#080b09"));
        g.fillRect(0, 0, 180, 190);

        g.setStroke(Color.web("#17281b"));

        for (int i = 0; i < 190; i += 15) {
            g.strokeLine(i, 0, i, 190);
            g.strokeLine(0, i, 180, i);
        }

        g.setFill(Color.web("#203a27"));
        g.fillOval(45, 170, 90, 12);

        // Head and hair
        block(g, "#d2a47e", 60, 25, 60, 55);
        block(g, "#332a24", 55, 15, 70, 20);
        block(g, "#332a24", 55, 30, 12, 20);
        block(g, "#332a24", 108, 30, 17, 15);

        // Eyes and mouth
        block(g, "#171b18", 70, 48, 12, 6);
        block(g, "#171b18", 99, 48, 12, 6);
        block(g, "#936247", 82, 66, 16, 4);

        // Suit
        block(g, "#454f51", 55, 80, 70, 65);
        block(g, "#454f51", 40, 85, 15, 50);
        block(g, "#454f51", 125, 85, 15, 50);

        // Shirt and tie
        block(g, "#eeeeee", 77, 80, 26, 40);
        block(g, "#3e8d58", 87, 85, 7, 30);

        // Hands
        block(g, "#d2a47e", 40, 135, 15, 12);
        block(g, "#d2a47e", 125, 135, 15, 12);

        // Trousers and shoes
        block(g, "#343c40", 55, 145, 30, 25);
        block(g, "#343c40", 95, 145, 30, 25);
        block(g, "#161a1b", 48, 170, 37, 8);
        block(g, "#161a1b", 95, 170, 37, 8);
    }

    private void block(GraphicsContext g, String color,
                       double x, double y,
                       double width, double height) {
        g.setFill(Color.web(color));
        g.fillRect(x, y, width, height);
    }
}
