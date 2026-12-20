package lanse.bluestone_os.sound;

import javax.sound.sampled.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SoundManager {
    public static Audio getClip(Path path) {
        try {
            return getDataLine(path);
        } catch (IOException | LineUnavailableException | UnsupportedAudioFileException e) {
            throw new RuntimeException(e);
        }
    }

    public static Audio getDataLine(Path path) throws IOException, LineUnavailableException, UnsupportedAudioFileException {
        AudioInputStream in = AudioSystem.getAudioInputStream(path.toFile());
        final AudioFormat outFormat = getOutFormat(in.getFormat());
        final DataLine.Info info = new DataLine.Info(SourceDataLine.class, outFormat);

        final SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);

        if (line != null) {
            AudioFileFormat format = AudioSystem.getAudioFileFormat(path.toFile());
            Audio audio = new Audio(line, format);
            line.open(outFormat);
            copyStreamToLine(in, outFormat, line);
            return audio;
        } else {
            throw new IOException("Unable to create line");
        }
    }

    private static void copyStreamToLine(AudioInputStream input, AudioFormat outFormat, SourceDataLine output) {
        AudioInputStream converted = AudioSystem.getAudioInputStream(outFormat, input);
        Thread audioThread = new Thread(() -> {
            try {
                final byte[] buffer = new byte[4096];
                for (int n = 0; n != -1; n = converted.read(buffer, 0, buffer.length)) {
                    output.write(buffer, 0, n);
                }
            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, "Error streaming audio data", e);
            }
            finally {
                output.close();
                //Nothing we can do if they error, so don't even try
                try {
                    converted.close();
                } catch (IOException _) {}
                try {
                    input.close();
                } catch (IOException _) {}
            }
        });
        output.addLineListener(e -> {
            if (e.getType() == LineEvent.Type.CLOSE) {
                //in-case it is closed from elsewhere
                audioThread.interrupt();
            }
        });
        audioThread.start();
    }

    private static AudioFormat getOutFormat(AudioFormat inFormat) {
        final int ch = inFormat.getChannels();

        final float rate = inFormat.getSampleRate();
        return new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, rate, 16, ch, ch * 2, rate, false);
    }
}
