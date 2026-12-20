package com.campus.events.model.command;

public class CommandInvoker {
    private Command command;

    public void setCommand(Command c) {
        this.command = c;
    }

    public void trigger() {
        if (command != null)
            command.execute();
    }

}
