package net.grongubbe.tengoku.client.render.ui.screen;

import net.grongubbe.tengoku.client.render.ui.text.Font;
import net.grongubbe.tengoku.client.render.ui.draw.IUiDrawCommand;
import net.grongubbe.tengoku.client.render.ui.draw.RectCommand;
import net.grongubbe.tengoku.client.render.ui.element.Button;
import net.grongubbe.tengoku.client.render.ui.element.Label;
import net.grongubbe.tengoku.client.render.ui.element.Panel;
import org.joml.Vector4f;

import java.util.List;

public final class MainMenuScreen extends Screen {
    private static final Vector4f WHITE = new Vector4f(0.92f, 0.92f, 0.90f, 1);
    private static final Vector4f BLACK = new Vector4f(0.02f, 0.02f, 0.02f, 1);
    private static final Vector4f BLUE = new Vector4f(0.05f, 0.15f, 0.85f, 1);

    private final Panel banner = new Panel(BLUE);

    public MainMenuScreen(Font font, Runnable quitAction, Runnable playAction) {
        Label title = new Label("TENGOKU", font, 1, WHITE);
        title.setAnchor(0.5f, 0.5f);
        banner.addChild(title);

        Button play = new Button(WHITE, BLUE, playAction);
        play.setAnchor(0.5f, 0.5f);
        play.setSize(240, 40);

        Label playLabel = new Label("PLAY", font, 1, BLACK);
        playLabel.setAnchor(0.5f, 0.5f);
        play.addChild(playLabel);

        Button quit = new Button(WHITE, BLUE, quitAction);
        quit.setAnchor(0.5f, 0.5f);
        quit.setOffset(0, 60);
        quit.setSize(240, 40);

        Label quitLabel = new Label("QUIT", font, 1, BLACK);
        quitLabel.setAnchor(0.5f, 0.5f);
        quit.addChild(quitLabel);

        addChild(banner);
        addChild(play);
        addChild(quit);
    }

    @Override
    protected void arrangeChildren() {
        banner.setSize(width(), 160);
        super.arrangeChildren();
    }

    @Override
    protected void drawSelf(List<IUiDrawCommand> commands) {
        commands.add(new RectCommand(x(), y(), width(), height(), BLACK));
    }
}