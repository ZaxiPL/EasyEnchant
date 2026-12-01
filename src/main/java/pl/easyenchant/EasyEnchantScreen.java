package pl.easyenchant;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EasyEnchantScreen extends Screen {
	private static final int MAX_RESULTS = 8;
	private static final int LIST_TOP = 60;
	private static final int LINE_H = 12;

	private TextFieldWidget input;
	private final List<RegistryEntry<Enchantment>> matches = new ArrayList<>();
	private RegistryEntry<Enchantment> selected;
	private int level = 1;
	private String lastQuery = "";

	public EasyEnchantScreen() {
		super(Text.literal("EasyEnchant"));
	}

	@Override
	protected void init() {
		input = new TextFieldWidget(textRenderer, width / 2 - 100, 30, 200, 20, Text.literal("Enchant"));
		input.setPlaceholder(Text.literal("np. ostrość, mending, sharpness..."));
		input.setMaxLength(40);
		input.setText(lastQuery);
		input.setChangedListener(this::search);
		addDrawableChild(input);
		setInitialFocus(input);

		int y = LIST_TOP + MAX_RESULTS * LINE_H + 10;
		addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> changeLevel(-1))
				.dimensions(width / 2 - 50, y, 20, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> changeLevel(1))
				.dimensions(width / 2 + 30, y, 20, 20).build());

		search(lastQuery);
	}

	private Registry<Enchantment> registry() {
		return client.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
	}

	private void search(String query) {
		lastQuery = query;
		matches.clear();
		String q = query.toLowerCase(Locale.ROOT).trim();
		registry().streamEntries().forEach(entry -> {
			if (matches.size() >= MAX_RESULTS) return;
			String name = entry.value().description().getString().toLowerCase(Locale.ROOT);
			String id = entry.getKey().map(k -> k.getValue().getPath()).orElse("");
			if (q.isEmpty() || name.contains(q) || id.contains(q)) {
				matches.add(entry);
			}
		});
		if (selected == null || !matches.contains(selected)) {
			selected = matches.isEmpty() ? null : matches.get(0);
		}
		clampLevel();
	}

	private void changeLevel(int d) {
		level += d;
		clampLevel();
	}

	private void clampLevel() {
		int max = selected == null ? 1 : selected.value().getMaxLevel();
		level = Math.max(1, Math.min(level, max));
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		for (int i = 0; i < matches.size(); i++) {
			int y = LIST_TOP + i * LINE_H;
			if (mx >= width / 2.0 - 100 && mx <= width / 2.0 + 100 && my >= y && my < y + LINE_H) {
				selected = matches.get(i);
				clampLevel();
				return true;
			}
		}
		return super.mouseClicked(mx, my, button);
	}

	/** Minimalna liczba półek, przy której slot 3 może osiągnąć poziom {@code target}. */
	private static int bookshelvesFor(int target) {
		for (int b = 0; b <= 15; b++) {
			int maxBase = 8 + b / 2 + b;
			if (maxBase >= target) return b;
		}
		return 15;
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		int cx = width / 2;

		ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("EasyEnchant"), cx, 12, 0xFFFFFF);

		for (int i = 0; i < matches.size(); i++) {
			RegistryEntry<Enchantment> e = matches.get(i);
			int y = LIST_TOP + i * LINE_H;
			boolean sel = e == selected;
			if (sel) ctx.fill(cx - 100, y - 1, cx + 100, y + LINE_H - 1, 0x80FFFFFF);
			ctx.drawTextWithShadow(textRenderer, e.value().description(), cx - 96, y + 1, sel ? 0xFFFF55 : 0xAAAAAA);
		}

		int y = LIST_TOP + MAX_RESULTS * LINE_H + 16;
		if (selected == null) {
			ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Nie znaleziono enchantu"), cx, y, 0xFF5555);
			return;
		}

		ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Poziom: " + level + " / " + selected.value().getMaxLevel()), cx, y, 0xFFFFFF);

		int minPower = selected.value().getMinPower(level);
		int need = Math.max(1, minPower);
		y += 30;

		if (need > 30) {
			ctx.drawCenteredTextWithShadow(textRenderer,
					Text.literal("Nie do zdobycia ze stołu (wymaga " + need + " lvl) - kowadło / loot"), cx, y, 0xFF5555);
			return;
		}

		int shelves = bookshelvesFor(need);
		ctx.drawCenteredTextWithShadow(textRenderer,
				Text.literal("Min. poziom w stole: " + need), cx, y, 0x55FFFF);
		ctx.drawCenteredTextWithShadow(textRenderer,
				Text.literal("Półek z książkami: " + shelves + (shelves == 15 ? " (maks.)" : "")), cx, y + 14, 0x55FF55);
		ctx.drawCenteredTextWithShadow(textRenderer,
				Text.literal("Wybierz 3. slot. Trafienie zależy od losowości i przedmiotu."), cx, y + 32, 0x888888);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
