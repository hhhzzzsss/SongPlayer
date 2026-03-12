package com.github.hhhzzzsss.songplayer.item;

import com.github.hhhzzzsss.songplayer.Util;
import com.github.hhhzzzsss.songplayer.playing.SongHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

import java.io.IOException;
import java.util.Arrays;

public class SongItemConfirmationScreen extends Screen {
    private ItemStack stack;
    private SongItemLoaderThread loaderThread;
    private Text[] unloadedText;
    private Text[] loadedText;
    private boolean loaded = false;

    private static final Text CONFIRM = Text.literal("Play");
    private static final Text CANCEL = Text.literal("Cancel");

    public SongItemConfirmationScreen(ItemStack stack) throws IOException, IllegalArgumentException {
        super(Text.literal("Use song item"));
        this.stack = stack;
        this.loaderThread = new SongItemLoaderThread(stack);
        this.loaderThread.start();
    }

    @Override
    protected void init() {
        super.init();
        String unloadedMessage = "§7Loading song...";
        this.unloadedText = new Text[] {Text.literal(unloadedMessage)};
    }

    private void addButtons(int y) {
        int centerX = this.width / 2;

        this.addDrawableChild(ButtonWidget.builder(CONFIRM, button -> {
            SongHandler.getInstance().loadSong(loaderThread);
            this.client.setScreen(null);
        }).dimensions(centerX - 105, y, 100, 20).build());

        this.addDrawableChild(ButtonWidget.builder(CANCEL, button -> {
            this.client.setScreen(null);
        }).dimensions(centerX + 5, y, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(textRenderer, this.title, this.width / 2, 40, 0xFFFFFF);

        if (!loaderThread.isAlive()) {
            if (loaderThread.exception != null) {
                Util.showChatMessage("§cError loading song item: §4" + loaderThread.exception.getMessage());
                this.client.setScreen(null);
                return;
            }
            else if (loadedText == null) {
                String[] loadedMessages = {
                        "§3" + loaderThread.song.name,
                        String.format("§7Max notes per second: %s%d", getNumberColor(loaderThread.maxNotesPerSecond), loaderThread.maxNotesPerSecond),
                        String.format("§7Avg notes per second: %s%.2f", getNumberColor(loaderThread.avgNotesPerSecond), loaderThread.avgNotesPerSecond),
                };
                this.loadedText = Arrays.stream(loadedMessages).map(Text::literal).toArray(Text[]::new);

                int loadedTextHeight = this.loadedText.length * this.textRenderer.fontHeight;
                addButtons(60 + loadedTextHeight + 12);

                loaded = true;
            }
        }

        if (loaded) {
            drawCenteredLines(context, loadedText, 60, 9, 0xFFFFFF);
        }
        else {
            drawCenteredLines(context, unloadedText, 60, 9, 0xFFFFFF);
        }
    }

    private void drawCenteredLines(DrawContext context, Text[] lines, int startY, int lineHeight, int color) {
        for (int i = 0; i < lines.length; i++) {
            context.drawCenteredTextWithShadow(textRenderer, lines[i], this.width / 2, startY + i * lineHeight, color);
        }
    }

    public String getNumberColor(double number) {
        if (number < 50) {
            return "§a";
        }
        else if (number < 100) {
            return "§e";
        }
        else if (number < 300) {
            return "§6";
        }
        else if (number < 600) {
            return "§c";
        }
        else {
            return "§4";
        }

    }
}
