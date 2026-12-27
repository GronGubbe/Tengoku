package net.grongubbe.tengoku.client.render.ui.screen;

import net.grongubbe.tengoku.client.render.ui.text.Font;
import net.grongubbe.tengoku.client.render.ui.element.Button;
import net.grongubbe.tengoku.client.render.ui.element.Label;
import net.grongubbe.tengoku.client.render.ui.element.Panel;
import org.joml.Vector4f;

public final class PauseScreen extends Screen {
    private static final Vector4f WHITE = new Vector4f(0.92f, 0.92f, 0.90f, 1);
    private static final Vector4f BLACK = new Vector4f(0.02f, 0.02f, 0.02f, 1);
    private static final Vector4f BLUE = new Vector4f(0.05f, 0.15f, 0.85f, 1);

    public PauseScreen(Font font, Runnable quitAction, Runnable resumeAction) {
        Panel frame = new Panel(WHITE);
        frame.setAnchor(0.5f, 0.5f);
        frame.setSize(300, 400);

        Panel menu = new Panel(BLACK);
        menu.setAnchor(0.5f, 0.5f);
        menu.setSize(292, 392);

        Panel titleBar = new Panel(BLUE);
        titleBar.setAnchor(0.5f, 0);
        titleBar.setSize(292, 28);

        Button resumeButton = new Button(WHITE, BLUE, resumeAction);
        resumeButton.setAnchor(0.5f, 1);
        resumeButton.setOffset(0, -125);
        resumeButton.setSize(200, 40);

        Button quitButton = new Button(WHITE, BLUE, quitAction);
        quitButton.setAnchor(0.5f, 1);
        quitButton.setOffset(0, -25);
        quitButton.setSize(200, 40);

        Label resumeLabel = new Label("RESUME", font, 1, BLACK);
        resumeLabel.setAnchor(0.5f, 0.5f);

        Label optionsLabel = new Label("OPTIONS", font, 1, BLACK);
        optionsLabel.setAnchor(0.5f, 0.5f);

        Label quitLabel = new Label("QUIT", font, 1, BLACK);
        quitLabel.setAnchor(0.5f, 0.5f);

        resumeButton.addChild(resumeLabel);
        quitButton.addChild(quitLabel);

        menu.addChild(titleBar);
        menu.addChild(resumeButton);
        menu.addChild(quitButton);

        frame.addChild(menu);
        addChild(frame);
    }
}