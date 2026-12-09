package chon.group.game.audio;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Sequencer;
import javax.sound.midi.Sequence;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Synthesizer;
import javax.sound.midi.Track;

/** Creates and plays short synthesized game sound effects. */
public class SoundManager implements AutoCloseable {
    private static final float SAMPLE_RATE = 22050;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    private final List<Clip> clips = new ArrayList<>();
    private final Clip[] playerShots = new Clip[2];
    private final Clip[] enemyShots = new Clip[2];
    private final Clip[] impacts = new Clip[2];
    private final Clip[] explosions = new Clip[2];
    private Clip wave;
    private Clip victory;
    private Clip defeat;
    private Clip introTheme;
    private Sequencer introSequencer;
    private Synthesizer introSynth;
    private int playerShotIndex;
    private int enemyShotIndex;
    private int impactIndex;
    private int explosionIndex;

    public SoundManager() {
        for (int i = 0; i < 2; i++) {
            playerShots[i] = createClip(900, 420, 0.11, false);
            enemyShots[i] = createClip(330, 700, 0.14, false);
            impacts[i] = createClip(150, 65, 0.09, true);
            explosions[i] = createClip(180, 35, 0.34, true);
        }
        wave = createClip(440, 880, 0.32, false);
        victory = createClip(520, 1040, 0.55, false);
        defeat = createClip(390, 85, 0.65, false);
    }

    public void playPlayerShot() {
        play(playerShots, playerShotIndex++);
    }

    public void playEnemyShot() {
        play(enemyShots, enemyShotIndex++);
    }

    public void playImpact() {
        play(impacts, impactIndex++);
    }

    public void playExplosion() {
        play(explosions, explosionIndex++);
    }

    public void playWave() { play(wave); }
    public void playVictory() { play(victory); }
    public void playDefeat() { play(defeat); }

