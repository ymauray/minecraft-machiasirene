import java.io.ByteArrayInputStream;
import java.io.File;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/**
 * Compose le chant de la sirène, entièrement par calcul : une voix qui glisse de note en note sur « aah »,
 * avec vibrato, une seconde voix plus douce et l'écho de l'eau. Deux secondes de chant, puis l'écho.
 *
 * Usage : java tools/Song.java chant.wav
 * puis : ffmpeg -i chant.wav -map_metadata -1 -c:a libvorbis -q:a 4 src/main/resources/assets/machiasirene/sounds/siren_song.ogg
 */
public class Song {
	static final int RATE = 44100;
	static final double SUNG = 2.0;
	static final double LENGTH = 2.9;
	/** Début (en secondes) et hauteur (en Hz) de chaque note : la, do, mi, ré dièse, mi, la aigu. */
	static final double[][] NOTES = {{0, 440}, {0.35, 523.25}, {0.7, 659.25}, {1.05, 622.25}, {1.25, 659.25}, {1.55, 880}};
	/** Les résonances d'une voix sur « aah » : fréquence, largeur, force. */
	static final double[][] FORMANTS = {{800, 130, 1.0}, {1150, 150, 0.55}, {2900, 250, 0.22}};

	public static void main(String[] args) throws Exception {
		double[] out = new double[(int) (LENGTH * RATE)];
		voice(out, 1.0, 0.0, 1.0);
		voice(out, 0.75, 0.06, 0.4); // une quarte plus bas, un peu en retard
		echo(out);
		double peak = 0;
		for (double s : out) {
			peak = Math.max(peak, Math.abs(s));
		}
		byte[] pcm = new byte[out.length * 2];
		for (int n = 0; n < out.length; n++) {
			double fade = Math.min(1, (out.length - n) / (0.3 * RATE));
			short s = (short) (out[n] / peak * fade * 28000);
			pcm[2 * n] = (byte) s;
			pcm[2 * n + 1] = (byte) (s >> 8);
		}
		AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
		AudioSystem.write(new AudioInputStream(new ByteArrayInputStream(pcm), format, out.length), AudioFileFormat.Type.WAVE, new File(args[0]));
	}

	/** Ajoute une voix : des harmoniques dont la force suit les résonances de la bouche. */
	static void voice(double[] out, double ratio, double delay, double gain) {
		double phase = 0;
		double pitch = NOTES[0][1];
		for (int n = 0; n < out.length; n++) {
			double t = n / (double) RATE - delay;
			if (t < 0 || t > SUNG) {
				continue;
			}
			double target = NOTES[0][1];
			for (double[] note : NOTES) {
				if (t >= note[0]) {
					target = note[1];
				}
			}
			pitch += (target - pitch) * 0.0007; // glisse d'une note à l'autre
			double f = pitch * ratio * (1 + 0.012 * Math.min(1, t * 2) * Math.sin(2 * Math.PI * 5.6 * t));
			phase += 2 * Math.PI * f / RATE;
			double sample = 0;
			for (int k = 1; k * f < 5000; k++) {
				sample += strength(k * f) / k * Math.sin(k * phase);
			}
			double envelope = Math.min(1, t / 0.12) * Math.min(1, (SUNG - t) / 0.35);
			out[n] += gain * envelope * sample;
		}
	}

	static double strength(double f) {
		double sum = 0.08;
		for (double[] formant : FORMANTS) {
			double x = (f - formant[0]) / formant[1];
			sum += formant[2] / (1 + x * x);
		}
		return sum;
	}

	/** Quelques répétitions de plus en plus faibles, comme dans une grotte. */
	static void echo(double[] out) {
		int[] delays = {1557, 2903, 4481, 6007};
		for (int delay : delays) {
			for (int n = delay; n < out.length; n++) {
				out[n] += 0.32 * out[n - delay];
			}
		}
	}
}
