package Control;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/**
 * Reproductor MP3 local para Windows 10/11.
 * Usa el motor System.Windows.Media.MediaPlayer a traves de PowerShell.
 * El progreso se consulta al motor real, no se calcula con un reloj ficticio.
 */
public class ReproductorMp3 {

    /** Datos que el motor de Windows informa sobre el archivo que esta sonando. */
    public static final class Progreso {
        private final long posicionMs;
        private final long duracionMs;

        public Progreso(long posicionMs, long duracionMs) {
            this.posicionMs = Math.max(0L, posicionMs);
            this.duracionMs = Math.max(0L, duracionMs);
        }
        public long getPosicionMs() { return posicionMs; }
        public long getDuracionMs() { return duracionMs; }
    }

    private Process proceso;
    private Writer comandos;
    private Cancion actual;
    private boolean pausado;
    private long posicionMs;
    private long duracionMs;
    private final Consumer<String> aviso;
    private final Consumer<Progreso> onProgreso;

    /** Conserva el constructor utilizado por las otras ventanas. */
    public ReproductorMp3(Consumer<String> aviso) {
        this(aviso, null);
    }

    public ReproductorMp3(Consumer<String> aviso, Consumer<Progreso> onProgreso) {
        this.aviso = aviso;
        this.onProgreso = onProgreso;
    }

