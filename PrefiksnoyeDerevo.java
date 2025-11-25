public class PrefiksnoyeDerevo {
    private UzelDereva koren;
    private int vsegoSlov;
    
    public PrefiksnoyeDerevo() {
        this.koren = new UzelDereva();
        this.vsegoSlov = 0;
    }
    
    public UzelDereva poluchitKoren() {
        return koren;
    }
    
    public void dobavitSlovo(String slovo) {
        if (slovo == null || slovo.isEmpty()) {
            throw new IllegalArgumentException("Slovo ne mojet bit pustim");
        }
        
        UzelDereva tekushiy = koren;
        
        for (int i = 0; i < slovo.length(); i++) {
            char c = slovo.charAt(i);
            
            if (!tekushiy.deti.soderzhitKlyuch(c)) {
                tekushiy.deti.dobavit(c, new UzelDereva());
            }
            
            tekushiy = tekushiy.deti.poluchit(c);
            tekushiy.schetchikSlov++;
        }
        
        if (!tekushiy.konecSlova) {
            tekushiy.konecSlova = true;
            vsegoSlov++;
        }
    }
    
    public boolean naitiSlovo(String slovo) {
        if (slovo == null || slovo.isEmpty()) {
            return false;
        }
        
        UzelDereva tekushiy = koren;
        
        for (int i = 0; i < slovo.length(); i++) {
            char c = slovo.charAt(i);
            
            if (!tekushiy.deti.soderzhitKlyuch(c)) {
                return false;
            }
            
            tekushiy = tekushiy.deti.poluchit(c);
        }
        
        return tekushiy.konecSlova;
    }
    
    public boolean udalitSlovo(String slovo) {
        if (slovo == null || slovo.isEmpty() || !naitiSlovo(slovo)) {
            return false;
        }
        
        UzelDereva tekushiy = koren;
        for (int i = 0; i < slovo.length(); i++) {
            char c = slovo.charAt(i);
            tekushiy = tekushiy.deti.poluchit(c);
            if (tekushiy != null) {
                tekushiy.schetchikSlov--;
            }
        }
        
        if (tekushiy != null) {
            tekushiy.konecSlova = false;
            vsegoSlov--;
        }
        
        return true;
    }
    
    public Spisok<String> naitiSlovaSPrefiksom(String prefiks) {
        Spisok<String> resultat = new Spisok<>();
        
        if (prefiks == null) {
            return resultat;
        }
        
        UzelDereva tekushiy = koren;
        for (int i = 0; i < prefiks.length(); i++) {
            char c = prefiks.charAt(i);
            if (!tekushiy.deti.soderzhitKlyuch(c)) {
                return resultat;
            }
            tekushiy = tekushiy.deti.poluchit(c);
        }
        
        naitiVseSlova(tekushiy, prefiks, resultat);
        return resultat;
    }
    
    private void naitiVseSlova(UzelDereva uzel, String tekushiyPrefiks, Spisok<String> resultat) {
        if (uzel == null) return;
        
        if (uzel.konecSlova) {
            resultat.dobavit(tekushiyPrefiks);
        }
        
        Spisok<Character> klyuchi = uzel.deti.klyuchi();
        Iter<Character> iterator = klyuchi.iterator();
        while (iterator.estSledushiy()) {
            char c = iterator.sledushiy();
            UzelDereva rebenok = uzel.deti.poluchit(c);
            if (rebenok != null) {
                naitiVseSlova(rebenok, tekushiyPrefiks + c, resultat);
            }
        }
    }
    
    public int poluchitVsegoSlov() {
        return vsegoSlov;
    }
    
    public int podschetSlovSPrefiksom(String prefiks) {
        if (prefiks == null || prefiks.isEmpty()) {
            return vsegoSlov;
        }
        
        UzelDereva tekushiy = koren;
        for (int i = 0; i < prefiks.length(); i++) {
            char c = prefiks.charAt(i);
            if (!tekushiy.deti.soderzhitKlyuch(c)) {
                return 0;
            }
            tekushiy = tekushiy.deti.poluchit(c);
        }
        
        return tekushiy.schetchikSlov;
    }
    
    public void pokazatStrukturu() {
        System.out.println("ТЕКСТОВАЯ ВИЗУАЛИЗАЦИЯ ПРЕФИКСНОГО ДЕРЕВА:");
        System.out.println("══════════════════════════════════════════");
        pokazatStrukturuRekursivno(koren, "", true, "");
    }
    
    private void pokazatStrukturuRekursivno(UzelDereva uzel, String otstup, boolean posledniy, String tekushiyPut) {
        if (uzel == null) return;
        
        Spisok<Character> klyuchi = uzel.deti.klyuchi();
        Iter<Character> iterator = klyuchi.iterator();
        
        String tipUzla = (uzel == koren) ? "KOREN" : 
                         (uzel.konecSlova ? "SLOVO: \"" + tekushiyPut + "\"" : "UZEL");
        String infoUzla = " [" + tipUzla + ", slov: " + uzel.schetchikSlov + "]";
        
        if (uzel == koren) {
            System.out.println("○ " + infoUzla);
        } else {
            char posledniySimvol = tekushiyPut.charAt(tekushiyPut.length() - 1);
            System.out.println(otstup + (posledniy ? "└── " : "├── ") + posledniySimvol + infoUzla);
        }
        
        int schetchik = 0;
        int vsegoDetei = klyuchi.razmer();
        
        while (iterator.estSledushiy()) {
            char c = iterator.sledushiy();
            UzelDereva rebenok = uzel.deti.poluchit(c);
            
            if (rebenok != null) {
                schetchik++;
                boolean posledniyRebenok = (schetchik == vsegoDetei);
                String noviyOtstup = otstup + (posledniy ? "    " : "│   ");
                pokazatStrukturuRekursivno(rebenok, noviyOtstup, posledniyRebenok, tekushiyPut + c);
            }
        }
    }
    
    public void ochistit() {
        this.koren = new UzelDereva();
        this.vsegoSlov = 0;
    }
}