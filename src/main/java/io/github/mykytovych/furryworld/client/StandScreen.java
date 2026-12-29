package io.github.mykytovych.furryworld.client;

import io.github.mykytovych.furryworld.item.FursuitPart;
import io.github.mykytovych.furryworld.network.CompleteRequestPayload;
import io.github.mykytovych.furryworld.network.StandPayload;
import io.github.mykytovych.furryworld.network.TakePatternPayload;
import io.github.mykytovych.furryworld.world.ReputationLevel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Shows the reputation of the player and the requests of the day. */
public class StandScreen extends Screen {
    private static final int WIDTH = 256;
    private static final int MARGIN = 12;
    private static final int LINE_HEIGHT = 10;
    private static final int BAR_Y = 40;
    private static final int BAR_HEIGHT = 5;
    private static final int DESCRIPTION_Y = 51;
    private static final int ROW_HEIGHT = 24;
    private static final int BUTTON_WIDTH = 60;
    private static final int BUTTON_HEIGHT = 18;
    private static final int PATTERNS_HEIGHT = PatternButton.SIZE + 14;
    private static final int PATTERN_GAP = 4;

    private static final int COLOR_FRAME = 0xFF5B3D25;
    private static final int COLOR_FRAME_LIGHT = 0xFF85603A;
    private static final int COLOR_PAPER = 0xFFF2EAD0;
    private static final int COLOR_ROW = 0xFFE4D9B8;
    private static final int COLOR_TEXT = 0xFF3B2A1B;
    private static final int COLOR_TEXT_LIGHT = 0xFF8A7552;
    private static final int COLOR_DONE = 0xFF2B7A3B;

    private StandPayload stand;
    private final List<Button> buttons = new ArrayList<>();
    private final List<PatternButton> patternButtons = new ArrayList<>();
    private List<FormattedCharSequence> description = List.of();
    private int left;
    private int top;
    private int panelHeight;

    private StandScreen(StandPayload stand) {
        super(Component.translatable("block.furry_world.settlement_stand"));
        this.stand = stand;
    }

