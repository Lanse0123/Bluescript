package lanse.bluestone_os.sound;

import com.jcraft.jogg.Packet;
import com.jcraft.jogg.Page;
import com.jcraft.jogg.StreamState;
import com.jcraft.jogg.SyncState;
import com.jcraft.jorbis.Block;
import com.jcraft.jorbis.Comment;
import com.jcraft.jorbis.DspState;
import com.jcraft.jorbis.Info;
import lanse.FilenameUtils;
import org.jetbrains.annotations.NotNull;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SoundManager {
    public static Clip getClip(Path path) {
        try {
            String extension = FilenameUtils.extension(path);
            return switch (extension) {
                case "wav" -> getWavClip(path);
                case "ogg" -> getOggClip(path);
                default -> throw new RuntimeException("Unsupported audio file format " + extension);
            };
        } catch (IOException | LineUnavailableException | UnsupportedAudioFileException e) {
            throw new RuntimeException(e);
        }
    }

    @NotNull
    private static Clip getWavClip(Path path) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        Clip clip = AudioSystem.getClip();
        clip.open(AudioSystem.getAudioInputStream(path.toFile()));
        return clip;
    }


    public static Clip getOggClip(Path path) throws IOException, LineUnavailableException {
        byte[] audio = Files.readAllBytes(path);

        SyncState sync = new SyncState();
        StreamState stream = new StreamState();
        Page page = new Page();
        Packet packet = new Packet();

        Info info = new Info();
        Comment comment = new Comment();

        DspState dsp = new DspState();
        Block block = new Block(dsp);

        boolean streamInitialized = false;
        boolean dspInitialized = false;
        boolean headersComplete = false;

        try {
            sync.init();
            info.init();
            comment.init();

            ByteArrayOutputStream pcmOutput = new ByteArrayOutputStream();

            int headerCount = 0;
            int offset = 0;
            int serialNumber = -1;

            while (offset < audio.length || sync.pageout(page) == 1) {
                if (offset < audio.length) {
                    int length = Math.min(4096, audio.length - offset);

                    int index = sync.buffer(length);

                    if (index < 0) {
                        throw new IOException("JOrbis synchronization buffer failed.");
                    }

                    System.arraycopy(audio, offset, sync.data, index, length);

                    sync.wrote(length);
                    offset += length;
                }

                while (sync.pageout(page) == 1) {
                    if (!streamInitialized) {
                        serialNumber = page.serialno();

                        stream.init(serialNumber);
                        streamInitialized = true;
                    }

                    if (page.serialno() != serialNumber) {
                        throw new IOException("Multiple OGG logical streams are not supported.");
                    }

                    if (stream.pagein(page) < 0) {
                        throw new IOException("Failed to submit OGG page.");
                    }

                    while (stream.packetout(packet) == 1) {
                        if (!headersComplete) {
                            if (info.synthesis_headerin(comment, packet) < 0) {
                                throw new IOException("Invalid Vorbis header.");
                            }

                            headerCount++;

                            if (headerCount == 3) {
                                dsp.synthesis_init(info);
                                block.init(dsp);

                                dspInitialized = true;
                                headersComplete = true;
                            }

                            continue;
                        }

                        if (block.synthesis(packet) == 0) {
                            dsp.synthesis_blockin(block);
                        }

                        float[][][] pcm = new float[1][][];
                        int[] pcmIndex = new int[info.channels];

                        while (dsp.synthesis_pcmout(pcm, pcmIndex) > 0) {
                            float[][] channels = pcm[0];

                            int samples = dsp.synthesis_pcmout(pcm, pcmIndex);
                            int channelCount = info.channels;

                            byte[] buffer = new byte[samples * channelCount * 2];
                            int outputIndex = 0;

                            for (int i = 0; i < samples; i++) {
                                for (int channel = 0; channel < channelCount; channel++) {
                                    float sample = channels[channel][pcmIndex[channel] + i];
                                    int value = (int) (sample * 32767.0f);
                                    if (value > 32767) value = 32767;
                                    if (value < -32768) value = -32768;
                                    buffer[outputIndex++] = (byte) (value & 0xFF);
                                    buffer[outputIndex++] = (byte) ((value >>> 8) & 0xFF);
                                }
                            }

                            pcmOutput.write(buffer, 0, outputIndex);
                            dsp.synthesis_read(samples);
                        }
                    }
                }
            }

            if (!headersComplete) {
                throw new IOException("Incomplete or invalid OGG Vorbis file.");
            }

            byte[] pcmData = pcmOutput.toByteArray();

            if (pcmData.length == 0) {
                throw new IOException("Decoded audio contains no PCM data.");
            }

            AudioFormat pcmFormat = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, info.rate, 16,
                    info.channels, info.channels * 2, info.rate, false);

            try (AudioInputStream pcmStream = new AudioInputStream(new ByteArrayInputStream(pcmData), pcmFormat, pcmData.length / pcmFormat.getFrameSize())) {
                Clip clip = AudioSystem.getClip();
                clip.open(pcmStream);
                return clip;
            }
        } finally {
            if (dspInitialized) {
                block.clear();
                dsp.clear();
            }

            if (streamInitialized) {
                stream.clear();
            }

            sync.clear();
            info.clear();
        }
    }
}
