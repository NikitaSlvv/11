import javax.swing.*;
import java.util.Scanner;

public class ProgrammaDerevo {
    private PrefiksnoyeDerevo derevo;
    private Scanner vvod;
    private VizualkaDereva vizualka;
    
    public ProgrammaDerevo() {
        this.derevo = new PrefiksnoyeDerevo();
        this.vvod = new Scanner(System.in);
    }
    
    public void zapustit() {
        System.out.println("=== ПРОГРАММА ДЛЯ РАБОТЫ С ДЕРЕВОМ СЛОВ ===");
        
        try {
            while (true) {
                pokazatMenu();
                int vibor = poluchitChislo("Выберите действие: ");
                
                switch (vibor) {
                    case 1:
                        dobavitNovoeSlovo();
                        break;
                    case 2:
                        poiskSlova();
                        break;
                    case 3:
                        udalenieSlova();
                        break;
                    case 4:
                        poiskPoPrefiksu();
                        break;
                    case 5:
                        pokazatStatistiku();
                        break;
                    case 6:
                        dobavitPrimery();
                        break;
                    case 7:
                        zapustitVizualizaciyu();
                        break;
                    case 8:
                        pokazatStrukturu();
                        break;
                    case 9:
                        ochistitDerevo();
                        break;
                    case 0:
                        System.out.println("Выход из программы...");
                        vvod.close();
                        if (vizualka != null) {
                            vizualka.dispose();
                        }
                        return;
                    default:
                        System.out.println("Неверный выбор. Попробуйте снова.");
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка в программе: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void pokazatMenu() {
        System.out.println("\n--- ГЛАВНОЕ МЕНЮ ---");
        System.out.println("1. Добавить слово");
        System.out.println("2. Найти слово");
        System.out.println("3. Удалить слово");
        System.out.println("4. Найти слова по началу");
        System.out.println("5. Показать статистику");
        System.out.println("6. Добавить примеры");
        System.out.println("7. 🎯 ГРАФИЧЕСКИЙ ПОКАЗ");
        System.out.println("8. Текстовая структура");
        System.out.println("9. Очистить дерево");
        System.out.println("0. Выход");
    }
    
    private void dobavitNovoeSlovo() {
        try {
            System.out.print("Введите слово для добавления: ");
            String slovo = vvod.nextLine().trim();
            
            if (slovo.isEmpty()) {
                System.out.println("Ошибка: слово не может быть пустым.");
                return;
            }
            
            derevo.dobavitSlovo(slovo);
            System.out.println("Слово '" + slovo + "' добавлено.");
            
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Ошибка при добавлении: " + e.getMessage());
        }
    }
    
    private void poiskSlova() {
        try {
            System.out.print("Введите слово для поиска: ");
            String slovo = vvod.nextLine().trim();
            
            if (slovo.isEmpty()) {
                System.out.println("Ошибка: слово не может быть пустым.");
                return;
            }
            
            boolean najdeno = derevo.naitiSlovo(slovo);
            System.out.println("Слово '" + slovo + "' " + (najdeno ? "найдено" : "не найдено"));
            
        } catch (Exception e) {
            System.out.println("Ошибка при поиске: " + e.getMessage());
        }
    }
    
    private void udalenieSlova() {
        try {
            System.out.print("Введите слово для удаления: ");
            String slovo = vvod.nextLine().trim();
            
            if (slovo.isEmpty()) {
                System.out.println("Ошибка: слово не может быть пустым.");
                return;
            }
            
            boolean udaleno = derevo.udalitSlovo(slovo);
            System.out.println("Слово '" + slovo + "' " + (udaleno ? "удалено" : "не найдено"));
            
        } catch (Exception e) {
            System.out.println("Ошибка при удалении: " + e.getMessage());
        }
    }
    
    private void poiskPoPrefiksu() {
        try {
            System.out.print("Введите начало слова: ");
            String prefiks = vvod.nextLine().trim();
            
            if (prefiks.isEmpty()) {
                System.out.println("Ошибка: начало не может быть пустым.");
                return;
            }
            
            Spisok<String> slova = derevo.naitiSlovaSPrefiksom(prefiks);
            
            if (slova.pustoy()) {
                System.out.println("Слова с началом '" + prefiks + "' не найдены.");
            } else {
                System.out.println("Слова с началом '" + prefiks + "' (" + slova.razmer() + "):");
                Iter<String> perebor = slova.iterator();
                int nomer = 1;
                while (perebor.estSledushiy()) {
                    System.out.println(nomer + ". " + perebor.sledushiy());
                    nomer++;
                }
            }
            
        } catch (Exception e) {
            System.out.println("Ошибка при поиске: " + e.getMessage());
        }
    }
    
    private void pokazatStrukturu() {
        try {
            derevo.pokazatStrukturu();
        } catch (Exception e) {
            System.out.println("Ошибка при показе: " + e.getMessage());
        }
    }
    
    private void pokazatStatistiku() {
        try {
            System.out.println("=== СТАТИСТИКА ДЕРЕВА ===");
            System.out.println("Всего слов: " + derevo.poluchitVsegoSlov());
            
            System.out.print("Введите начало для подсчета (или Enter для пропуска): ");
            String prefiks = vvod.nextLine().trim();
            
            if (!prefiks.isEmpty()) {
                int kolichestvo = derevo.podschetSlovSPrefiksom(prefiks);
                System.out.println("Слов с началом '" + prefiks + "': " + kolichestvo);
            }
        } catch (Exception e) {
            System.out.println("Ошибка при статистике: " + e.getMessage());
        }
    }
    
    private void dobavitPrimery() {
        try {
            String[] primerSlov = {"кот", "кошка", "кит", "компьютер", "код", "корабль", "кино", "книга"};
            
            System.out.println("Добавляем примеры слов:");
            for (String slovo : primerSlov) {
                derevo.dobavitSlovo(slovo);
                System.out.println("Добавлено: " + slovo);
            }
            System.out.println("Примеры добавлены!");
        } catch (Exception e) {
            System.out.println("Ошибка при добавлении: " + e.getMessage());
        }
    }
    
    private void ochistitDerevo() {
        try {
            derevo.ochistit();
            System.out.println("Дерево очищено.");
        } catch (Exception e) {
            System.out.println("Ошибка при очистке: " + e.getMessage());
        }
    }
    
    private void zapustitVizualizaciyu() {
        try {
            System.out.println("🖼️  Запускаем графику...");
            System.out.println("📊 Строим дерево...");
            System.out.println("⭐ Слова помечаются звездочкой ★");
            
            SwingUtilities.invokeLater(() -> {
                try {
                    if (vizualka != null) {
                        vizualka.dispose();
                    }
                    vizualka = new VizualkaDereva(derevo);
                    vizualka.zapustitPokaz();
                    System.out.println("✅ Окно открыто!");
                } catch (Exception e) {
                    System.out.println("Ошибка создания окна: " + e.getMessage());
                }
            });
            
        } catch (Exception e) {
            System.out.println("Ошибка запуска: " + e.getMessage());
        }
    }
    
    private int poluchitChislo(String zapros) {
        while (true) {
            try {
                System.out.print(zapros);
                String text = vvod.nextLine();
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число.");
            } catch (Exception e) {
                System.out.println("Ошибка ввода: " + e.getMessage());
                return -1;
            }
        }
    }
    
    public static void main(String[] args) {
        try {
            ProgrammaDerevo programa = new ProgrammaDerevo();
            programa.zapustit();
        } catch (Exception e) {
            System.out.println("Ошибка запуска: " + e.getMessage());
            e.printStackTrace();
        }
    }
}