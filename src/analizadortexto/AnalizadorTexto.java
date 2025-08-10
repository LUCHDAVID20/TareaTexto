
package analizadortexto;

import java.awt.*;
import java.io.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.text.Normalizer;

public class AnalizadorTexto extends JFrame {
    private JTextArea textArea;
    private JFileChooser fileChooser = new JFileChooser();
    private File currentFile = null;

    public AnalizadorTexto() {
        setTitle("Analizador de Texto - Clave Murciélago");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        textArea = new JTextArea();
        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();

        JMenu archivoMenu = new JMenu("Archivo");
        JMenuItem abrirItem = new JMenuItem("Abrir");
        JMenuItem guardarItem = new JMenuItem("Guardar");
        JMenuItem guardarComoItem = new JMenuItem("Guardar como");

        abrirItem.addActionListener(e -> abrirArchivo());
        guardarItem.addActionListener(e -> guardarArchivo());
        guardarComoItem.addActionListener(e -> guardarArchivoComo());

        archivoMenu.add(abrirItem);
        archivoMenu.add(guardarItem);
        archivoMenu.add(guardarComoItem);

        JMenu editarMenu = new JMenu("Editar");
        JMenuItem copiarItem = new JMenuItem("Copiar");
        JMenuItem cortarItem = new JMenuItem("Cortar");
        JMenuItem pegarItem = new JMenuItem("Pegar");
        JMenuItem buscarItem = new JMenuItem("Buscar");
        JMenuItem reemplazarItem = new JMenuItem("Reemplazar");

        copiarItem.addActionListener(e -> textArea.copy());
        cortarItem.addActionListener(e -> textArea.cut());
        pegarItem.addActionListener(e -> textArea.paste());
        buscarItem.addActionListener(e -> buscarPalabra());
        reemplazarItem.addActionListener(e -> reemplazarPalabra());

        editarMenu.add(copiarItem);
        editarMenu.add(cortarItem);
        editarMenu.add(pegarItem);
        editarMenu.add(buscarItem);
        editarMenu.add(reemplazarItem);

        menuBar.add(archivoMenu);
        menuBar.add(editarMenu);
        setJMenuBar(menuBar);

        JButton procesarBtn = new JButton("Procesar");
        procesarBtn.addActionListener(e -> procesarTexto());
        add(procesarBtn, BorderLayout.SOUTH);
    }

    private void abrirArchivo() {
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivo de texto", "txt"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFile = fileChooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(currentFile))) {
                textArea.read(br, null);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al abrir archivo.");
            }
        }
    }

    private void guardarArchivo() {
        if (currentFile != null) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(currentFile))) {
                textArea.write(bw);
                JOptionPane.showMessageDialog(this, "Archivo guardado correctamente.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar archivo.");
            }
        } else {
            guardarArchivoComo();
        }
    }

    private void guardarArchivoComo() {
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            currentFile = fileChooser.getSelectedFile();
            guardarArchivo();
        }
    }

    private void buscarPalabra() {
        String palabra = JOptionPane.showInputDialog(this, "Palabra a buscar:");
        if (palabra != null) {
            String texto = textArea.getText();
            int index = texto.indexOf(palabra);
            if (index != -1) {
                textArea.select(index, index + palabra.length());
                textArea.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "Palabra no encontrada.");
            }
        }
    }

private void reemplazarPalabra() {
    String buscar = JOptionPane.showInputDialog(this, "Palabra a buscar:");
    String reemplazar = JOptionPane.showInputDialog(this, "Reemplazar con:");
    if (buscar != null && reemplazar != null) {
        String texto = textArea.getText();
        // Reemplazo sin importar mayúsculas/minúsculas
        texto = texto.replaceAll("(?i)" + java.util.regex.Pattern.quote(buscar), reemplazar);
        textArea.setText(texto);
    }
}

    private void procesarTexto() {
        String textoOriginal = textArea.getText().toLowerCase();

        // Quitar tildes
        textoOriginal = Normalizer.normalize(textoOriginal, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");

        // Calcular estadísticas
        int letras = 0, palabras = 0, vocales = 0;
        for (char c : textoOriginal.toCharArray()) {
            if (Character.isLetter(c)) letras++;
            if ("aeiou".indexOf(c) != -1) vocales++;
        }
        String tmp = textoOriginal.trim();
        if (!tmp.isEmpty()) {
            palabras = tmp.split("\s+").length;
        }

        // Traducción
        StringBuilder sb = new StringBuilder();
        String clave = "murcielago";
        String valores = "0123456789";
        for (char c : textoOriginal.toCharArray()) {
            int index = clave.indexOf(c);
            if (index != -1) {
                sb.append(valores.charAt(index));
            } else {
                sb.append(c);
            }
        }

        // Mostrar traducción y estadísticas
        textArea.setText(sb.toString());
        JOptionPane.showMessageDialog(this,
            "Estadísticas del texto original:\n" +
            "Letras: " + letras + "\n" +
            "Vocales: " + vocales + "\n" +
            "Palabras: " + palabras);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnalizadorTexto().setVisible(true));
    }
}
