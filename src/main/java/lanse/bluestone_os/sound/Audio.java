package lanse.bluestone_os.sound;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.DataLine;

public record Audio(DataLine line, AudioFileFormat format) {
    public double percentComplete() {
        var totalMicroseconds = format.properties().get("duration");
        if (totalMicroseconds == null) return 0.5; //idk
        return (double) line.getMicrosecondPosition() / (Long) totalMicroseconds;
    }

    public void start() {
        line.start();
    }
}