    public static void receive(StandPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gui.screen() instanceof StandScreen screen && screen.stand.stand().equals(payload.stand())) {
            screen.stand = payload;
            screen.rebuildWidgets();
        } else if (payload.open()) {
            minecraft.gui.setScreen(new StandScreen(payload));
        }
    }

    @Override
    protected void init() {
        ReputationLevel level = ReputationLevel.of(stand.reputation());
        Component text = stand.population().inhabited() ? level.description() : Component.translatable("gui.furry_world.stand.abandoned");
        description = new ArrayList<>(font.split(text, WIDTH - 2 * MARGIN));
        if (stand.population().inhabited()) {
            description.addAll(font.split(describePopulation(), WIDTH - 2 * MARGIN));
        }
        panelHeight = stand.population().inhabited() ? requestsY() + stand.requests().size() * ROW_HEIGHT + PATTERNS_HEIGHT
                : DESCRIPTION_Y + description.size() * LINE_HEIGHT + MARGIN;
        left = (width - WIDTH) / 2;
        top = (height - panelHeight) / 2;

        buttons.clear();
        for (int i = 0; i < stand.requests().size(); i++) {
            int index = i;
            Button button = Button.builder(Component.translatable("gui.furry_world.stand.give"),
                            pressed -> ClientPacketDistributor.sendToServer(new CompleteRequestPayload(stand.stand(), stand.day(), index)))
                    .bounds(left + WIDTH - MARGIN - BUTTON_WIDTH - 2, top + requestsY() + i * ROW_HEIGHT + 2, BUTTON_WIDTH, BUTTON_HEIGHT)
                    .build();
            button.setVisible(!stand.requests().get(i).completed());
            buttons.add(addRenderableWidget(button));
        }
        patternButtons.clear();
        if (stand.population().inhabited()) {
            FursuitPart[] parts = FursuitPart.values();
            int x = left + WIDTH - MARGIN - parts.length * (PatternButton.SIZE + PATTERN_GAP) + PATTERN_GAP;
            for (FursuitPart part : parts) {
                PatternButton button = new PatternButton(x, top + patternsY(), part, level.compareTo(part.level()) >= 0,
                        pressed -> ClientPacketDistributor.sendToServer(new TakePatternPayload(stand.stand(), part)));
                patternButtons.add(addRenderableWidget(button));
                x += PatternButton.SIZE + PATTERN_GAP;
            }
        }
        updateButtons();
    }

    private Component describePopulation() {
        int residents = stand.population().residents();
        int beds = stand.population().beds();
        String key = beds > residents ? "gui.furry_world.stand.population.growing" : "gui.furry_world.stand.population.full";
        return Component.translatable(key, residents, beds);
    }

    private int patternsY() {
        return requestsY() + stand.requests().size() * ROW_HEIGHT + 4;
    }

    /** Where the first request starts. It depends on how many lines the description takes. */
    private int requestsY() {
        return DESCRIPTION_Y + description.size() * LINE_HEIGHT + 20;
    }

    @Override
    public void tick() {
        updateButtons();
    }

    private void updateButtons() {
        for (int i = 0; i < buttons.size(); i++) {
            StandPayload.Request request = stand.requests().get(i);
            buttons.get(i).active = countItems(request) >= request.count();
        }
        patternButtons.forEach(button -> button.update(minecraft.player));
    }

    private int countItems(StandPayload.Request request) {
        return minecraft.player.getInventory().countItem(request.item().value());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.fill(left - 4, top - 4, left + WIDTH + 4, top + panelHeight + 4, COLOR_FRAME);
        graphics.fill(left - 2, top - 2, left + WIDTH + 2, top + panelHeight + 2, COLOR_FRAME_LIGHT);
        graphics.fill(left, top, left + WIDTH, top + panelHeight, COLOR_PAPER);
        // Buttons are drawn right after the background, so the rows have to be ready by then.
        for (int i = 0; i < stand.requests().size(); i++) {
            int y = top + requestsY() + i * ROW_HEIGHT;
            graphics.fill(left + MARGIN, y, left + WIDTH - MARGIN, y + ROW_HEIGHT - 2, COLOR_ROW);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        drawCentered(graphics, title, top + 10, COLOR_TEXT);
        renderReputation(graphics);
        if (!stand.population().inhabited()) {
            return;
        }
        int requestsY = top + requestsY();
        graphics.text(font, Component.translatable("gui.furry_world.stand.requests"), left + MARGIN, requestsY - 12, COLOR_TEXT, false);
        for (int i = 0; i < stand.requests().size(); i++) {
            renderRequest(graphics, stand.requests().get(i), requestsY + i * ROW_HEIGHT);
        }
        graphics.text(font, Component.translatable("gui.furry_world.stand.patterns"), left + MARGIN, top + patternsY() + 7, COLOR_TEXT, false);
    }

    private void renderReputation(GuiGraphicsExtractor graphics) {
        int points = stand.reputation();
        ReputationLevel level = ReputationLevel.of(points);
        ReputationLevel[] levels = ReputationLevel.values();
        ReputationLevel next = level.ordinal() + 1 < levels.length ? levels[level.ordinal() + 1] : null;
        // The paper is light, so the color of the level only fills the bar.
        graphics.text(font, level.displayName(), left + MARGIN, top + 28, COLOR_TEXT, false);
        Component text = next == null || level == ReputationLevel.ENEMY ? Component.translatable("gui.furry_world.stand.points", points)
                : Component.translatable("gui.furry_world.stand.points_to_next", points, next.minPoints(), next.displayName());
        graphics.text(font, text, left + WIDTH - MARGIN - font.width(text), top + 28, COLOR_TEXT_LIGHT, false);

        float progress = level == ReputationLevel.ENEMY || next == null ? 1.0F
                : (float) (points - level.minPoints()) / (next.minPoints() - level.minPoints());
        int barWidth = WIDTH - 2 * MARGIN;
        graphics.fill(left + MARGIN, top + BAR_Y, left + MARGIN + barWidth, top + BAR_Y + BAR_HEIGHT, COLOR_FRAME);
        graphics.fill(left + MARGIN, top + BAR_Y, left + MARGIN + Mth.ceil(barWidth * progress), top + BAR_Y + BAR_HEIGHT,
                0xFF000000 | TextColor.fromLegacyFormat(level.color()).getValue());

        for (int i = 0; i < description.size(); i++) {
            graphics.text(font, description.get(i), left + MARGIN, top + DESCRIPTION_Y + i * LINE_HEIGHT, COLOR_TEXT_LIGHT, false);
        }
    }

    private void renderRequest(GuiGraphicsExtractor graphics, StandPayload.Request request, int y) {
        ItemStack stack = new ItemStack(request.item());
        int x = left + MARGIN;
        graphics.item(stack, x + 3, y + 3);
        int textX = x + 24;
        int textWidth = WIDTH - 2 * MARGIN - 24 - BUTTON_WIDTH - 6;
        Component items = Component.translatable("gui.furry_world.stand.items", stack.getHoverName(), Math.min(countItems(request), request.count()), request.count());
        Component line = request.completed() ? stack.getHoverName() : items;
        graphics.text(font, font.split(line, textWidth).getFirst(), textX, y + 3, COLOR_TEXT, false);
        graphics.text(font, request.asker(), textX, y + 12, COLOR_TEXT_LIGHT, false);
        if (request.completed()) {
            Component done = Component.translatable("gui.furry_world.stand.done");
            graphics.text(font, done, left + WIDTH - MARGIN - 2 - BUTTON_WIDTH / 2 - font.width(done) / 2, y + 7, COLOR_DONE, false);
        }
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        if (mouseX >= x + 3 && mouseX < x + 19 && mouseY >= y + 3 && mouseY < y + 19) {
            graphics.setTooltipForNextFrame(font, stack, mouseX, mouseY);
        }
    }

    /** The vanilla method always adds a shadow, which looks dirty on paper. */
    private void drawCentered(GuiGraphicsExtractor graphics, Component text, int y, int color) {
        graphics.text(font, text, left + (WIDTH - font.width(text)) / 2, y, color, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