    public void playIntroMusic() {
        try {
            if (introSequencer == null) {
                introSynth = MidiSystem.getSynthesizer();
                introSynth.open();
                introSequencer = MidiSystem.getSequencer(false);
                introSequencer.open();
                introSequencer.getTransmitter().setReceiver(introSynth.getReceiver());
                introSequencer.setSequence(createOrchestralIntro());
                introSequencer.setTempoInBPM(100);
                introSequencer.setLoopCount(Sequencer.LOOP_CONTINUOUSLY);
            }
            introSequencer.setTickPosition(0);
            introSequencer.start();
            return;
        } catch (MidiUnavailableException | InvalidMidiDataException | IllegalStateException ignored) {
            closeMidiIntro();
        }
        if (introTheme == null) introTheme = createIntroTheme();
        if (introTheme == null) return;
        try {
            introTheme.stop();
            introTheme.setFramePosition(0);
            introTheme.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (IllegalStateException ignored) {
            // Audio hardware may be unavailable; the game should still run silently.
        }
    }

    public void stopIntroMusic() {
        if (introSequencer != null) introSequencer.stop();
        if (introTheme != null) introTheme.stop();
    }

    private void play(Clip[] pool, int index) {
        if (pool.length > 0) play(pool[Math.floorMod(index, pool.length)]);
    }

    private void play(Clip clip) {
        if (clip == null) return;
        try {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (IllegalStateException ignored) {
            // Audio hardware may be unavailable; the game should still run silently.
        }
    }

    private Clip createClip(double startFrequency, double endFrequency, double seconds, boolean noise) {
        int frames = (int) (SAMPLE_RATE * seconds);
        byte[] pcm = new byte[frames * 2];
        for (int i = 0; i < frames; i++) {
            double progress = (double) i / frames;
            double frequency = startFrequency + (endFrequency - startFrequency) * progress;
            double envelope = Math.pow(1.0 - progress, noise ? 5 : 2.2);
            double sample = noise
                    ? (Math.random() * 2.0 - 1.0)
                    : Math.sin(2.0 * Math.PI * frequency * i / SAMPLE_RATE);
            short value = (short) (sample * envelope * 10000);
            pcm[i * 2] = (byte) (value & 0xff);
            pcm[i * 2 + 1] = (byte) ((value >> 8) & 0xff);
        }

        try {
            Clip clip = AudioSystem.getClip();
            try (AudioInputStream stream = new AudioInputStream(new ByteArrayInputStream(pcm), FORMAT, frames)) {
                clip.open(stream);
            }
            clips.add(clip);
            return clip;
        } catch (LineUnavailableException | IOException | IllegalArgumentException ignored) {
            return null;
        }
    }

    /** Builds an original orchestral march with horns, strings, low brass and drums. */
    private Sequence createOrchestralIntro() throws InvalidMidiDataException {
        final int beatTicks = 480;
        final int barTicks = beatTicks * 4;
        final int[] roots = {50, 48, 46, 45, 50, 46, 43, 45};
        final int[] thirds = {3, 3, 3, 4, 3, 3, 3, 4};
        final int[] melody = {
                62, -1, 62, -1, 69, -1, 65, -1,
                60, -1, 63, -1, 67, -1, 63, -1,
                58, -1, 61, 65, 68, -1, 65, -1,
                57, -1, 61, -1, 64, -1, 67, -1,
                62, -1, 62, -1, 69, -1, 72, -1,
                70, -1, 68, -1, 65, 61, 58, -1,
                62, -1, 65, -1, 67, -1, 65, -1,
                69, -1, 64, -1, 61, -1, 62, -1
        };

        Sequence sequence = new Sequence(Sequence.PPQ, beatTicks);
        Track track = sequence.createTrack();
        MetaMessage tempo = new MetaMessage();
        tempo.setMessage(0x51, new byte[] {0x09, 0x27, (byte) 0xC0}, 3);
        track.add(new MidiEvent(tempo, 0));
        addMidi(track, ShortMessage.PROGRAM_CHANGE, 0, 60, 0, 0); // French horn
        addMidi(track, ShortMessage.PROGRAM_CHANGE, 1, 48, 0, 0); // Strings
        addMidi(track, ShortMessage.PROGRAM_CHANGE, 2, 61, 0, 0); // Brass section
        addMidi(track, ShortMessage.PROGRAM_CHANGE, 3, 42, 0, 0); // Cello
        addMidi(track, ShortMessage.CONTROL_CHANGE, 0, 7, 95, 0);
        addMidi(track, ShortMessage.CONTROL_CHANGE, 1, 7, 65, 0);
        addMidi(track, ShortMessage.CONTROL_CHANGE, 2, 7, 72, 0);
        addMidi(track, ShortMessage.CONTROL_CHANGE, 3, 7, 88, 0);
        addMidi(track, ShortMessage.CONTROL_CHANGE, 9, 7, 75, 0);

        for (int bar = 0; bar < roots.length; bar++) {
            int root = roots[bar];
            long barStart = (long) bar * barTicks;
            for (int interval : new int[] {12, 12 + thirds[bar], 19}) {
                addNote(track, 1, root + interval, 46, barStart, barTicks - 50);
            }
            for (int beat = 0; beat < 4; beat++) {
                long tick = barStart + (long) beat * beatTicks;
                addNote(track, 3, beat == 2 ? root - 5 : root - 12,
                        79, tick, beatTicks - 80);
                if (beat == 0 || beat == 2) {
                    addNote(track, 2, root + 12, 72, tick, 410);
                    addNote(track, 2, root + 12 + thirds[bar], 63, tick, 410);
                    addNote(track, 9, 36, 100, tick, 130);
                } else {
                    addNote(track, 9, 38, 82, tick, 130);
                }
            }
            if (bar == 0 || bar == 4) {
                addNote(track, 9, 41, 96, barStart, 260);
            }
        }
        for (int step = 0; step < melody.length; step++) {
            if (melody[step] < 0) continue;
            long tick = (long) step * beatTicks / 2;
            int duration = step + 1 < melody.length && melody[step + 1] < 0 ? 390 : 210;
            addNote(track, 0, melody[step], 94, tick, duration);
        }
        MetaMessage end = new MetaMessage();
        end.setMessage(0x2F, new byte[0], 0);
        track.add(new MidiEvent(end, (long) roots.length * barTicks));
        return sequence;
    }

    private void addNote(Track track, int channel, int note, int velocity,
                         long tick, int duration) throws InvalidMidiDataException {
        addMidi(track, ShortMessage.NOTE_ON, channel, note, velocity, tick);
        addMidi(track, ShortMessage.NOTE_OFF, channel, note, 0, tick + duration);
    }

    private void addMidi(Track track, int command, int channel, int data1, int data2,
                         long tick) throws InvalidMidiDataException {
        track.add(new MidiEvent(new ShortMessage(command, channel, data1, data2), tick));
    }

    private void closeMidiIntro() {
        if (introSequencer != null) {
            introSequencer.stop();
            introSequencer.close();
            introSequencer = null;
        }
        if (introSynth != null) {
            introSynth.close();
            introSynth = null;
        }
    }

    /** Backup melody when MIDI instruments are unavailable. */
    private Clip createIntroTheme() {
        final int[] melody = {
                62, -1, 62, -1, 69, -1, 65, -1,
                60, -1, 63, -1, 67, -1, 63, -1,
                58, -1, 61, 65, 68, -1, 65, -1,
                57, -1, 61, -1, 64, -1, 67, -1,
                62, -1, 62, -1, 69, -1, 72, -1,
                70, -1, 68, -1, 65, 61, 58, -1,
                62, -1, 65, -1, 67, -1, 65, -1,
                69, -1, 64, -1, 61, -1, 62, -1
        };
        final int[] bassRoots = {50, 48, 46, 45, 50, 46, 43, 45};
        final int[] chordThirds = {3, 3, 3, 4, 3, 3, 3, 4};
        final double stepSeconds = 60.0 / 100.0 / 2.0;
        final int frames = (int) (SAMPLE_RATE * stepSeconds * melody.length);
        byte[] pcm = new byte[frames * 2];

        for (int i = 0; i < frames; i++) {
            double time = (double) i / SAMPLE_RATE;
            int step = Math.min(melody.length - 1, (int) (time / stepSeconds));
            double withinStep = time - step * stepSeconds;
            int bar = step / 8;
            int root = bassRoots[bar];
            double sample = 0;

            int note = melody[step];
            if (note >= 0) {
                double frequency = midiFrequency(note);
                double envelope = Math.min(1, withinStep / 0.035)
                        * Math.min(1, (stepSeconds - withinStep) / 0.08);
                double phase = 2 * Math.PI * frequency * time;
                double brass = Math.sin(phase) + 0.4 * Math.sin(phase * 2)
                        + 0.13 * Math.sin(phase * 3);
                sample += brass * envelope * 0.18;
            }

            if (step % 2 == 0) {
                double bassEnvelope = Math.exp(-withinStep * 4.5);
                sample += Math.sin(2 * Math.PI * midiFrequency(root - 12) * time)
                        * bassEnvelope * 0.16;
                sample += Math.sin(2 * Math.PI * midiFrequency(root) * time)
                        * bassEnvelope * 0.055;
            }

            double withinBar = time - bar * stepSeconds * 8;
            double chordEnvelope = Math.min(1, withinBar / 0.15)
                    * Math.min(1, (stepSeconds * 8 - withinBar) / 0.18);
            double chord = Math.sin(2 * Math.PI * midiFrequency(root + 12) * time)
                    + Math.sin(2 * Math.PI * midiFrequency(root + 12 + chordThirds[bar]) * time)
                    + Math.sin(2 * Math.PI * midiFrequency(root + 19) * time);
            sample += chord * chordEnvelope * 0.025;

            int noiseBits = i * 1103515245 + 12345;
            double noise = ((noiseBits >>> 16) & 0x7fff) / 16384.0 - 1.0;
            if (step % 2 == 0 && withinStep < 0.06) {
                sample += noise * Math.exp(-withinStep * 65) * 0.018;
            }
            if (step % 8 == 2 || step % 8 == 6) {
                if (withinStep < 0.16) {
                    sample += noise * Math.exp(-withinStep * 18) * 0.11;
                }
            }
            if (step % 4 == 0 && withinStep < 0.18) {
                sample += Math.sin(2 * Math.PI * (83 * withinStep - 130 * withinStep * withinStep))
                        * (1 - withinStep / 0.18) * 0.17;
            }

            double fade = Math.min(1.0, Math.min(time / 0.04,
                    (frames / SAMPLE_RATE - time) / 0.04));
            short value = (short) (Math.max(-0.85, Math.min(0.85, sample * fade)) * 16000);
            pcm[i * 2] = (byte) (value & 0xff);
            pcm[i * 2 + 1] = (byte) ((value >> 8) & 0xff);
        }

        try {
            Clip clip = AudioSystem.getClip();
            try (AudioInputStream stream = new AudioInputStream(
                    new ByteArrayInputStream(pcm), FORMAT, frames)) {
                clip.open(stream);
            }
            clips.add(clip);
            return clip;
        } catch (LineUnavailableException | IOException | IllegalArgumentException ignored) {
            return null;
        }
    }

    private double midiFrequency(int midiNote) {
        return 440.0 * Math.pow(2.0, (midiNote - 69) / 12.0);
    }

    @Override
    public void close() {
        closeMidiIntro();
        for (Clip clip : clips) clip.close();
        clips.clear();
    }
}
