public class Karta<K, V> {
    private static class Para<K, V> {
        K klyuch;
        V znachenie;
        
        Para(K klyuch, V znachenie) {
            this.klyuch = klyuch;
            this.znachenie = znachenie;
        }
    }
    
    private Spisok<Para<K, V>>[] vedra;
    private int razmer;
    private static final int STANDART_RAZMER = 16;
    
    @SuppressWarnings("unchecked")
    public Karta() {
        vedra = new Spisok[STANDART_RAZMER];
        for (int i = 0; i < STANDART_RAZMER; i++) {
            vedra[i] = new Spisok<>();
        }
        razmer = 0;
    }
    
    private int poluchitIndexVedra(K klyuch) {
        if (klyuch == null) return 0;
        return Math.abs(klyuch.hashCode()) % vedra.length;
    }
    
    public void dobavit(K klyuch, V znachenie) {
        if (klyuch == null) {
            throw new IllegalArgumentException("Klyuch ne mojet bit null");
        }
        
        int indexVedra = poluchitIndexVedra(klyuch);
        Spisok<Para<K, V>> vedro = vedra[indexVedra];
        
        for (int i = 0; i < vedro.razmer(); i++) {
            Para<K, V> para = vedro.poluchit(i);
            if (para.klyuch.equals(klyuch)) {
                para.znachenie = znachenie;
                return;
            }
        }
        
        vedro.dobavit(new Para<>(klyuch, znachenie));
        razmer++;
    }
    
    public V poluchit(K klyuch) {
        if (klyuch == null) return null;
        
        int indexVedra = poluchitIndexVedra(klyuch);
        Spisok<Para<K, V>> vedro = vedra[indexVedra];
        
        for (int i = 0; i < vedro.razmer(); i++) {
            Para<K, V> para = vedro.poluchit(i);
            if (para.klyuch.equals(klyuch)) {
                return para.znachenie;
            }
        }
        return null;
    }
    
    public boolean soderzhitKlyuch(K klyuch) {
        return poluchit(klyuch) != null;
    }
    
    public int razmer() {
        return razmer;
    }
    
    public boolean pustoy() {
        return razmer == 0;
    }
    
    public Spisok<K> klyuchi() {
        Spisok<K> klyuchi = new Spisok<>();
        for (int i = 0; i < vedra.length; i++) {
            Spisok<Para<K, V>> vedro = vedra[i];
            for (int j = 0; j < vedro.razmer(); j++) {
                klyuchi.dobavit(vedro.poluchit(j).klyuch);
            }
        }
        return klyuchi;
    }
    
    public void udalit(K klyuch) {
        if (klyuch == null) return;
        
        int indexVedra = poluchitIndexVedra(klyuch);
        Spisok<Para<K, V>> vedro = vedra[indexVedra];
        
        for (int i = 0; i < vedro.razmer(); i++) {
            Para<K, V> para = vedro.poluchit(i);
            if (para.klyuch.equals(klyuch)) {
                vedro.udalit(i);
                razmer--;
                return;
            }
        }
    }
    
    public void ochistit() {
        for (int i = 0; i < vedra.length; i++) {
            vedra[i].ochistit();
        }
        razmer = 0;
    }
}