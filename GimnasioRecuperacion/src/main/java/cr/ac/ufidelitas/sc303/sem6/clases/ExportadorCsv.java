package cr.ac.ufidelitas.sc303.sem6.clases;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.swing.table.TableModel;

// exporta lo que tenga un jtable a un archivo csv
// sirve para cualquier tabla del sistema, no solo membresias
public final class ExportadorCsv {

    // se usa ; porque excel en espanol lo abre directo en columnas
    public static final String SEPARADOR = ";";

    private ExportadorCsv() {
    }

    // primera linea los encabezados, despues una linea por fila
    public static int exportar(TableModel modelo, File archivo)
            throws IOException {

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(archivo, StandardCharsets.UTF_8))) {

            // marca bom para que excel lea bien las tildes en utf-8
            bw.write('\uFEFF');

            // encabezados de las columnas
            for (int c = 0; c < modelo.getColumnCount(); c++) {
                if (c > 0) {
                    bw.write(SEPARADOR);
                }
                bw.write(limpiar(modelo.getColumnName(c)));
            }
            bw.newLine();

            // datos
            for (int f = 0; f < modelo.getRowCount(); f++) {
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    if (c > 0) {
                        bw.write(SEPARADOR);
                    }
                    Object valor = modelo.getValueAt(f, c);
                    bw.write(limpiar(valor == null ? "" : valor.toString()));
                }
                bw.newLine();
            }
        }

        return modelo.getRowCount();
    }

    // si el dato trae ; o saltos de linea se cambian para no romper las columnas
    private static String limpiar(String texto) {
        return texto.replace(SEPARADOR, ",")
                .replace("\r", " ")
                .replace("\n", " ");
    }
}
