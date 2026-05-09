import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class JuegoAtomico extends JFrame {
    public JuegoAtomico() {
        setTitle("Desafío de la Línea del Tiempo Atómica");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        // Panel de juego
        add(new PanelJuego());
        
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        // Ejecutar la interfaz en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> new JuegoAtomico().setVisible(true));
    }
}

// Esta clase representa a cada científico en pantalla
class ElementoCientifico {
    String nombre;
    Rectangle rect;
    Color color;
    boolean encajado = false;
    int anioCorrecto;

    public ElementoCientifico(String nombre, int x, int y, int anio, Color color) {
        this.nombre = nombre;
        this.anioCorrecto = anio;
        this.color = color;
        this.rect = new Rectangle(x, y, 120, 40); // Tamaño del cuadro
    }
}

class PanelJuego extends JPanel implements MouseListener, MouseMotionListener {
    private ArrayList<ElementoCientifico> cientificos = new ArrayList<>();
    private ElementoCientifico seleccionado = null;
    private Point offset;

    public PanelJuego() {
        setBackground(new Color(240, 240, 240));
        addMouseListener(this);
        addMouseMotionListener(this);

        // Se crean a los científicos en una posición inicial (tipo menú)
        cientificos.add(new ElementoCientifico("Dalton", 50, 50, 1803, new Color(173, 216, 230)));
        cientificos.add(new ElementoCientifico("Thomson", 200, 50, 1904, new Color(255, 182, 193)));
        cientificos.add(new ElementoCientifico("Rutherford", 350, 50, 1911, new Color(144, 238, 144)));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Se dibuja la línea del tiempo
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(100, 350, 800, 350);

        //Dibuja los puntos de destino (años)
        dibujarPuntoDestino(g2d, 150, 350, "1803");
        dibujarPuntoDestino(g2d, 450, 350, "1904");
        dibujarPuntoDestino(g2d, 750, 350, "1911");

        // Para los científucos (cuadritos que se mueven)
        for (ElementoCientifico c : cientificos) {
            g2d.setColor(c.color);
            g2d.fill(c.rect);
            g2d.setColor(Color.DARK_GRAY);
            g2d.draw(c.rect);
            g2d.drawString(c.nombre, c.rect.x + 30, c.rect.y + 25);
        }
        
        g2d.drawString("Instrucciones: Arrastra el nombre al año correcto en la línea.", 50, 20);
    }

    private void dibujarPuntoDestino(Graphics2D g2d, int x, int y, String anio) {
        g2d.setColor(Color.GRAY);
        g2d.fillOval(x - 5, y - 5, 10, 10);
        g2d.drawString(anio, x - 15, y + 25);
    }

    //Aquí para la lógica de arrastrar y soltar
    @Override
    public void mousePressed(MouseEvent e) {
        for (ElementoCientifico c : cientificos) {
            if (c.rect.contains(e.getPoint()) && !c.encajado) {
                seleccionado = c;
                offset = new Point(e.getX() - c.rect.x, e.getY() - c.rect.y);
                break;
            }
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (seleccionado != null) {
            seleccionado.rect.x = e.getX() - offset.x;
            seleccionado.rect.y = e.getY() - offset.y;
            repaint();
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (seleccionado != null) {
            // Esto verifica si está cerca de su año correcto
            verificarEncaje(seleccionado);
            seleccionado = null;
            repaint();
        }
    }

    private void verificarEncaje(ElementoCientifico c) {
        // Se definen las coordenadas X de cada año
        int destinoX = 0;
        if (c.anioCorrecto == 1803) destinoX = 150;
        else if (c.anioCorrecto == 1904) destinoX = 450;
        else if (c.anioCorrecto == 1911) destinoX = 750;

        // Si el cuadro está cerca del punto X y a la altura de la línea (Y=350)
        if (Math.abs(c.rect.x + 60 - destinoX) < 50 && Math.abs(c.rect.y - 310) < 50) {
            c.rect.x = destinoX - 60;
            c.rect.y = 310;
            c.encajado = true;
            checkVictoria();
        }
    }

    private void checkVictoria() {
        long aciertos = cientificos.stream().filter(c -> c.encajado).count();
        if (aciertos == cientificos.size()) {
            JOptionPane.showMessageDialog(this, "¡Felicidades! Ordenaste la historia atómica correctamente.");
        }
    }

    // Métodos vacíos obligatorios
    public void mouseMoved(MouseEvent e) {}
    public void mouseClicked(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
}