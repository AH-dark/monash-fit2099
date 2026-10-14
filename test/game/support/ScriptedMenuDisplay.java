package game.support;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.displays.Printable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * A display that records printed lines and answers menu prompts from a script.
 *
 * <p>Each scripted choice is a fragment of a menu description. When the engine's
 * menu asks for a key, the display picks the hotkey of the option, in the menu
 * printed most recently, whose description contains the next fragment. Asking for
 * a key with no script left, or scripting an option the menu does not offer, fails
 * loudly instead of blocking on the keyboard. Map drawing is ignored.
 */
public class ScriptedMenuDisplay extends Display {
    private final List<String> lines = new ArrayList<>();
    private final Deque<String> choices;
    private int menuStart = -1;

    /**
     * Creates a display that will choose the given options in order.
     *
     * @param choices fragments of the menu descriptions to select, in order
     */
    public ScriptedMenuDisplay(String... choices) {
        this.choices = new ArrayDeque<>(Arrays.asList(choices));
    }

    /**
     * Ignores map drawing.
     *
     * @param printable the object that would be drawn
     */
    @Override
    public void print(Printable printable) {
    }

    /**
     * Ignores map drawing.
     *
     * @param s the text that would be drawn
     */
    @Override
    public void print(String s) {
    }

    /**
     * Ignores map line breaks.
     */
    @Override
    public void endLine() {
    }

    /**
     * Records a printed line, noting where each menu starts.
     *
     * @param s the printed line
     */
    @Override
    public void println(String s) {
        if (s != null && s.startsWith("Page ")) {
            menuStart = lines.size();
        }
        lines.add(s);
    }

    /**
     * Returns the hotkey of the next scripted option in the latest menu.
     *
     * @return the hotkey character
     * @throws IllegalStateException if no choice is scripted or the option is absent
     */
    @Override
    public char readChar() {
        if (choices.isEmpty()) {
            throw new IllegalStateException("A menu was shown but no choice was scripted");
        }
        String wanted = choices.removeFirst();
        if (menuStart >= 0) {
            for (String line : lines.subList(menuStart, lines.size())) {
                if (line.length() > 3 && line.charAt(1) == ':' && line.substring(3).contains(wanted)) {
                    return line.charAt(0);
                }
            }
        }
        throw new IllegalStateException("The menu offered no option containing: " + wanted);
    }

    /**
     * Returns every line printed so far.
     *
     * @return the printed lines, in order
     */
    public List<String> lines() {
        return Collections.unmodifiableList(lines);
    }

    /**
     * Returns the descriptions of the options in the menu printed most recently.
     *
     * @return the option descriptions, or an empty list if no menu was shown
     */
    public List<String> lastMenuOptions() {
        List<String> options = new ArrayList<>();
        if (menuStart < 0) {
            return options;
        }
        for (String line : lines.subList(menuStart + 1, lines.size())) {
            if (line.length() > 3 && line.charAt(1) == ':') {
                options.add(line.substring(3));
            }
        }
        return options;
    }
}
