import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class BalloonPoppingGame extends Frame implements MouseListener {
    private ArrayList<Balloon> balloons = new ArrayList<>();
    private int score = 0;
    private Random rand = new Random();
    private Font scoreFont = new Font("Arial", Font.BOLD, 24);

    public BalloonPoppingGame() {
        setTitle("Balloon Popping Game - Click to Pop!");
        setSize(800, 600);
        setBackground(Color.CYAN);
        addMouseListener(this);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                System.exit(0);
            }
        });

        // Start spawning balloons
        new Thread(new BalloonSpawner()).start();

        setVisible(true);
 }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        g.setFont(scoreFont);
        g.setColor(Color.RED);
        g.drawString("Score: " + score, 50, 70);

        synchronized (balloons) {
            for (Balloon b : balloons) {
                b.draw(g);
            }
        }
    }

    // Mouse click → check which balloon was clicked
    @Override
    public void mouseClicked(MouseEvent e) {
        int mx = e.getX();
        int my = e.getY();

        synchronized (balloons) {
            for (int i = balloons.size() - 1; i >= 0; i--) {
                Balloon b = balloons.get(i);
                if (b.contains(mx, my)) {
b.pop();           // mark for removal
                    score += 10;
                    repaint();
                    break;
                }
            }
        }
    }

    // Unused mouse events
    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}

    // Thread that keeps creating new balloons
    class BalloonSpawner implements Runnable {
        @Override
        public void run() {
            while (true) {
                synchronized (balloons) {
                    balloons.add(new Balloon());
                }
                repaint();
                try {
                    Thread.sleep(800 + rand.nextInt(1200)); // new balloon every 0.8–2 sec
                } catch (InterruptedException e) {}
            }
        }
    }
 // Inner class representing one balloon + its thread
    class Balloon implements Runnable {
        private int x, y;
        private int radius = 40;
        private Color color;
        private boolean popped = false;
        private Thread thread;

        public Balloon() {
            x = 100 + rand.nextInt(600);
            y = getHeight() + radius;
            color = new Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
            thread = new Thread(this);
            thread.start();
        }

        public void draw(Graphics g) {
            if (popped) {
                g.setColor(Color.BLACK);
                g.setFont(new Font("Arial", Font.BOLD, 30));
                g.drawString("POP!", x - 30, y);
            } else {
                g.setColor(color);
                g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
                g.setColor(Color.BLACK);
                g.drawOval(x - radius, y - radius, radius * 2, radius * 2);
                // string (thread)
 g.drawLine(x, y + radius, x, y + radius + 50);
            }
        }

        public boolean contains(int mx, int my) {
            if (popped) return false;
            int dx = mx - x;
            int dy = my - y;
            return (dx * dx + dy * dy) <= radius * radius;
        }

        public void pop() {
            popped = true;
            // Remove from list after a short delay so "POP!" is visible
            new Thread(() -> {
                try { Thread.sleep(500); } catch (Exception e) {}
                synchronized (balloons) {
                    balloons.remove(this);
                }
                repaint();
            }).start();
        }

        @Override
        public void run() {
            while (!popped && y > -radius) {
                y -= 3;  // move up
                repaint();
                try {
                    Thread.sleep(30);
  } catch (InterruptedException e) {}
            }
            // Balloon went off screen → remove it
            if (!popped) {
                synchronized (balloons) {
                    balloons.remove(this);
                }
            }
        }
    }

    public static void main(String[] args) {
        new BalloonPoppingGame();
    }
}
