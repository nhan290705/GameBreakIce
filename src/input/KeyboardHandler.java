package input;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.util.HashSet;
import java.util.Set;

public class KeyboardHandler {
    private final Set<Integer> pressedKeys = new HashSet<>();

    public void bind(JComponent component, String keyStroke, int keyCode) {
        component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyStroke), keyStroke);

        component.getActionMap().put(keyStroke, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressedKeys.add(keyCode);
            }
        });
    }

    public boolean isPressed(int keyCode) {
        return pressedKeys.contains(keyCode);
    }

    public void consume(int keyCode) {
        pressedKeys.remove(keyCode);
    }

    public void clearAll() {
        pressedKeys.clear();
    }
}