    public synchronized boolean reproducir(Cancion cancion) {
        if (cancion == null || cancion.getRutaAudio().isBlank()) {
            informar("Audio no disponible para esta cancion.");
            return false;
        }
        File archivo = new File(cancion.getRutaAudio());
        if (!archivo.isFile()) {
            informar("Archivo MP3 no encontrado. Modifica la cancion para asociarlo.");
            return false;
        }
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
            informar("Reproduccion MP3 integrada disponible en Windows.");
            return false;
        }
        if (cancion.getClave().equals(actual == null ? "" : actual.getClave()) && pausado
                && proceso != null && proceso.isAlive()) {
            enviar("PLAY");
            pausado = false;
            informar("Reanudando: " + cancion.getTitulo());
            return true;
        }
        detener();
        try {
            // La ruta se codifica para aceptar espacios, tildes y comillas.
            String ruta64 = Base64.getEncoder().encodeToString(
                    archivo.getAbsolutePath().getBytes(StandardCharsets.UTF_8));
            String ps = "$ErrorActionPreference='Stop';"
                    + "try {"
                    + "Add-Type -AssemblyName PresentationCore;"
                    + "$s=[Text.Encoding]::UTF8.GetString([Convert]::FromBase64String('" + ruta64 + "'));"
                    + "$m=New-Object System.Windows.Media.MediaPlayer;"
                    + "$m.Open([Uri]::new($s));$m.Volume=0.8;$m.Play();"
                    + "[Console]::Out.WriteLine('READY');"
                    + "while($true){$c=[Console]::ReadLine();if($null -eq $c){break};"
                    + "if($c -eq 'PAUSE'){$m.Pause()}"
                    + "elseif($c -eq 'PLAY'){$m.Play()}"
                    + "elseif($c -eq 'STATUS'){"
                    + "$p=[long][Math]::Max(0,$m.Position.TotalMilliseconds);"
                    + "$d=0;if($m.NaturalDuration.HasTimeSpan){"
                    + "$d=[long][Math]::Max(0,$m.NaturalDuration.TimeSpan.TotalMilliseconds)};"
                    + "[Console]::Out.WriteLine('POS|'+$p+'|'+$d)"
                    + "}"
                    + "elseif($c.StartsWith('SEEK|')){"
                    + "$n=[long]::Parse($c.Substring(5),[Globalization.CultureInfo]::InvariantCulture);"
                    + "if($m.NaturalDuration.HasTimeSpan){"
                    + "$n=[long][Math]::Min($n,$m.NaturalDuration.TimeSpan.TotalMilliseconds)};"
                    + "$m.Position=[TimeSpan]::FromMilliseconds([Math]::Max(0,$n));"
                    + "$sp=[long][Math]::Max(0,$m.Position.TotalMilliseconds);"
                    + "$sd=0;if($m.NaturalDuration.HasTimeSpan){"
                    + "$sd=[long][Math]::Max(0,$m.NaturalDuration.TimeSpan.TotalMilliseconds)};"
                    + "[Console]::Out.WriteLine('POS|'+$sp+'|'+$sd)"
                    + "}"
                    + "elseif($c -eq 'STOP'){break}"
                    + "};$m.Stop();$m.Close()"
                    + "}catch{[Console]::Out.WriteLine('ERROR: '+$_.Exception.Message);exit 1}";
            String comando64 = Base64.getEncoder().encodeToString(
                    ps.getBytes(StandardCharsets.UTF_16LE));
            proceso = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-STA",
                    "-EncodedCommand", comando64).redirectErrorStream(true).start();
            comandos = new OutputStreamWriter(proceso.getOutputStream(), StandardCharsets.UTF_8);
            final Process procesoInicial = proceso;
            final String titulo = cancion.getTitulo();
            actual = cancion;
            pausado = false;
            posicionMs = 0L;
            duracionMs = (long) cancion.getDuracionSegundos() * 1000L;
            informarProgreso(new Progreso(posicionMs, duracionMs));
            Thread lector = new Thread(() -> {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(
                        procesoInicial.getInputStream(), StandardCharsets.UTF_8))) {
                    String linea;
                    while ((linea = br.readLine()) != null) {
                        synchronized (ReproductorMp3.this) {
                            if (proceso != procesoInicial) break;
                        }
                        if (linea.startsWith("ERROR:")) {
                            informar("Error de audio: " + linea.substring(6).trim());
                        } else if (linea.equals("READY")) {
                            informar("Reproduciendo: " + titulo);
                        } else if (linea.startsWith("POS|")) {
                            actualizarProgresoDesdeWindows(linea, procesoInicial);
                        }
                    }
                } catch (IOException ignored) { }
            }, "lectura-reproductor");
            lector.setDaemon(true);
            lector.start();
            informar("Abriendo MP3: " + titulo);
            return true;
        } catch (IOException ex) {
            detener();
            informar("No se pudo iniciar el reproductor de Windows: " + ex.getMessage());
            return false;
        }
    }

    private void actualizarProgresoDesdeWindows(String linea, Process procesoDeLectura) {
        String[] partes = linea.split("\\|", -1);
        if (partes.length != 3) return;
        try {
            long nuevaPosicion = Math.max(0L, Long.parseLong(partes[1]));
            long nuevaDuracion = Math.max(0L, Long.parseLong(partes[2]));
            Progreso progreso;
            synchronized (this) {
                if (proceso != procesoDeLectura || actual == null) return;
                posicionMs = nuevaPosicion;
                if (nuevaDuracion > 0L) duracionMs = nuevaDuracion;
                progreso = new Progreso(posicionMs, duracionMs);
            }
            informarProgreso(progreso);
        } catch (NumberFormatException ignored) { }
    }

    /** El temporizador Swing de la biblioteca llama a este metodo periodicamente. */
    public synchronized void solicitarProgreso() {
        if (proceso != null && proceso.isAlive()) enviar("STATUS");
    }

    /** Adelanta o retrocede el MP3 en milisegundos. */
    public synchronized void irA(long destinoMs) {
        if (proceso == null || !proceso.isAlive() || actual == null) return;
        long destino = Math.max(0L, Math.min(destinoMs, duracionMs));
        enviar("SEEK|" + destino);
    }

    public synchronized void alternarPausa() {
        if (proceso == null || !proceso.isAlive()) {
            informar("Selecciona una cancion con audio MP3 disponible.");
            return;
        }
        pausado = !pausado;
        enviar(pausado ? "PAUSE" : "PLAY");
        informar((pausado ? "En pausa: " : "Reproduciendo: ") + actual.getTitulo());
    }

    private void enviar(String texto) {
        if (comandos == null) return;
        try {
            comandos.write(texto + "\n");
            comandos.flush();
        } catch (IOException ex) {
            informar("Error al controlar la reproduccion: " + ex.getMessage());
        }
    }

    public synchronized void detener() {
        if (proceso != null && proceso.isAlive()) {
            enviar("STOP");
            proceso.destroy();
        }
        proceso = null;
        comandos = null;
        actual = null;
        pausado = false;
        posicionMs = 0L;
        duracionMs = 0L;
        informarProgreso(new Progreso(0L, 0L));
    }

    public synchronized boolean estaSonando() {
        return proceso != null && proceso.isAlive() && !pausado;
    }

    public synchronized Cancion getActual() { return actual; }

    private void informar(String texto) {
        if (aviso != null) SwingUtilities.invokeLater(() -> aviso.accept(texto));
    }

    private void informarProgreso(Progreso progreso) {
        if (onProgreso != null) SwingUtilities.invokeLater(() -> onProgreso.accept(progreso));
    }
}
