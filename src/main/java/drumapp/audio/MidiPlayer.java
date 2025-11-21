package drumapp.audio;

import javax.sound.midi.*;

public class MidiPlayer {

	private Synthesizer sintetizador;
	private MidiChannel drums;

	public MidiPlayer() {
		try {
			sintetizador = MidiSystem.getSynthesizer();
			sintetizador.open();
			drums = sintetizador.getChannels()[9]; 
		} catch (Exception e) {
			throw new RuntimeException("Error en el MIDI", e);
		}
	}

	public void reproducirInstrumento(int nota) {
		drums.noteOn(nota, 110);
		drums.noteOff(nota);
	}

	
	public void reproducirBombo() {
		reproducirInstrumento(36);
	}

	public void reproducirCaja() {
		reproducirInstrumento(38);
	} 

	public void reproducirPlatillo() {
		reproducirInstrumento(49);
	} 

	public void close() {
		if (sintetizador != null && sintetizador.isOpen())
			sintetizador.close();
	}
}
