package com.tasktracker.cli;

import com.tasktracker.service.TaskServiceImpl;

import java.util.Scanner;

/**
 * Entry point – keeps main() minimal.
 */
public class Application {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MenuHandler handler = new MenuHandler(new TaskServiceImpl(), scanner);
        handler.run();
    }
}
