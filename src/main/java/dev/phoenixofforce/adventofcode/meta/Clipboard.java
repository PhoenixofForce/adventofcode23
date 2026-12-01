package dev.phoenixofforce.adventofcode.meta;

import lombok.extern.slf4j.Slf4j;

import java.awt.*;
import java.awt.datatransfer.StringSelection;

@Slf4j
public class Clipboard {

    public static void save(String theString) {
        try {
            StringSelection selection = new StringSelection(theString);
            java.awt.datatransfer.Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(selection, selection);
        } catch (Exception ignored) {
            log.warn("Could not copy answer to clipboard");
        }
    }

}
