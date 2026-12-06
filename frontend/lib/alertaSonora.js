// "Suave alerta auditiva" que piden los flujos alternativos de los CU de alta.
// Se genera con la Web Audio API: no hace falta ningún archivo de sonido.

export function emitirAlertaSonora() {
  if (typeof window === "undefined") return;
  const Contexto = window.AudioContext ?? window.webkitAudioContext;
  if (!Contexto) return;

  const ctx = new Contexto();
  const oscilador = ctx.createOscillator();
  const volumen = ctx.createGain();

  oscilador.type = "sine";
  oscilador.frequency.value = 660;
  // Sube y baja el volumen suavemente para que no "golpee" (volumen máx. 0.15 de 1).
  volumen.gain.setValueAtTime(0, ctx.currentTime);
  volumen.gain.linearRampToValueAtTime(0.15, ctx.currentTime + 0.02);
  volumen.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.3);

  oscilador.connect(volumen).connect(ctx.destination);
  oscilador.start();
  oscilador.stop(ctx.currentTime + 0.3);
  oscilador.onended = () => ctx.close();
}
