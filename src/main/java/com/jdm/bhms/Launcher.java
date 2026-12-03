package com.jdm.bhms;

import javafx.application.Application;

/** Separate entry point so the app also runs from an IDE without extra JavaFX VM options. */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
