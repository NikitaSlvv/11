import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

public class VizualkaDereva extends JFrame {
    private PrefiksnoyeDerevo derevo;
    private PanelRisovaniya panel;
    
    public VizualkaDereva(PrefiksnoyeDerevo derevo) {
        this.derevo = derevo;
        nastroitInterfeys();
    }
    
    private void nastroitInterfeys() {
        setTitle("🎯 Визуализация Дерева Слов");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        
        panel = new PanelRisovaniya();
        JScrollPane panelProkrutki = new JScrollPane(panel);
        panelProkrutki.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        panelProkrutki.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(panelProkrutki, BorderLayout.CENTER);
        
        JPanel panelKnopok = new JPanel();
        panelKnopok.setBackground(new Color(240, 240, 240));
        
        JButton knopkaObnovit = new JButton("🔄 Обновить");
        knopkaObnovit.addActionListener(e -> panel.pererisovat());
        
        JButton knopkaRasshirit = new JButton("📐 Раздвинуть");
        knopkaRasshirit.addActionListener(e -> {
            panel.uvelichitProbel();
            panel.pererisovat();
        });
        
        JButton knopkaSuzit = new JButton("📏 Сжать");
        knopkaSuzit.addActionListener(e -> {
            panel.umenchitProbel();
            panel.pererisovat();
        });
        
        JLabel podskazka = new JLabel("   Обозначения: 🟦 Корень  🟩 Слово  🟧 Узел");
        podskazka.setFont(new Font("Arial", Font.BOLD, 12));
        podskazka.setForeground(Color.DARK_GRAY);
        
        panelKnopok.add(knopkaObnovit);
        panelKnopok.add(knopkaRasshirit);
        panelKnopok.add(knopkaSuzit);
        panelKnopok.add(podskazka);
        
        add(panelKnopok, BorderLayout.SOUTH);
    }
    
    public void zapustitPokaz() {
        setVisible(true);
        setLocationRelativeTo(null);
    }
    
    private class PanelRisovaniya extends JPanel {
        private static final int RAZMER_UZLA = 25;
        private int shirinaMezhdu = 80;
        private int vysotaMezhdu = 100;
        private Karta<UzelDereva, Tochka> mestoUzlov;
        
        public PanelRisovaniya() {
            setPreferredSize(new Dimension(2000, 1200));
            setBackground(Color.WHITE);
            mestoUzlov = new Karta<>();
        }
        
        public void uvelichitProbel() {
            shirinaMezhdu += 20;
            vysotaMezhdu += 20;
        }
        
        public void umenchitProbel() {
            shirinaMezhdu = Math.max(40, shirinaMezhdu - 20);
            vysotaMezhdu = Math.max(60, vysotaMezhdu - 20);
        }
        
        public void pererisovat() {
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            mestoUzlov.ochistit();
            
            UzelDereva koren = derevo.poluchitKoren();
            if (koren != null) {
                try {
                    rasstanovitUzli(koren, getWidth() / 2, 80, shirinaMezhdu);
                    narisovatVseDerevo(g2d, koren);
                    narisovatObjasnenie(g2d);
                } catch (Exception e) {
                    System.err.println("Ошибка рисования: " + e.getMessage());
                    pokazatOshibku(g2d, "Ошибка: " + e.getMessage());
                }
            }
        }
        
        private void pokazatOshibku(Graphics2D g2d, String text) {
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            FontMetrics fm = g2d.getFontMetrics();
            int shirina = fm.stringWidth(text);
            g2d.drawString(text, getWidth() / 2 - shirina / 2, getHeight() / 2);
        }
        
        private int rasstanovitUzli(UzelDereva uzel, int x, int y, int razryadka) {
            if (uzel == null) return x;
            
            mestoUzlov.dobavit(uzel, new Tochka(x, y));
            
            Spisok<Character> simvoly = uzel.deti.klyuchi();
            if (simvoly.pustoy()) {
                return x;
            }
            
            int vsegoShiriny = 0;
            Iter<Character> perebor = simvoly.iterator();
            while (perebor.estSledushiy()) {
                char bukva = perebor.sledushiy();
                UzelDereva potomok = uzel.deti.poluchit(bukva);
                if (potomok != null) {
                    vsegoShiriny += rasstanovitUzli(potomok, 0, y + vysotaMezhdu, razryadka / 2);
                }
            }
            
            int startX = x - vsegoShiriny / 2;
            int tekushiyX = startX;
            
            perebor = simvoly.iterator();
            while (perebor.estSledushiy()) {
                char bukva = perebor.sledushiy();
                UzelDereva potomok = uzel.deti.poluchit(bukva);
                if (potomok != null) {
                    int shirinaPotomka = rasstanovitUzli(potomok, tekushiyX, y + vysotaMezhdu, razryadka / 2);
                    mestoUzlov.dobavit(potomok, new Tochka(tekushiyX, y + vysotaMezhdu));
                    tekushiyX = shirinaPotomka + razryadka;
                }
            }
            
            return tekushiyX;
        }
        
        private void narisovatVseDerevo(Graphics2D g2d, UzelDereva koren) {
            narisovatLinii(g2d, koren);
            narisovatKrugi(g2d);
        }
        
