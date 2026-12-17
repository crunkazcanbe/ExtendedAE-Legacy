package com.github.glodblock.eae.client.gui;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;

import java.util.function.Consumer;

/** ExtendedAE-style text box: light inset field, dark text, grey placeholder, change callback. */
public class EAETextField extends GuiTextField {

    private final FontRenderer font;
    private final int bx;
    private final int by;
    private final int bw;
    private final int bh;
    private String placeholder = "";
    private Consumer<String> onChange = s -> { };

    public EAETextField(FontRenderer font, int x, int y, int w, int h) {
        super(0, font, x + 3, y + (h - 8) / 2, w - 6, 9);
        this.font = font;
        this.bx = x;
        this.by = y;
        this.bw = w;
        this.bh = h;
        this.setEnableBackgroundDrawing(false);
        this.setTextColor(0xFFFFFF);
        this.setMaxStringLength(512);
    }

    public EAETextField placeholder(String p) {
        this.placeholder = p;
        return this;
    }

    public EAETextField onChange(Consumer<String> c) {
        this.onChange = c;
        return this;
    }

    public boolean isMouseIn(int mx, int my) {
        return mx >= this.bx && mx < this.bx + this.bw && my >= this.by && my < this.by + this.bh;
    }

    @Override
    public boolean mouseClicked(int mx, int my, int button) {
        boolean was = this.isFocused();
        this.setFocused(this.isMouseIn(mx, my));
        if (this.isFocused() && !was) {
            this.setCursorPositionEnd();
        }
        return this.isFocused();
    }

    @Override
    public boolean textboxKeyTyped(char c, int key) {
        if (!this.isFocused()) {
            return false;
        }
        String old = this.getText();
        boolean handled = super.textboxKeyTyped(c, key);
        if (!handled && (key == 28 || key == 156 || key == 1)) {
            this.setFocused(false);
        }
        if (!old.equals(this.getText())) {
            this.onChange.accept(this.getText());
        }
        return handled;
    }

    public void setText(String text, boolean silent) {
        String old = this.getText();
        super.setText(text);
        if (!silent && !old.equals(text)) {
            this.onChange.accept(text);
        }
    }

    @Override
    public void setText(String text) {
        this.setText(text, false);
    }

    @Override
    public void drawTextBox() {
        if (!this.getVisible()) {
            return;
        }
        int x2 = this.bx + this.bw;
        int y2 = this.by + this.bh;
        Gui.drawRect(this.bx, this.by, x2, y2, 0xFFF2F2F2);
        Gui.drawRect(this.bx + 1, this.by + 1, x2 - 1, y2 - 1, this.isFocused() ? 0xFF7D8299 : 0xFF9A9FB4);
        Gui.drawRect(this.bx + 1, this.by + 1, x2 - 1, this.by + 2, 0xFF6C7088);
        if (this.getText().isEmpty() && !this.isFocused() && !this.placeholder.isEmpty()) {
            this.font.drawString(this.font.trimStringToWidth(this.placeholder, this.bw - 4), this.bx + 2, this.by + (this.bh - 8) / 2, 0xD8DAE6);
        }
        super.drawTextBox();
    }
}
