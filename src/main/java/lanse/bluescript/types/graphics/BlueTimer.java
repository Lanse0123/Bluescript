package lanse.bluescript.types.graphics;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

public class BlueTimer extends BlueObject {

    public BlueTimer(BlueClass clazz) {
        super(clazz);
    }

    //TODO - this should be a class that lets you make an asynchronous timer, kinda like how CentralTick is set up with
    // tickTask = TICK_SCHEDULER.scheduleWithFixedDelay(CentralTick::centralTick, 0, periodMillis, TimeUnit.MILLISECONDS);
    // but less verbose because wtf is that lol

    @Override
    public String toString() {
        //TODO - fix
        return "";
    }
}