        private void narisovatLinii(Graphics2D g2d, UzelDereva uzel) {
            if (uzel == null) return;
            
            Tochka gdeUzel = mestoUzlov.poluchit(uzel);
            if (gdeUzel == null) return;
            
            Spisok<Character> simvoly = uzel.deti.klyuchi();
            Iter<Character> perebor = simvoly.iterator();
            
            while (perebor.estSledushiy()) {
                char bukva = perebor.sledushiy();
                UzelDereva potomok = uzel.deti.poluchit(bukva);
                if (potomok != null) {
                    Tochka gdePotomok = mestoUzlov.poluchit(potomok);
                    if (gdePotomok != null) {
                        g2d.setColor(new Color(100, 100, 100));
                        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2d.drawLine(gdeUzel.x, gdeUzel.y + RAZMER_UZLA, 
                                    gdePotomok.x, gdePotomok.y - RAZMER_UZLA);
                        
                        int xNadpisi = (gdeUzel.x + gdePotomok.x) / 2;
                        int yNadpisi = (gdeUzel.y + gdePotomok.y) / 2;
                        
                        g2d.setColor(Color.WHITE);
                        g2d.fillRoundRect(xNadpisi - 12, yNadpisi - 12, 24, 24, 8, 8);
                        
                        g2d.setColor(Color.BLUE);
                        g2d.setFont(new Font("Arial", Font.BOLD, 14));
                        String textBukvy = String.valueOf(bukva);
                        FontMetrics fm = g2d.getFontMetrics();
                        int shirinaTexta = fm.stringWidth(textBukvy);
                        g2d.drawString(textBukvy, xNadpisi - shirinaTexta/2, yNadpisi + 5);
                        
                        g2d.setColor(Color.BLUE);
                        g2d.setStroke(new BasicStroke(1));
                        g2d.drawRoundRect(xNadpisi - 12, yNadpisi - 12, 24, 24, 8, 8);
                    }
                    
                    narisovatLinii(g2d, potomok);
                }
            }
        }
        
        private void narisovatKrugi(Graphics2D g2d) {
            Spisok<UzelDereva> vseUzli = mestoUzlov.klyuchi();
            for (int i = 0; i < vseUzli.razmer(); i++) {
                UzelDereva uzel = vseUzli.poluchit(i);
                Tochka mesto = mestoUzlov.poluchit(uzel);
                narisovatKrug(g2d, uzel, mesto.x, mesto.y);
            }
        }
        
        private void narisovatKrug(Graphics2D g2d, UzelDereva uzel, int x, int y) {
            Color cvet;
            UzelDereva koren = derevo.poluchitKoren();
            
            if (uzel == koren) {
                cvet = new Color(70, 130, 180);
            } else if (uzel.konecSlova) {
                cvet = new Color(50, 168, 82);
            } else {
                cvet = new Color(255, 165, 0);
            }
            
            g2d.setColor(new Color(200, 200, 200, 100));
            g2d.fillOval(x - RAZMER_UZLA - 2, y - RAZMER_UZLA - 2, 
                         RAZMER_UZLA * 2 + 4, RAZMER_UZLA * 2 + 4);
            
            g2d.setColor(cvet);
            g2d.fillOval(x - RAZMER_UZLA, y - RAZMER_UZLA, 
                        RAZMER_UZLA * 2, RAZMER_UZLA * 2);
            
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(x - RAZMER_UZLA, y - RAZMER_UZLA, 
                        RAZMER_UZLA * 2, RAZMER_UZLA * 2);
            
            String glavniyText = "";
            String textChisla = "s:" + uzel.schetchikSlov;
            
            if (uzel == derevo.poluchitKoren()) {
                glavniyText = "Koren";
            } else if (uzel.konecSlova) {
                glavniyText = "★";
            }
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fm = g2d.getFontMetrics();
            
            if (!glavniyText.isEmpty()) {
                int shirinaGlavnogo = fm.stringWidth(glavniyText);
                g2d.drawString(glavniyText, x - shirinaGlavnogo/2, y + 4);
            }
            
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            fm = g2d.getFontMetrics();
            int shirinaChisla = fm.stringWidth(textChisla);
            g2d.drawString(textChisla, x - shirinaChisla/2, y + 18);
            
            if (uzel.konecSlova && uzel != derevo.poluchitKoren()) {
                g2d.setColor(Color.RED);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawOval(x - RAZMER_UZLA - 3, y - RAZMER_UZLA - 3, 
                            RAZMER_UZLA * 2 + 6, RAZMER_UZLA * 2 + 6);
            }
        }
        
        private void narisovatObjasnenie(Graphics2D g2d) {
            int xStart = 20;
            int yStart = 20;
            int razmerKvadrata = 20;
            
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            
            g2d.setColor(new Color(70, 130, 180));
            g2d.fillRect(xStart, yStart, razmerKvadrata, razmerKvadrata);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(xStart, yStart, razmerKvadrata, razmerKvadrata);
            g2d.drawString("Корень дерева", xStart + 30, yStart + 15);
            
            g2d.setColor(new Color(50, 168, 82));
            g2d.fillRect(xStart, yStart + 30, razmerKvadrata, razmerKvadrata);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(xStart, yStart + 30, razmerKvadrata, razmerKvadrata);
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(xStart - 2, yStart + 28, razmerKvadrata + 4, razmerKvadrata + 4);
            g2d.setColor(Color.BLACK);
            g2d.drawString("Конец слова (★)", xStart + 30, yStart + 45);
            
            g2d.setColor(new Color(255, 165, 0));
            g2d.fillRect(xStart, yStart + 60, razmerKvadrata, razmerKvadrata);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(xStart, yStart + 60, razmerKvadrata, razmerKvadrata);
            g2d.drawString("Обычный узел", xStart + 30, yStart + 75);
            
            g2d.setColor(Color.DARK_GRAY);
            g2d.drawString("Всего слов: " + derevo.poluchitVsegoSlov(), xStart, yStart + 105);
        }
    }
}